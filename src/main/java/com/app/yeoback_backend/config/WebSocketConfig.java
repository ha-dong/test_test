// //추가 (새 파일) [채팅] 웹소켓(STOMP) 연결 규칙 — 화면과 서버 사이에 끊지 않는 전화선(/api/ws)을 깔고, 주소 규칙을 정함
package com.app.yeoback_backend.config; // 설정 파일 모음 (SecurityConfig 와 같은 곳)

import com.app.yeoback_backend.auth.StompAuthInterceptor; // 연결할 때 토큰 확인하는 문지기
import lombok.RequiredArgsConstructor; // final 칸을 채우는 생성자 자동 생성
import org.springframework.beans.factory.annotation.Value; // application.yaml 값 읽기
import org.springframework.context.annotation.Configuration; // 설정 클래스 표시
import org.springframework.messaging.simp.config.ChannelRegistration; // 들어오는 메시지 통로 설정
import org.springframework.messaging.simp.config.MessageBrokerRegistry; // 주소 규칙(/app, /queue, /user) 설정
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler; // 하트비트(살아 있나 확인) 타이머
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker; // STOMP 기능 켜기
import org.springframework.web.socket.config.annotation.StompEndpointRegistry; // 연결 주소 등록
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer; // STOMP 설정 틀

@Configuration /* 해석: 설정, 기능: 서버가 켜질 때 이 클래스의 설정을 읽어 적용 */
@EnableWebSocketMessageBroker /* 해석: 웹소켓 메시지 중개소 켜기, 기능: STOMP 연결 · @MessageMapping · 사용자별 보내기(convertAndSendToUser)를 쓸 수 있게 함 */
@RequiredArgsConstructor /* 해석: 필수 인자 생성자, 기능: final 칸(stompAuthInterceptor)을 Spring 이 넣어 줌 */
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
    private final StompAuthInterceptor stompAuthInterceptor; // CONNECT 때 토큰 확인 → 이 연결의 주인 = 회원 번호

    @Value("${app.front-url:http://localhost:5173}") /* 해석: 설정값 주입, 기능: application.yaml 의 app.front-url (없으면 5173) */
    private String frontUrl; // 웹소켓 연결을 허락할 화면 주소 (다른 사이트에서 몰래 연결하는 것 차단)

    @Override /* 해석: 덮어쓰기, 기능: 부모 틀의 메서드를 이 내용으로 채움 */
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/api/ws") // 전화선 주소 → /api 아래라서 Vite 프록시(/api)를 그대로 탐 (ws: true 필요)
                .setAllowedOriginPatterns(frontUrl); // 화면(localhost:5173)에서 온 연결만 허락
    }

    @Override /* 해석: 덮어쓰기, 기능: 주소 규칙 정하기 */
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        ThreadPoolTaskScheduler heartbeat = new ThreadPoolTaskScheduler(); // 10초마다 "살아 있어요" 신호를 주고받는 타이머
        heartbeat.setPoolSize(1); // 일꾼 1명이면 충분
        heartbeat.setThreadNamePrefix("ws-heartbeat-"); // 로그에서 알아보기 쉬운 이름
        heartbeat.initialize(); // 타이머 시작
        registry.enableSimpleBroker("/queue") // 서버 안 우체국: /queue/… 로 시작하는 주소는 구독한 사람에게 배달 (서버 1대 기준)
                .setHeartbeatValue(new long[]{10000, 10000}) // 10초마다 신호 → 와이파이가 끊긴 연결을 빨리 알아챔
                .setTaskScheduler(heartbeat); // 위 타이머 사용
        registry.setApplicationDestinationPrefixes("/app"); // 화면이 SEND 하는 주소 앞머리 → @MessageMapping 으로 감 (ChatStompController)
        registry.setUserDestinationPrefix("/user"); // /user/queue/events = "나에게 온 것만" (회원 번호별 개인 함)
    }

    @Override /* 해석: 덮어쓰기, 기능: 화면에서 들어오는 메시지 통로에 문지기 세우기 */
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(stompAuthInterceptor); // CONNECT 때 토큰이 없거나 틀리면 연결 거절
    }
}
