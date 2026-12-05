// [채팅] Java 와 ChatMapper.xml(SQL) 을 이어 주는 통역 창구
package com.app.yeoback_backend.mapper; // 이 파일이 들어 있는 폴더(패키지) 이름

import com.app.yeoback_backend.dto.ChatMessageDTO; // 메시지 한 개 양식
import org.apache.ibatis.annotations.Mapper; // 이 인터페이스를 같은 이름(namespace)의 XML 과 연결
import org.apache.ibatis.annotations.Param; // 파라미터가 2개 이상일 때 XML 의 #{이름} 과 짝지어 주는 이름표

import java.util.List; // 여러 개 묶음 (메시지 목록)
import java.util.Optional; // "있을 수도, 없을 수도" 있는 값 상자 (없으면 null 대신 빈 상자)

@Mapper // MyBatis 에 "이건 SQL 창구예요" 라고 등록
public interface ChatMapper { // 인터페이스 = 메서드 이름만 있고 내용(SQL)은 XML 에 있음
    public void insertChat(Long togetherId); // 모임의 채팅방 만들기 (tbl_chat 에 한 줄)
    public Long selectChatId(Long togetherId); // 모임의 채팅방 번호 (없으면 null)
    public void insertMessage(ChatMessageDTO chatMessageDTO); // 메시지 저장 → 끝나면 dto.id 에 새 번호가 들어옴
    public void insertJoinNotice(@Param("togetherId") Long togetherId, @Param("memberId") Long memberId); // "OO님이 들어왔어요" 안내 저장
    public Optional<ChatMessageDTO> selectMessageById(Long id); // 메시지 한 개 (닉네임 포함)
    public Optional<ChatMessageDTO> selectLatestNotice(@Param("togetherId") Long togetherId, @Param("memberId") Long memberId); // //추가 이 사람의 가장 최근 입장 안내 (닉네임 포함)
    public List<ChatMessageDTO> selectVisibleMessages(@Param("togetherId") Long togetherId, // 어느 모임의
                                                      @Param("viewerId") Long viewerId, // 누가 보는지 (이 사람이 들어온 시각 이후만)
                                                      @Param("after") Long after, // 이 번호보다 큰(새) 메시지만
                                                      @Param("limit") int limit); // 한 번에 최대 몇 개
} // 인터페이스 끝
