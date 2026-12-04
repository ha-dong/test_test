package com.app.yeoback_backend.common.enumeration;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

// 회원 동행 초대 상태 (DB: companion_status) : 대기 중 / 수락 / 거절 — 비회원 동행은 null
// DB enum 값이 소문자라서 value도 DB와 똑같이 소문자로 맞춘다
public enum CompanionStatus {
    PENDING("pending"), DONE("done"), REJECT("reject");

    private final String value;

    private static final Map<String, CompanionStatus> COMPANION_STATUS_MAP =
            Arrays.stream(CompanionStatus.values()).collect(Collectors.toMap(CompanionStatus::getValue, Function.identity()));

    CompanionStatus(String value) { this.value = value; }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static CompanionStatus getCompanionStatus(String value) {
        return COMPANION_STATUS_MAP.get(value);
    }
}
