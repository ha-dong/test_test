// //추가 (새 파일) [채팅] 웹소켓 안내 데스크 — 화면이 STOMP 로 SEND 한 것을 받음 (REST 의 ChatApiController 와 짝)
//   SEND /app/together/{모임번호}/chat   body: { "message": "안녕하세요", "tempId": "t-…" }
package com.app.yeoback_backend.controller.chat; // //추가 채팅 컨트롤러 모음 (together 폴더에서 분리)

import com.app.yeoback_backend.common.exception.ApiException; // 규칙 위반 (참여 안 함 · 끝난 모임 · 300자 초과 …)
import com.app.yeoback_backend.service.ChatEventSender; // 실패를 보낸 사람에게 알려 줄 배달부
import com.app.yeoback_backend.service.ChatService; // 채팅 규칙 담당 (REST 와 같은 것을 씀)
import lombok.RequiredArgsConstructor; // final 칸을 채우는 생성자 자동 생성
import lombok.extern.slf4j.Slf4j; // log.warn(…) 쓰기
import org.springframework.messaging.handler.annotation.DestinationVariable; // 주소의 {togetherId} 꺼내기 (REST 의 @PathVariable 과 같음)
import org.springframework.messaging.handler.annotation.MessageMapping; // STOMP 주소 연결 (REST 의 @PostMapping 과 같음)
import org.springframework.messaging.handler.annotation.Payload; // 메시지 내용 (REST 의 @RequestBody 와 같음)
import org.springframework.stereotype.Controller; // Spring 에 안내 데스크로 등록

import java.security.Principal; // 이 연결의 주인 (StompAuthInterceptor 가 정한 회원 번호)
import java.util.Map; // { "message": …, "tempId": … }

@Slf4j /* 해석: 로그 도구, 기능: log 변수를 자동으로 만들어 줌 */
@Controller /* 해석: 안내 데스크, 기능: @MessageMapping 메서드를 STOMP 주소에 연결 */
@RequiredArgsConstructor /* 해석: 필수 인자 생성자, 기능: final 칸 2개를 Spring 이 넣어 줌 */
public class ChatStompController {
    private final ChatService chatService; // 저장 + 참여자에게 배달까지 (ChatService.send 안에서 ChatEventSender 호출)
    private final ChatEventSender chatEventSender; // 실패 알림

    @MessageMapping("/together/{togetherId}/chat") /* 해석: STOMP 주소 연결, 기능: 화면의 SEND /app/together/{번호}/chat 이 여기로 옴 */
    public void send(@DestinationVariable Long togetherId, /* 해석: 주소 변수, 기능: 주소의 모임 번호 */
                     @Payload Map<String, String> body, /* 해석: 내용, 기능: { message, tempId } */
                     Principal principal) { // 보낸 사람 = 연결 주인 (화면이 보낸 번호는 믿지 않음)
        Long memberId = Long.valueOf(principal.getName()); // StompPrincipal.getName() = 회원 번호 글자
        String tempId = body.get("tempId"); // 화면의 임시 말풍선 번호
        try {
            chatService.send(togetherId, memberId, body.get("message"), tempId); // 검사 → 저장 → 참여자 전원에게 MESSAGE (tempId 포함)
        } catch (ApiException e) { // 규칙 위반: 화면에 이유를 알려 줌
            chatEventSender.error(memberId, togetherId, tempId, e.getReason(), e.getMessage());
        } catch (RuntimeException e) { // 그 밖의 오류 (DB 등)
            log.warn("chat send failed: together={}, member={}", togetherId, memberId, e); // 원인은 서버 로그에
            chatEventSender.error(memberId, togetherId, tempId, "error", "메시지를 보내지 못했어요. 잠시 후 다시 시도해 주세요.");
        }
    }
}
