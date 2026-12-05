// //추가 (새 파일) [채팅] 웹소켓 연결 하나의 주인 = 회원 번호 → convertAndSendToUser("3", …) 로 3번 회원에게만 배달
package com.app.yeoback_backend.auth; // 로그인 · 토큰 관련 모음

import java.security.Principal; // Java 표준 "누구인지" 표시 (Spring 이 개인 함 주소를 만들 때 getName() 을 씀)

public record StompPrincipal(Long memberId) implements Principal { // record = 값만 담는 짧은 클래스 (memberId() 로 꺼냄)
    @Override /* 해석: 덮어쓰기, 기능: Principal 의 이름 = 회원 번호 글자 */
    public String getName() {
        return String.valueOf(memberId); // "3" → /user/3/queue/events 로 배달됨 (이메일 · 전화번호 로그인 모두 같은 기준)
    }
}
