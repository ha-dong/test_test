package com.app.yeoback_backend.service;

import com.app.yeoback_backend.dto.DestinationDTO;
import com.app.yeoback_backend.repository.DestinationDAO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** 여행지 목록 (여행 만들기: 국내 = 도시, 해외 = 나라, 출발지 = 나라) */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DestinationService {
    private final DestinationDAO destinationDAO;

    public List<DestinationDTO> getDestinations() {
        return destinationDAO.findAll();
    }
}
