// [채팅] 모임 대화 주소 안내 데스크
//   GET  /api/together/{모임번호}/chat/messages?after=0   메시지 읽기 (들어온 시각 이후만)
//   POST /api/together/{모임번호}/chat/messages           메시지 보내기  body: { "message": "안녕하세요" }
package com.app.yeoback_backend.controller.chat; // //수정 together → chat 폴더로 옮김 (채팅 컨트롤러를 한곳에 모음, ChatStompController 와 같은 곳)

import com.app.yeoback_backend.auth.CustomUserDetails; // 로그인한 사람 정보 (토큰에서 꺼냄)
import com.app.yeoback_backend.dto.ChatMessageDTO; // 메시지 한 개 양식
import com.app.yeoback_backend.service.ChatService; // 채팅 규칙 담당 직원
import lombok.RequiredArgsConstructor; // final 칸을 채우는 생성자 자동 생성
import org.springframework.http.ResponseEntity; // 상태코드 + 내용을 함께 돌려주는 상자
import org.springframework.security.core.annotation.AuthenticationPrincipal; // 지금 로그인한 사람을 파라미터로 받기
import org.springframework.web.bind.annotation.*; // @GetMapping, @PostMapping 등 주소 표시들

import java.util.List; // 여러 개 묶음
import java.util.Map; // { "이름": 값 } 모양의 묶음 (JSON 과 같은 모양)

@RestController // 화면(React)에 JSON 으로 답하는 안내 데스크
@RequestMapping("/api/together/{togetherId:\\d+}/chat") // 이 클래스의 모든 주소 앞에 붙는 부분 (\\d+ = 숫자만)
@RequiredArgsConstructor // ChatService 를 Spring 이 넣어 줌
public class ChatApiController { // 클래스 시작
    private final ChatService chatService; // 채팅 규칙 담당 직원

    @GetMapping("/messages") // GET = 보기만 함
    public ResponseEntity<List<ChatMessageDTO>> messages(@PathVariable Long togetherId, // 주소의 모임 번호
                                                         @RequestParam(defaultValue = "0") Long after, // ?after=번호 (없으면 0)
                                                         @AuthenticationPrincipal CustomUserDetails userDetails) { // 로그인한 사람
        return ResponseEntity.ok(chatService.getMessages(togetherId, userDetails.getId(), after)); // 200 + 메시지 목록
    } // 메서드 끝

    @PostMapping("/messages") // POST = 새로 만듦 (메시지 한 줄 저장) · //수정 평소엔 웹소켓(ChatStompController)으로 보내고, 이 주소는 연결이 끊겼을 때 대신 쓰는 길
    public ResponseEntity<ChatMessageDTO> send(@PathVariable Long togetherId, // 주소의 모임 번호
                                               @RequestBody Map<String, String> body, // { "message": "..." }
                                               @AuthenticationPrincipal CustomUserDetails userDetails) { // 로그인한 사람
        return ResponseEntity.ok(chatService.send(togetherId, userDetails.getId(), body.get("message"), null)); // 200 + 저장된 메시지 · //수정 tempId 자리 null (REST 는 응답으로 바로 받으므로 짝 맞출 필요 없음) → 다른 참여자에게도 웹소켓으로 배달됨
    } // 메서드 끝
} // 클래스 끝
