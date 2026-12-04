package com.app.yeoback_backend.dto;

import com.app.yeoback_backend.domain.TogetherVO;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List; // 사진 번호 여러 개를 담는 상자

@Getter @Setter @ToString
@EqualsAndHashCode(of = "id")
@NoArgsConstructor
public class TogetherDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long placeId;
    private String placeName;
    private String togetherTitle; // 게시글 제목
    private String togetherContent;// 모임 상세 내용
    private String togetherPurpose; // (식당) /(관광지)
    private String togetherArea; // (가까운 곳) / (먼 곳)
    private Integer togetherMaxMember;// 모임 최대 인원
    private LocalDateTime togetherStartDate;// 모임 시작하는 날짜
    private LocalDateTime togetherEndDate;// 모임 마무리 되는 시간
    private String togetherStatus; // (모집 중) / (마감) / (완료)
    private LocalDateTime createdDatetime;// 모임 생성 날짜
    private LocalDateTime updatedDatetime;// 모임 고친 날짜
    private Long memberId;// 모임장ID
    private Integer memberCount; //지금 인원.
    private Long coverFileId;    //대표 사진 번호 상세 맨 위 사진
    private Boolean joined;      //보는 사람이 참여 중인지
    private List<Long> photoIds; //사진 번호 전부 상세 사진 줄

    public TogetherVO toTogetherVO() {
        return TogetherVO.builder()
                .id(id)
                .placeId(placeId)
                .placeName(placeName)
                .togetherTitle(togetherTitle)
                .togetherContent(togetherContent)
                .togetherPurpose(togetherPurpose)
                .togetherArea(togetherArea)
                .togetherMaxMember(togetherMaxMember)
                .togetherStartDate(togetherStartDate)
                .togetherEndDate(togetherEndDate)
                .togetherStatus(togetherStatus)
                .build();
    }
}