package com.app.yeoback_backend.mapper;

import com.app.yeoback_backend.dto.TogetherDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface TogetherMapper {
    public void insert(TogetherDTO togetherDTO);
    public Optional<TogetherDTO> selectById(Long id);
    public List<TogetherDTO> selectAll(@Param("viewerId") Long viewerId); //보는 사람 번호 → XML #{viewerId} 로 joined 계산
    public Long selectHostId(Long id);
    public int selectMemberCount(Long id);
    // 모임 한 줄을 잠그면서 번호 조회 (동시 입장 · 나가기를 한 명씩 처리)
    public Long selectIdForUpdate(Long id);
    public void update(TogetherDTO togetherDTO);
    public void updateStatus(@Param("id") Long id, @Param("togetherStatus") String togetherStatus);
    public void updateStatusToEnded();

}