package com.app.yeoback_backend.repository;

import com.app.yeoback_backend.dto.DestinationDTO;
import com.app.yeoback_backend.mapper.DestinationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class DestinationDAO {
    private final DestinationMapper destinationMapper;

    // 전체 목록
    public List<DestinationDTO> findAll() {
        return destinationMapper.selectAll();
    }
    // 한 건
    public Optional<DestinationDTO> findById(Long id) {
        return destinationMapper.selectById(id);
    }
}
