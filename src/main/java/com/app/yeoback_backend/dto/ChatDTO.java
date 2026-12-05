package com.app.yeoback_backend.dto;

import com.app.yeoback_backend.domain.ChatVO;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

// //수정 비어 있던 클래스 → 채팅방 한 개 양식으로 채움 (TogetherMemberDTO 와 같은 모양)
//   2단계(읽음 · 안 읽은 수)에서 "모임별 안 읽은 메시지 수" 를 화면에 보낼 때 이 양식에 칸을 더해서 씀
@Getter @Setter @ToString
@EqualsAndHashCode(of = "id")
@NoArgsConstructor
public class ChatDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id; // 채팅방 번호 (tbl_chat.id)
    private Long togetherId; // 어느 모임의 채팅방인지
    private LocalDateTime createdDatetime; // 만든 시각 (모임을 만든 시각과 같음)

    public ChatVO toChatVO() {
        return ChatVO.builder()
                .id(id)
                .togetherId(togetherId)
                .build();
    }
}
