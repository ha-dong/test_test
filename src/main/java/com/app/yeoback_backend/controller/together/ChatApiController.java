// // [채팅] 모임 대화 주소 안내 데스크
// //   GET  /api/together/{모임번호}/chat/messages?after=0   메시지 읽기 (들어온 시각 이후만)
// //   POST /api/together/{모임번호}/chat/messages           메시지 보내기  body: { "message": "안녕하세요" }
// package com.app.yeoback_backend.controller.together; // 이 파일이 들어 있는 폴더(패키지) 이름 (모임 컨트롤러와 같은 곳)
//
// import com.app.yeoback_backend.auth.CustomUserDetails; // 로그인한 사람 정보 (토큰에서 꺼냄)
// import com.app.yeoback_backend.dto.ChatMessageDTO; // 메시지 한 개 양식
// import com.app.yeoback_backend.service.ChatService; // 채팅 규칙 담당 직원
// import lombok.RequiredArgsConstructor; // final 칸을 채우는 생성자 자동 생성
// import org.springframework.http.ResponseEntity; // 상태코드 + 내용을 함께 돌려주는 상자
// import org.springframework.security.core.annotation.AuthenticationPrincipal; // 지금 로그인한 사람을 파라미터로 받기
// import org.springframework.web.bind.annotation.*; // @GetMapping, @PostMapping 등 주소 표시들
//
// import java.util.List; // 여러 개 묶음
// import java.util.Map; // { "이름": 값 } 모양의 묶음 (JSON 과 같은 모양)
//
// @RestController // 화면(React)에 JSON 으로 답하는 안내 데스크
// @RequestMapping("/api/together/{togetherId:\\d+}/chat") // 이 클래스의 모든 주소 앞에 붙는 부분 (\\d+ = 숫자만)
// @RequiredArgsConstructor // ChatService 를 Spring 이 넣어 줌
// public class ChatApiController { // 클래스 시작
//     private final ChatService chatService; // 채팅 규칙 담당 직원
//
//     @GetMapping("/messages") // GET = 보기만 함
//     public ResponseEntity<List<ChatMessageDTO>> messages(@PathVariable Long togetherId, // 주소의 모임 번호
//                                                          @RequestParam(defaultValue = "0") Long after, // ?after=번호 (없으면 0)
//                                                          @AuthenticationPrincipal CustomUserDetails userDetails) { // 로그인한 사람
//         return ResponseEntity.ok(chatService.getMessages(togetherId, userDetails.getId(), after)); // 200 + 메시지 목록
//     } // 메서드 끝
//
//     @PostMapping("/messages") // POST = 새로 만듦 (메시지 한 줄 저장)
//     public ResponseEntity<ChatMessageDTO> send(@PathVariable Long togetherId, // 주소의 모임 번호
//                                                @RequestBody Map<String, String> body, // { "message": "..." }
//                                                @AuthenticationPrincipal CustomUserDetails userDetails) { // 로그인한 사람
//         return ResponseEntity.ok(chatService.send(togetherId, userDetails.getId(), body.get("message"))); // 200 + 저장된 메시지
//     } // 메서드 끝
// } // 클래스 끝
