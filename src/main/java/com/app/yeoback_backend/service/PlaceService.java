package com.app.yeoback_backend.service;

import com.app.yeoback_backend.common.exception.ApiException;
import com.app.yeoback_backend.dto.PlaceDTO;
import com.app.yeoback_backend.repository.PlaceDAO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 장소 저장 · 조회 (모임 장소용)
 *  - 구글/카카오 장소 id 가 있으면 이미 저장된 장소를 다시 쓴다
 *  - id 가 없으면 (지도를 눌러 고른 곳) 새로 저장한다
 */
@Service
@RequiredArgsConstructor
@Transactional
public class PlaceService {
    private static final int MAX_IDS = 200;

    private final PlaceDAO placeDAO;

    public PlaceDTO save(PlaceDTO place) {
        place.setId(null);
        place.setGooglePlaceId(blankToNull(place.getGooglePlaceId()));
        place.setKakaoPlaceId(blankToNull(place.getKakaoPlaceId()));

        if (isEmptyOrTooLong(place.getPlaceName())) throw invalid("장소 이름을 확인해 주세요.");
        if (place.getPlaceAddress() != null && place.getPlaceAddress().length() > 255) throw invalid("장소 주소가 너무 길어요.");
        if (outOfRange(place.getPlaceLat(), 90) || outOfRange(place.getPlaceLng(), 180)) throw invalid("장소 좌표가 올바르지 않아요.");
        if (tooLong(place.getGooglePlaceId()) || tooLong(place.getKakaoPlaceId())) throw invalid("장소 번호가 너무 길어요.");

        if (place.getGooglePlaceId() != null || place.getKakaoPlaceId() != null) {
            PlaceDTO found = placeDAO.findByExternalId(place.getGooglePlaceId(), place.getKakaoPlaceId()).orElse(null);
            if (found != null) return found;
        }

        placeDAO.save(place);
        return placeDAO.findById(place.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "place_not_saved", "장소를 저장하지 못했어요."));
    }

    @Transactional(readOnly = true)
    public List<PlaceDTO> getPlaces(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return List.of();
        if (ids.size() > MAX_IDS) throw invalid("장소는 한 번에 " + MAX_IDS + "곳까지 볼 수 있어요.");
        return placeDAO.findByIds(ids);
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private boolean isEmptyOrTooLong(String value) {
        return value == null || value.isBlank() || value.length() > 255;
    }

    private boolean tooLong(String value) {
        return value != null && value.length() > 255;
    }

    private boolean outOfRange(Double value, int limit) {
        return value == null || !Double.isFinite(value) || Math.abs(value) > limit;
    }

    private ApiException invalid(String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, "invalid", message);
    }
}
