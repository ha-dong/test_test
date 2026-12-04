package com.app.yeoback_backend.dto;

import com.app.yeoback_backend.common.enumeration.DestinationType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;

/** 여행지 (GET /api/destinations 응답) */
@Getter @Setter @ToString
@EqualsAndHashCode(of = "id")
@NoArgsConstructor
public class DestinationDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String destinationName;           // 일본 · 제주
    private String destinationCode;           // JP · KR (지도 공급자 · 기본 위치를 고를 때 쓴다)
    private DestinationType destinationType;  // country: 나라 / city: 국내 도시

    /** 국내 여행지(국내 도시)인지 */
    @JsonIgnore
    public boolean isDomesticCity() {
        return destinationType == DestinationType.CITY && "KR".equals(destinationCode);
    }

    /** 해외 여행지(대한민국이 아닌 나라)인지 */
    @JsonIgnore
    public boolean isOverseasCountry() {
        return destinationType == DestinationType.COUNTRY && !"KR".equals(destinationCode);
    }
}
