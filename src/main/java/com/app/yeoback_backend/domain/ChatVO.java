package com.app.yeoback_backend.domain;

import com.app.yeoback_backend.audit.Period; // 만든 시간 · 바뀐 시간 (부모)
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

// //수정 비어 있던 클래스 → 채팅방 표(tbl_chat) 한 줄 모양으로 채움 (TogetherMemberVO 와 같은 모양, 만든 시간은 부모 Period 에 있음)
//   전에는 칸이 없어서 @EqualsAndHashCode(of = "id") 가 컴파일 경고를 냈음 → id 칸이 생겨서 경고도 사라짐
@Getter
@ToString(callSuper = true)
@EqualsAndHashCode(of = "id", callSuper = false)
@SuperBuilder
public class ChatVO extends Period {
    private Long id; // 채팅방 번호
    private Long togetherId; // 어느 모임의 채팅방인지 (모임 하나에 채팅방 하나)
}
