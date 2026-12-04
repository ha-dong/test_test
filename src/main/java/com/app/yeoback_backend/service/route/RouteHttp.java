package com.app.yeoback_backend.service.route;

import com.app.yeoback_backend.dto.RouteDTO.Point;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;

/** 경로 공급자들이 같이 쓰는 도구: 시간 제한이 걸린 RestClient, 구글 encoded polyline 풀기 */
final class RouteHttp {
    private RouteHttp() {}

    /** 연결 3초 · 응답 5초. 길찾기가 늦으면 기다리지 않고 직선으로 대신한다 */
    static RestClient restClient(String baseUrl) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3_000);
        factory.setReadTimeout(5_000);
        return RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }

    /** 구글 Encoded Polyline Algorithm → 좌표 목록 */
    static List<Point> decodePolyline(String encoded) {
        List<Point> points = new ArrayList<>();
        if (encoded == null) return points;
        int index = 0, lat = 0, lng = 0;
        while (index < encoded.length()) {
            int[] result = new int[2];
            for (int k = 0; k < 2; k++) {
                int shift = 0, value = 0, b;
                do {
                    b = encoded.charAt(index++) - 63;
                    value |= (b & 0x1f) << shift;
                    shift += 5;
                } while (b >= 0x20 && index < encoded.length());
                result[k] = (value & 1) != 0 ? ~(value >> 1) : (value >> 1);
            }
            lat += result[0];
            lng += result[1];
            points.add(new Point(lat / 1e5, lng / 1e5));
        }
        return points;
    }
}
