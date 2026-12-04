package com.app.yeoback_backend.controller.destination;

import com.app.yeoback_backend.dto.DestinationDTO;
import com.app.yeoback_backend.service.DestinationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 여행지 목록
 *  GET /api/destinations → [{ id, destinationName, destinationCode, destinationType }]
 *  국내 여행지 = type city (KR), 해외 여행지 = type country (KR 제외), 출발지 = type country
 */
@RestController
@RequestMapping("/api/destinations")
@RequiredArgsConstructor
public class DestinationAPIController {
    private final DestinationService destinationService;

    @GetMapping
    public ResponseEntity<List<DestinationDTO>> list() {
        return ResponseEntity.ok(destinationService.getDestinations());
    }
}
