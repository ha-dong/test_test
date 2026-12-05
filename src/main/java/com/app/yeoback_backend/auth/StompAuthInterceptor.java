// //추가 (새 파일) [채팅] 웹소켓 문지기 — STOMP CONNECT 때 토큰을 확인해서 "이 연결은 회원 N번" 으로 정함
//   REST 의 AuthenticationFilter 와 같은 역할. 웹소켓은 처음 한 번만 연결하므로 CONNECT 때 한 번 확인
package com.app.yeoback_backend.auth; // 로그인 · 토큰 관련 모음

import lombok.RequiredArgsConstructor; // final 칸을 채우는 생성자 자동 생성
import org.springframework.messaging.Message; // STOMP 메시지 한 개
import org.springframework.messaging.MessageChannel; // 메시지가 지나가는 통로
import org.springframework.messaging.MessagingException; // 거절할 때 던지는 예외 → 화면은 ERROR 프레임을 받고 연결이 끊김
import org.springframework.messaging.simp.stomp.StompCommand; // CONNECT · SEND · SUBSCRIBE 같은 명령 이름
import org.springframework.messaging.simp.stomp.StompHeaderAccessor; // STOMP 머리글(헤더) 읽고 쓰기
import org.springframework.messaging.support.ChannelInterceptor; // 통로 중간에서 검사하는 틀
import org.springframework.messaging.support.MessageHeaderAccessor; // 메시지에서 헤더 꺼내기
import org.springframework.security.core.Authentication; // 토큰으로 찾은 로그인 정보
import org.springframework.security.core.userdetails.UsernameNotFoundException; // 토큰은 맞는데 회원이 없을 때 (DB 를 다시 만든 경우 등)
import org.springframework.stereotype.Component; // Spring 에 부품으로 등록

@Component /* 해석: 부품, 기능: Spring 이 하나 만들어 두고 WebSocketConfig 에 넣어 줌 */
@RequiredArgsConstructor /* 해석: 필수 인자 생성자, 기능: final 칸(jwtTokenProvider)을 Spring 이 넣어 줌 */
public class StompAuthInterceptor implements ChannelInterceptor {
    private final JwtTokenProvider jwtTokenProvider; // REST 로그인에서 쓰는 토큰 도구 그대로 재사용

    @Override /* 해석: 덮어쓰기, 기능: 화면에서 온 메시지가 처리되기 직전에 검사 */
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class); // STOMP 머리글
        if (accessor == null || !StompCommand.CONNECT.equals(accessor.getCommand())) return message; // CONNECT 가 아니면 통과 (SEND 는 이미 주인이 정해진 연결)

        String header = accessor.getFirstNativeHeader("Authorization"); // 화면이 보낸 "Bearer 토큰" (lib/chatSocket.ts connectHeaders)
        String token = header != null && header.startsWith("Bearer ") ? header.substring(7) : null; // "Bearer " 뒤만 꺼냄
        if (token == null || !jwtTokenProvider.validateToken(token)) { // 없거나 · 만료 · 위조
            throw new MessagingException("로그인이 필요해요."); // 연결 거절 → 화면은 토큰을 새로 받아 5초 뒤 다시 시도
        }
        try {
            Authentication authentication = jwtTokenProvider.getAuthentication(token); // 토큰 → DB 에서 회원 찾기
            if (authentication.getPrincipal() instanceof CustomUserDetails user) { // 우리 회원 정보 모양이면
                accessor.setUser(new StompPrincipal(user.getId())); // 이 연결의 주인 = 회원 번호 → 이후 SEND 는 이 번호로 처리
                return message; // 통과
            }
        } catch (UsernameNotFoundException e) {
            // 토큰은 맞는데 회원이 없음 → 아래에서 거절
        }
        throw new MessagingException("로그인이 필요해요."); // 거절
    }
}
