package com.app.yeoback_backend.dto;

import com.app.yeoback_backend.common.enumeration.CompanionStatus;
import com.app.yeoback_backend.domain.TripCompanionVO;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;

/**
 * 동행
 *  - member_id 가 있으면 여백 회원, 없으면 비회원 (companionIsMember 는 저장하지 않고 계산해서 내보낸다)
 *  - companionRelation: 화면의 관계 드롭다운 값 ('선택 안 함'은 null 로 저장)
 *  - companionStatus: 회원 초대 상태. 회원은 처음 pending, 비회원은 null
 */
@Getter @Setter @ToString
@EqualsAndHashCode(of = "id")
@NoArgsConstructor
public class TripCompanionDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long tripId;                          // 어느 여행의 동행인지
    private Long memberId;                        // 여백 회원이면 회원 id
    private String companionName;                 // 비회원 이름
    private String companionContact;              // 연락처 (선택)
    private String companionRelation;             // 친구 · 가족 · 연인 · 동료 · 기타
    private CompanionStatus companionStatus;      // "pending" / "done" / "reject" (비회원은 null)

    /** 여백 회원인지 (memberId 로 계산, 응답 전용) */
    @JsonProperty(value = "companionIsMember", access = JsonProperty.Access.READ_ONLY)
    public boolean isCompanionIsMember() {
        return memberId != null;
    }

    // 동행
    public TripCompanionVO toTripCompanionVO() {
        return TripCompanionVO.builder()
                .id(id)
                .tripId(tripId)
                .memberId(memberId)
                .companionName(companionName)
                .companionContact(companionContact)
                .companionRelation(companionRelation)
                .companionStatus(companionStatus)
                .build();
    }
}
