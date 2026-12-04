package com.app.yeoback_backend.service.route;

import com.app.yeoback_backend.common.enumeration.RouteMode;
import com.app.yeoback_backend.dto.RouteDTO.Point;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 한국 도보 경로: TMAP 보행자 경로 (POST /tmap/routes/pedestrian)
 *  키: application.yaml tmap.app-key (SK open API 의 App Key, 비어 있으면 직선)
 *  좌표는 X = 경도, Y = 위도. 응답은 GeoJSON (LineString 들을 이어 붙인다)
 */
@Slf4j
@Component
public class TmapRouteClient implements RouteClient {
    private final String appKey;
    private final RestClient http = RouteHttp.restClient("https://apis.openapi.sk.com");

    public TmapRouteClient(@Value("${tmap.app-key:}") String appKey) {
        this.appKey = appKey == null ? "" : appKey.trim();
    }

    @Override
    public String name() {
        return "tmap";
    }

    @Override
    public boolean available() {
        return !appKey.isEmpty();
    }

    @Override
    public boolean supports(RouteMode mode, boolean inKorea) {
        return inKorea && mode == RouteMode.WALK;
    }

    @Override
    public Optional<Segment> route(Point from, Point to, RouteMode mode) {
        Map<String, Object> body = Map.of(
                "startX", String.valueOf(from.getLng()),
                "startY", String.valueOf(from.getLat()),
                "endX", String.valueOf(to.getLng()),
                "endY", String.valueOf(to.getLat()),
                "startName", "start",
                "endName", "end",
                "reqCoordType", "WGS84GEO",
                "resCoordType", "WGS84GEO");
        try {
            JsonNode res = http.post()
                    .uri("/tmap/routes/pedestrian?version=1")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("appKey", appKey)
                    .body(body)
                    .retrieve()
                    .body(JsonNode.class);
            JsonNode features = res == null ? null : res.path("features");
            if (features == null || !features.isArray() || features.isEmpty()) return Optional.empty();

            // 첫 번째 feature 의 properties 에 전체 거리 · 시간이 들어 있다
            JsonNode summary = features.get(0).path("properties");
            List<Point> path = new ArrayList<>();
            for (JsonNode f : features) {
                JsonNode geometry = f.path("geometry");
                if (!"LineString".equals(geometry.path("type").asText())) continue;
                for (JsonNode c : geometry.path("coordinates")) { // [x, y]
                    path.add(new Point(c.get(1).asDouble(), c.get(0).asDouble()));
                }
            }
            if (path.size() < 2) return Optional.empty();
            return Optional.of(new Segment(summary.path("totalDistance").asLong(0), summary.path("totalTime").asLong(0), path));
        } catch (Exception e) {
            log.warn("tmap route failed: {}", e.getMessage());
            return Optional.empty();
        }
    }
}
