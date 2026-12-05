// //추가 (새 파일) [채팅] 웹소켓으로 화면에 보내는 "소식" 한 건의 양식
//   개인 함 /user/queue/events 로 오는 모든 소식이 이 모양 → 화면(lib/chatSocket.ts)은 type 을 보고 나눠 처리
//   1단계: MESSAGE(새 글 · 입장 안내), ERROR(보내기 실패)  /  2단계 이후: READ · JOIN · LEAVE · STATUS 추가 예정
package com.app.yeoback_backend.dto; // 양식 모음

import lombok.Getter; // getXxx() 자동 생성 → Jackson 이 JSON 으로 바꿀 때 사용
import lombok.NoArgsConstructor; // 빈 생성자
import lombok.Setter; // setXxx() 자동 생성
import lombok.ToString; // 로그용 toString()

@Getter @Setter @ToString /* 해석: 꺼내기 · 넣기 · 문자열, 기능: 칸마다 get/set 과 toString 을 자동으로 만듦 */
@NoArgsConstructor /* 해석: 빈 생성자, 기능: new ChatEventDTO() 로 빈 양식을 만든 뒤 칸을 채움 */
public class ChatEventDTO {
    private String type; // MESSAGE · ERROR (나중에 READ · JOIN · LEAVE · STATUS)
    private Long togetherId; // 어느 모임의 소식인지 → 화면이 지금 열린 대화방인지 비교
    private String togetherTitle; // //추가 [채팅 알림] 모임 이름 → 대화방 밖에서 뜨는 알림 배너의 첫 줄 (MESSAGE 일 때만)
    private ChatMessageDTO chatMessage; // MESSAGE 일 때: 메시지 전체 (번호 · 보낸 사람 · 내용 · 시각)
    private String tempId; // 화면이 보낼 때 붙인 임시 번호 → "전송 중" 말풍선을 진짜 말풍선으로 바꿀 때 짝 맞춤
    private String reason; // ERROR 일 때: not_member · ended · invalid … (ApiException 의 reason)
    private String error; // ERROR 일 때: 화면에 보여 줄 문구 ("메시지는 300자까지 …")

    public static ChatEventDTO message(Long togetherId, String togetherTitle, ChatMessageDTO chatMessage, String tempId) { // 새 메시지 소식 만들기 · //수정 togetherTitle(모임 이름) 받기 추가
        ChatEventDTO event = new ChatEventDTO();
        event.setType("MESSAGE");
        event.setTogetherId(togetherId);
        event.setTogetherTitle(togetherTitle); // //추가 알림 배너 첫 줄
        event.setChatMessage(chatMessage);
        event.setTempId(tempId); // 보낸 사람 화면만 이 값을 씀 (다른 사람은 무시)
        return event;
    }

    public static ChatEventDTO error(Long togetherId, String tempId, String reason, String error) { // 보내기 실패 소식 만들기
        ChatEventDTO event = new ChatEventDTO();
        event.setType("ERROR");
        event.setTogetherId(togetherId);
        event.setTempId(tempId); // 어느 말풍선이 실패했는지
        event.setReason(reason);
        event.setError(error);
        return event;
    }
}
