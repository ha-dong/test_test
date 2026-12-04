package com.app.yeoback_backend.mapper;

import com.app.yeoback_backend.dto.DestinationDTO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Optional;

/** tbl_destination (나라 · 국내 도시) */
@Mapper
public interface DestinationMapper {
    // 전체 목록 (나라 먼저, 그다음 국내 도시 · 넣은 순서)
    List<DestinationDTO> selectAll();
    // 한 건
    Optional<DestinationDTO> selectById(Long id);
}
