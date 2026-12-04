package com.app.yeoback_backend.domain;

import com.app.yeoback_backend.audit.Period;
import com.app.yeoback_backend.common.enumeration.CompanionStatus;
import lombok.*;
import lombok.experimental.SuperBuilder;

// tbl_trip_companion
@Getter
@ToString(callSuper = true)
@EqualsAndHashCode(of = "id", callSuper = false)
@SuperBuilder
public class TripCompanionVO extends Period {
    private Long id;                              // PK
    private Long tripId;                          // 어느 여행의 동행인지 (FK)
    private Long memberId;                        // 여백 회원이면 회원 id, 비회원이면 null
    private String companionName;                 // 비회원 이름 (민준)
    private String companionContact;              // 연락처 (선택)
    private String companionRelation;             // 관계: 친구 · 가족 · 연인 · 동료 · 기타 (선택 안 함 = null)
    private CompanionStatus companionStatus;      // 회원 초대 상태 PENDING / DONE / REJECT (비회원 = null)
}
