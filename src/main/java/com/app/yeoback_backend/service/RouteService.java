package com.app.yeoback_backend.service;

import com.app.yeoback_backend.common.enumeration.RouteMode;
import com.app.yeoback_backend.common.exception.ApiException;
import com.app.yeoback_backend.dto.RouteDTO;
import com.app.yeoback_backend.dto.RouteDTO.Leg;
import com.app.yeoback_backend.dto.RouteDTO.Point;
import com.app.yeoback_backend.service.route.RouteClient;
import com.app.yeoback_backend.service.route.RouteClient.Segment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 동선 계산 (POST /api/routes)
 *  1. 경유지가 모두 한국 안이면 한국 공급자, 아니면 해외 공급자
 *       해외: 구글 (자동차 · 도보 · 대중교통)
 *       한국 자동차: 카카오모빌리티 · 한국 도보: TMAP · 한국 대중교통: 공개 API 가 없어 직선
 *  2. 구간(stops[i] → stops[i+1])마다 공급자를 부르고, 키가 없거나 실패하면 그 구간만 직선으로 잇는다
 *     (approximate = true → 화면에서 점선 + "대략적인 동선")
 *  3. 같은 구간 · 같은 수단은 메모리에 기억해 두고 다시 부르지 않는다 (공급자 하루 할당량 절약)
 *  4. 두 곳이 30km 넘게 떨어진 구간은 '도시 간 이동'(interCity). 도보로 고른 경우
 *     해외는 대중교통(구글)으로 다시 찾고, 한국은 공개 대중교통 API 가 없어 직선 (화면: "KTX · 버스 등 직접 확인")
 * 결과는 DB 에 저장하지 않는다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RouteService {
    private static final int MIN_STOPS = 2;
    private static final int MAX_STOPS = 10;
    private static final int CACHE_SIZE = 500;
    /** 이보다 멀면 도시 간 이동 (m) */
    private static final double INTER_CITY_M = 30_000;

    // 제주 · 울릉도 · 독도까지 포함하는 대략적인 범위 (프론트 map/core/region.ts 와 같다)
    private static final double KR_SOUTH = 33.0, KR_NORTH = 38.7, KR_WEST = 124.5, KR_EAST = 132.0;

    // 직선으로 이을 때 예상 시간을 내는 속도 (km/h)
    private static final Map<RouteMode, Double> STRAIGHT_SPEED_KMH = Map.of(
            RouteMode.WALK, 4.5, RouteMode.CAR, 30.0, RouteMode.TRANSIT, 20.0);

    private final List<RouteClient> clients;

    /** 최근에 계산한 구간 (LRU) */
    private final Map<String, Segment> cache = Collections.synchronizedMap(new LinkedHashMap<>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Segment> eldest) {
            return size() > CACHE_SIZE;
        }
    });

    public RouteDTO route(RouteDTO request) {
        RouteMode mode = request.getMode() == null ? RouteMode.WALK : request.getMode();
        List<Point> stops = request.getStops();
        validate(stops);

        boolean inKorea = stops.stream().allMatch(RouteService::isInKorea);
        List<Leg> legs = new ArrayList<>();
        for (int i = 0; i + 1 < stops.size(); i++) {
            Point from = stops.get(i);
            Point to = stops.get(i + 1);
            boolean interCity = haversine(from, to) > INTER_CITY_M;
            // 도시 간 이동을 걸어서 갈 수는 없으니 대중교통으로 바꿔 찾는다
            RouteMode legMode = interCity && mode == RouteMode.WALK ? RouteMode.TRANSIT : mode;
            Optional<RouteClient> client = pickClient(legMode, inKorea);
            Optional<Segment> segment = client.flatMap(c -> cachedRoute(c, from, to, legMode));
            Leg leg = segment
                    .map(s -> toLeg(from, to, s, client.get().name(), false))
                    .orElseGet(() -> straightLeg(from, to, legMode));
            leg.setFrom(i);
            leg.setTo(i + 1);
            leg.setMode(legMode);
            leg.setInterCity(interCity);
            legs.add(leg);
        }

        RouteDTO result = new RouteDTO();
        result.setMode(mode);
        result.setLegs(legs);
        result.setPath(joinPaths(legs));
        result.setDistanceM(legs.stream().mapToLong(Leg::getDistanceM).sum());
        result.setDurationSec(legs.stream().mapToLong(Leg::getDurationSec).sum());
        result.setApproximate(legs.stream().anyMatch(Leg::isApproximate));
        result.setProvider(legs.stream().filter(l -> !l.isApproximate()).map(Leg::getProvider).findFirst().orElse("straight"));
        return result;
    }

    private Optional<RouteClient> pickClient(RouteMode mode, boolean inKorea) {
        return clients.stream().filter(c -> c.supports(mode, inKorea) && c.available()).findFirst();
    }

    private void validate(List<Point> stops) {
        if (stops == null || stops.size() < MIN_STOPS) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "invalid", "동선을 그리려면 위치가 있는 장소가 2곳 이상 필요해요.");
        }
        if (stops.size() > MAX_STOPS) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "invalid", "동선은 한 번에 " + MAX_STOPS + "곳까지 그릴 수 있어요.");
        }
        for (Point p : stops) {
            if (p == null || Math.abs(p.getLat()) > 90 || Math.abs(p.getLng()) > 180) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "invalid", "장소 좌표가 올바르지 않아요.");
            }
        }
    }

    private Optional<Segment> cachedRoute(RouteClient client, Point from, Point to, RouteMode mode) {
        String key = client.name() + "|" + mode.getValue() + "|" + key(from) + "|" + key(to);
        Segment hit = cache.get(key);
        if (hit != null) return Optional.of(hit);
        Optional<Segment> fresh = client.route(from, to, mode);
        fresh.ifPresent(s -> cache.put(key, s));
        return fresh;
    }

    /** 좌표를 소수 5자리(약 1m)로 맞춘 캐시 키 */
    private static String key(Point p) {
        return String.format(Locale.ROOT, "%.5f,%.5f", p.getLat(), p.getLng());
    }

    private static Leg toLeg(Point from, Point to, Segment s, String provider, boolean approximate) {
        return Leg.builder()
                .distanceM(s.distanceM())
                .durationSec(s.durationSec())
                .path(s.path())
                .approximate(approximate)
                .provider(provider)
                .build();
    }

    /** 직선 구간: 거리는 두 점 사이 거리, 시간은 수단별 평균 속도로 어림 */
    private static Leg straightLeg(Point from, Point to, RouteMode mode) {
        long meters = Math.round(haversine(from, to));
        long seconds = Math.round(meters / (STRAIGHT_SPEED_KMH.get(mode) * 1000 / 3600));
        return toLeg(from, to, new Segment(meters, seconds, List.of(from, to)), "straight", true);
    }

    /** 구간 경로를 하나로 (이어지는 점은 한 번만) */
    private static List<Point> joinPaths(List<Leg> legs) {
        List<Point> path = new ArrayList<>();
        for (Leg leg : legs) {
            for (Point p : leg.getPath()) {
                Point last = path.isEmpty() ? null : path.get(path.size() - 1);
                if (last == null || last.getLat() != p.getLat() || last.getLng() != p.getLng()) path.add(p);
            }
        }
        return path;
    }

    private static boolean isInKorea(Point p) {
        return p.getLat() >= KR_SOUTH && p.getLat() <= KR_NORTH && p.getLng() >= KR_WEST && p.getLng() <= KR_EAST;
    }

    /** 두 점 사이 거리 (m) */
    private static double haversine(Point a, Point b) {
        double r = 6_371_000;
        double dLat = Math.toRadians(b.getLat() - a.getLat());
        double dLng = Math.toRadians(b.getLng() - a.getLng());
        double h = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(a.getLat())) * Math.cos(Math.toRadians(b.getLat())) * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return 2 * r * Math.asin(Math.sqrt(h));
    }
}
