package com.app.yeoback_backend.controller.route;

import com.app.yeoback_backend.aop.annotation.LogStatus;
import com.app.yeoback_backend.dto.RouteDTO;
import com.app.yeoback_backend.service.RouteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 동선 계산 (로그인한 회원만)
 *  POST /api/routes  { "mode": "walk", "stops": [{ "lat": .., "lng": .. }, ...] }
 *   → { path, distanceM, durationSec, legs, approximate, provider }
 */
@RestController
@RequestMapping("/api/routes")
@RequiredArgsConstructor
public class RouteAPIController {
    private final RouteService routeService;

    @PostMapping
    @LogStatus
    public ResponseEntity<RouteDTO> route(@RequestBody RouteDTO request) {
        return ResponseEntity.ok(routeService.route(request));
    }
}
