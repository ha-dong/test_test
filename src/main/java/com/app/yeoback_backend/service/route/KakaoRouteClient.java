package com.app.yeoback_backend.service.route;

import com.app.yeoback_backend.common.enumeration.RouteMode;
import com.app.yeoback_backend.dto.RouteDTO.Point;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 한국 자동차 경로: 카카오모빌리티 길찾기 (GET /v1/directions)
 *  키: application.yaml kakao.rest-key (카카오 개발자 앱의 REST API 키)
 *  좌표는 "경도,위도" 순서로 보낸다.
 */
@Slf4j
@Component
public class KakaoRouteClient implements RouteClient {
    private final String restKey;
    private final RestClient http = RouteHttp.restClient("https://apis-navi.kakaomobility.com");

    public KakaoRouteClient(@Value("${kakao.rest-key:}") String restKey) {
        this.restKey = restKey == null ? "" : restKey.trim();
    }

    @Override
    public String name() {
        return "kakao";
    }

    @Override
    public boolean available() {
        return !restKey.isEmpty();
    }

    @Override
    public boolean supports(RouteMode mode, boolean inKorea) {
        return inKorea && mode == RouteMode.CAR;
    }

    @Override
    public Optional<Segment> route(Point from, Point to, RouteMode mode) {
        try {
            JsonNode res = http.get()
                    .uri(b -> b.path("/v1/directions")
                            .queryParam("origin", from.getLng() + "," + from.getLat())
                            .queryParam("destination", to.getLng() + "," + to.getLat())
                            .queryParam("priority", "RECOMMEND")
                            .build())
                    .header("Authorization", "KakaoAK " + restKey)
                    .retrieve()
                    .body(JsonNode.class);
            JsonNode route = res == null ? null : res.path("routes").path(0);
            // result_code 0 = 성공 (104: 출발 · 도착이 너무 가까움 등은 실패로 보고 직선)
            if (route == null || route.path("result_code").asInt(-1) != 0) return Optional.empty();

            JsonNode summary = route.path("summary");
            List<Point> path = new ArrayList<>();
            for (JsonNode section : route.path("sections")) {
                for (JsonNode road : section.path("roads")) {
                    JsonNode v = road.path("vertexes"); // [x1, y1, x2, y2, ...]
                    for (int i = 0; i + 1 < v.size(); i += 2) {
                        path.add(new Point(v.get(i + 1).asDouble(), v.get(i).asDouble()));
                    }
                }
            }
            if (path.size() < 2) return Optional.empty();
            return Optional.of(new Segment(summary.path("distance").asLong(0), summary.path("duration").asLong(0), path));
        } catch (Exception e) {
            log.warn("kakao route failed: {}", e.getMessage());
            return Optional.empty();
        }
    }
}
