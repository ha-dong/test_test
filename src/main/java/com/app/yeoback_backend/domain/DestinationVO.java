package com.app.yeoback_backend.domain;

import com.app.yeoback_backend.common.enumeration.DestinationType;
import lombok.*;

import java.time.LocalDateTime;

// tbl_destination — 해외 여행지 · 출발지 = 나라, 국내 여행지 = 도시
@Getter
@ToString
@EqualsAndHashCode(of = "id")
@Builder
public class DestinationVO {
    private Long id;                          // PK
    private String destinationName;           // 일본 · 제주
    private String destinationCode;           // 나라 코드 (JP · KR), 국내 도시는 KR
    private DestinationType destinationType;  // country / city
    private LocalDateTime createdDatetime;
}
