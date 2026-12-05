// [채팅] 서비스 대신 채팅 DB 심부름을 하는 곳 (TogetherService 에 주석으로만 있던 ChatDAO)
package com.app.yeoback_backend.repository; // 이 파일이 들어 있는 폴더(패키지) 이름

import com.app.yeoback_backend.dto.ChatMessageDTO; // 메시지 한 개 양식
import com.app.yeoback_backend.mapper.ChatMapper; // SQL 창구
import lombok.RequiredArgsConstructor; // final 칸을 채우는 생성자를 자동으로 만들어 줌 → Spring 이 ChatMapper 를 넣어 줌
import org.springframework.stereotype.Repository; // Spring 에 "DB 담당" 이라고 등록

import java.util.List; // 여러 개 묶음
import java.util.Optional; // 있을 수도 없을 수도 있는 값 상자

@Repository // DB 담당으로 등록 → 다른 곳에서 private final ChatDAO chatDAO; 로 받아 쓸 수 있음
@RequiredArgsConstructor // 아래 final 칸을 채우는 생성자 자동 생성
public class ChatDAO { // 클래스 시작
    private final ChatMapper chatMapper; // SQL 창구 (Spring 이 넣어 줌)

    public void createChat(Long togetherId) { // 채팅방 만들기 (모임을 만들 때 한 번)
        chatMapper.insertChat(togetherId); // tbl_chat 에 한 줄 넣기
    } // 메서드 끝

    public Long findChatId(Long togetherId) { // 모임의 채팅방 번호
        return chatMapper.selectChatId(togetherId); // 없으면 null
    } // 메서드 끝

    public void saveMessage(ChatMessageDTO chatMessageDTO) { // 메시지 저장
        chatMapper.insertMessage(chatMessageDTO); // 끝나면 chatMessageDTO.getId() 에 새 번호
    } // 메서드 끝

    public void saveJoinNotice(Long togetherId, Long memberId) { // "OO님이 들어왔어요" 저장
        chatMapper.insertJoinNotice(togetherId, memberId); // 채팅방이 없으면 아무것도 저장하지 않음
    } // 메서드 끝

    public Optional<ChatMessageDTO> findLatestNotice(Long togetherId, Long memberId) { // //추가 이 사람의 가장 최근 입장 안내 → ChatService.joinNotice 가 배달할 때
        return chatMapper.selectLatestNotice(togetherId, memberId); // 없으면 빈 상자
    } // 메서드 끝

    public Optional<ChatMessageDTO> findMessage(Long id) { // 메시지 한 개
        return chatMapper.selectMessageById(id); // 없으면 빈 상자
    } // 메서드 끝

    public List<ChatMessageDTO> findVisibleMessages(Long togetherId, Long viewerId, Long after, int limit) { // 보는 사람이 볼 수 있는 메시지
        return chatMapper.selectVisibleMessages(togetherId, viewerId, after, limit); // 들어온 시각 이후 + after 번호 이후
    } // 메서드 끝
} // 클래스 끝
