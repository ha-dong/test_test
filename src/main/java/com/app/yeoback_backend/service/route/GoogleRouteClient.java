package com.app.yeoback_backend.service.route;

import com.app.yeoback_backend.common.enumeration.RouteMode;
import com.app.yeoback_backend.dto.RouteDTO.Point;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.Optional;

/**
 * 해외 경로: Google Routes API (computeRoutes)
 *  키: application.yaml google.maps.api-key (서버 키, Routes API 허용 · 웹사이트 제한 없음)
 *  구글은 한국의 자동차 · 도보 길찾기를 지원하지 않고, 카카오 지도 위에 구글 경로를 그리는 것도
 *  약관상 피해야 해서 해외에서만 쓴다.
 */
@Slf4j
@Component
public class GoogleRouteClient implements RouteClient {
    private static final String FIELD_MASK = "routes.distanceMeters,routes.duration,routes.polyline.encodedPolyline";

    private final String apiKey;
    private final RestClient http = RouteHttp.restClient("https://routes.googleapis.com");

    public GoogleRouteClient(@Value("${google.maps.api-key:}") String apiKey) {
        this.apiKey = apiKey == null ? "" : apiKey.trim();
    }

    @Override
    public String name() {
        return "google";
    }

    @Override
    public boolean available() {
        return !apiKey.isEmpty();
    }

    @Override
    public boolean supports(RouteMode mode, boolean inKorea) {
        return !inKorea;
    }

    @Override
    public Optional<Segment> route(Point from, Point to, RouteMode mode) {
        Map<String, Object> body = Map.of(
                "origin", waypoint(from),
                "destination", waypoint(to),
                "travelMode", switch (mode) {
                    case CAR -> "DRIVE";
                    case WALK -> "WALK";
                    case TRANSIT -> "TRANSIT";
                },
                "languageCode", "ko");
        try {
            JsonNode res = http.post()
                    .uri("/directions/v2:computeRoutes")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("X-Goog-Api-Key", apiKey)
                    .header("X-Goog-FieldMask", FIELD_MASK)
                    .body(body)
                    .retrieve()
                    .body(JsonNode.class);
            JsonNode route = res == null ? null : res.path("routes").path(0);
            if (route == null || route.isMissingNode()) return Optional.empty(); // 경로 없음 (예: 바다 건너 도보)
            long distance = route.path("distanceMeters").asLong(0);
            long duration = parseDuration(route.path("duration").asText("0s"));
            var path = RouteHttp.decodePolyline(route.path("polyline").path("encodedPolyline").asText(null));
            if (path.size() < 2) return Optional.empty();
            return Optional.of(new Segment(distance, duration, path));
        } catch (Exception e) {
            log.warn("google route failed: {}", e.getMessage());
            return Optional.empty();
        }
    }

    private static Map<String, Object> waypoint(Point p) {
        return Map.of("location", Map.of("latLng", Map.of("latitude", p.getLat(), "longitude", p.getLng())));
    }

    /** "1234s" → 1234 */
    private static long parseDuration(String text) {
        try {
            return Math.round(Double.parseDouble(text.replace("s", "")));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
