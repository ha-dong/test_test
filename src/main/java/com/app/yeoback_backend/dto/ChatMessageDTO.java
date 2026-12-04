// // [채팅] 채팅 메시지 한 개를 담는 양식 (tbl_chat_message 한 줄 + 보낸 사람 닉네임)
// package com.app.yeoback_backend.dto; // 이 파일이 들어 있는 폴더(패키지) 이름
//
// import lombok.Getter; // 모든 칸에 getXxx() 를 자동으로 만들어 줌 (꺼내기)
// import lombok.NoArgsConstructor; // 빈 생성자 new ChatMessageDTO() 를 자동으로 만들어 줌 (MyBatis 가 먼저 빈 양식을 만든 뒤 칸을 채움)
// import lombok.Setter; // 모든 칸에 setXxx() 를 자동으로 만들어 줌 (넣기)
// import lombok.ToString; // log 에 찍을 때 칸 내용이 보이게 toString() 을 만들어 줌
//
// import java.time.LocalDateTime; // 날짜 + 시각 (예: 2026-11-10T21:05:00)
//
// @Getter @Setter @ToString // 위에서 가져온 lombok 기능을 이 클래스에 붙임
// @NoArgsConstructor // 빈 생성자 붙임
// public class ChatMessageDTO { // 클래스 시작 = 서류 양식 이름
//     private Long id; // 메시지 번호. 나중에 온 메시지일수록 큼 → "이 번호 다음 것만 주세요" 에 사용
//     private Long chatId; // 어느 채팅방의 메시지인지 (tbl_chat.id)
//     private Long senderId; // 보낸 사람 회원 번호 (tbl_member.id)
//     private String senderAlias; // 보낸 사람 닉네임 (본명은 보내지 않아요. 인연에는 닉네임만 공개)
//     private String senderRole; // host(모임장) / member(참여자) / null(지금은 나간 사람)
//     private String message; // 메시지 내용
//     private String messageType; // TEXT = 사람이 보낸 말, NOTICE = "OO님이 들어왔어요" 같은 안내
//     private LocalDateTime createdDatetime; // 보낸 시각
// } // 클래스 끝
