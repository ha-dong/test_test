package com.app.yeoback_backend.service.route;

import com.app.yeoback_backend.common.enumeration.RouteMode;
import com.app.yeoback_backend.dto.RouteDTO.Point;

import java.util.List;
import java.util.Optional;

/**
 * 경로 공급자 한 곳 (구글 · 카카오모빌리티 · TMAP)
 * RouteService 가 지역(한국 / 해외)과 이동 수단으로 공급자를 고르고, 구간(from → to)마다 부른다.
 */
public interface RouteClient {

    /** 응답의 provider 값 (google · kakao · tmap) */
    String name();

    /** 키가 설정돼 있는지 (없으면 이 공급자를 건너뛰고 직선으로 잇는다) */
    boolean available();

    /** 이 지역 · 이동 수단을 처리하는지 */
    boolean supports(RouteMode mode, boolean inKorea);

    /** 한 구간 경로. 실패하면 비어 있는 Optional (예외를 밖으로 던지지 않는다) */
    Optional<Segment> route(Point from, Point to, RouteMode mode);

    /** 공급자가 돌려준 한 구간 */
    record Segment(long distanceM, long durationSec, List<Point> path) {}
}
