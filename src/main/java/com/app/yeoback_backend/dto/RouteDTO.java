package com.app.yeoback_backend.dto;

import com.app.yeoback_backend.common.enumeration.RouteMode;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 동선 (POST /api/routes) — 요청과 응답을 한 클래스로
 *  요청: mode, stops (경유지 2~10곳, 순서대로)
 *  응답: path, distanceM, durationSec, legs, approximate, provider
 *  응답 모양은 프론트 map/core/types.ts 의 RouteResult 와 같다.
 */
@Getter @Setter @ToString
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RouteDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    // ---------- 요청 ----------
    private RouteMode mode;
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private List<Point> stops;

    // ---------- 응답 ----------
    private List<Point> path;          // 전체 경로 좌표
    private Long distanceM;            // 전체 거리 (m)
    private Long durationSec;          // 전체 시간 (초)
    private List<Leg> legs;            // 구간별 (stops[i] → stops[i+1])
    private Boolean approximate;       // 한 구간이라도 실제 경로를 못 받아 직선으로 이었으면 true
    private String provider;           // 경로를 계산한 곳: google · kakao · tmap · straight

    /** 위도 · 경도 (WGS84) */
    @Getter @Setter @ToString
    @NoArgsConstructor @AllArgsConstructor
    public static class Point implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;
        private double lat;
        private double lng;
    }

    /** 한 구간 */
    @Getter @Setter @ToString
    @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Leg implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;
        private int from;                  // stops 인덱스
        private int to;
        private long distanceM;
        private long durationSec;
        private List<Point> path;
        private boolean approximate;       // 이 구간만 직선이면 true
        private String provider;
        private RouteMode mode;            // 이 구간에 쓴 수단 (도시 간 이동이면 요청과 다를 수 있다)
        private boolean interCity;         // 두 곳이 30km 넘게 떨어진 '도시 간 이동' 구간
    }
}
