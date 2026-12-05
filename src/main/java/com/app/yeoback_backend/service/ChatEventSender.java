// //추가 (새 파일) [채팅] 소식 배달부 — 모임 참여자 명단을 보고 한 명씩 개인 함(/user/{회원번호}/queue/events)에 넣음
//   방 주소(topic) 대신 개인 함을 쓰는 이유: 최대 6명이라 부담이 적고, 명단에 없는 사람(참여 안 함 · 나감)은 구조상 못 받음
package com.app.yeoback_backend.service; // 업무 담당 모음

import com.app.yeoback_backend.dto.ChatEventDTO; // 소식 한 건 양식
import com.app.yeoback_backend.dto.ChatMessageDTO; // 메시지 한 개 양식
import com.app.yeoback_backend.dto.TogetherMemberDTO; // 참여자 한 명 양식
import com.app.yeoback_backend.repository.TogetherMemberDAO; // 모임 출석부 (참여자 명단)
import lombok.RequiredArgsConstructor; // final 칸을 채우는 생성자 자동 생성
import org.springframework.messaging.simp.SimpMessagingTemplate; // 서버 → 화면으로 STOMP 메시지 보내는 도구
import org.springframework.stereotype.Component; // Spring 에 부품으로 등록
import org.springframework.transaction.support.TransactionSynchronization; // "DB 저장이 확정된 뒤에" 실행할 일 등록
import org.springframework.transaction.support.TransactionSynchronizationManager; // 지금 DB 묶음(트랜잭션) 안인지 확인

import java.util.List; // 여러 개 묶음

@Component /* 해석: 부품, 기능: Spring 이 하나 만들어 두고 ChatService · ChatStompController 에 넣어 줌 */
@RequiredArgsConstructor /* 해석: 필수 인자 생성자, 기능: final 칸 2개를 Spring 이 넣어 줌 */
public class ChatEventSender {
    private static final String EVENTS = "/queue/events"; // 개인 함 주소 (화면은 /user/queue/events 를 구독)
    private static final String ERRORS = "/queue/errors"; // 실패 알림 주소 (화면은 /user/queue/errors 를 구독)

    private final SimpMessagingTemplate messagingTemplate; // STOMP 보내기 도구 (@EnableWebSocketMessageBroker 가 만들어 줌)
    private final TogetherMemberDAO togetherMemberDAO; // 지금 참여자 명단

    /** 새 메시지(글 · 입장 안내)를 지금 참여자 전원에게 */
    public void message(Long togetherId, String togetherTitle, ChatMessageDTO chatMessage, String tempId) { // //수정 togetherTitle 추가 = 모임 이름 (알림 배너 첫 줄)
        ChatEventDTO event = ChatEventDTO.message(togetherId, togetherTitle, chatMessage, tempId); // 소식 한 건 · //수정 모임 이름도 담음
        List<Long> memberIds = togetherMemberDAO.findAllByTogetherId(togetherId).stream() // 명단은 지금(저장과 같은 묶음 안에서) 읽어 둠
                .map(TogetherMemberDTO::getMemberId)
                .toList();
        afterCommit(() -> memberIds.forEach(id -> // DB 저장이 확정된 뒤에 배달 → 저장이 실패하면 아무에게도 안 감 (없는 메시지가 보이는 일 방지)
                messagingTemplate.convertAndSendToUser(String.valueOf(id), EVENTS, event))); // /user/{번호}/queue/events
    }

    /** 보내기 실패를 보낸 사람에게만 */
    public void error(Long memberId, Long togetherId, String tempId, String reason, String error) {
        messagingTemplate.convertAndSendToUser(String.valueOf(memberId), ERRORS, // 보낸 사람 개인 함만
                ChatEventDTO.error(togetherId, tempId, reason, error));
    }

    private void afterCommit(Runnable task) { // DB 묶음 안이면 확정 뒤로 미루고, 아니면 바로 실행
        if (TransactionSynchronizationManager.isSynchronizationActive()) { // @Transactional 메서드 안에서 불렸으면
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override /* 해석: 덮어쓰기, 기능: 커밋(확정)이 끝난 직후 실행 */
                public void afterCommit() {
                    task.run();
                }
            });
        } else {
            task.run(); // 묶음 밖이면 바로
        }
    }
}
