package com.app.yeoback_backend.controller.place;

import com.app.yeoback_backend.dto.PlaceDTO;
import com.app.yeoback_backend.service.PlaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 장소 저장 · 조회 (모임 장소 지도용)
 *  POST /api/places          장소 저장 (같은 구글/카카오 장소면 기존 번호) → 저장된 PlaceDTO
 *  GET  /api/places?ids=1,2  번호들로 장소 조회 → [PlaceDTO]
 */
@RestController
@RequestMapping("/api/places")
@RequiredArgsConstructor
public class PlaceAPIController {
    private final PlaceService placeService;

    @PostMapping
    public ResponseEntity<PlaceDTO> save(@RequestBody PlaceDTO placeDTO) {
        return ResponseEntity.ok(placeService.save(placeDTO));
    }

    @GetMapping
    public ResponseEntity<List<PlaceDTO>> places(@RequestParam("ids") List<Long> ids) {
        return ResponseEntity.ok(placeService.getPlaces(ids));
    }
}
