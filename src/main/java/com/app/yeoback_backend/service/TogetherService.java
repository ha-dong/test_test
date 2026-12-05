package com.app.yeoback_backend.service;

import com.app.yeoback_backend.aop.annotation.LogStatus;
import com.app.yeoback_backend.common.exception.ApiException; // 상태코드 + 안내 문구를 화면에 전달하는 예외
import com.app.yeoback_backend.dto.FileDTO; // 사진 파일 한 장의 정보 (tbl_file 한 줄)
import com.app.yeoback_backend.dto.TogetherDTO;
import com.app.yeoback_backend.dto.TogetherMemberDTO;
import com.app.yeoback_backend.mapper.FileMapper; // 사진 정보를 DB 에 넣고 꺼내는 SQL 연결
// [채팅 시작] 채팅을 켤 때 아래 줄의 // 를 지우세요 (채팅방을 만드는 DB 심부름꾼)
import com.app.yeoback_backend.repository.ChatDAO;
// [채팅 끝]
import com.app.yeoback_backend.repository.PlaceDAO; // 지도에서 고른 장소(tbl_place)가 진짜 있는지 확인
import com.app.yeoback_backend.repository.TogetherDAO;
import com.app.yeoback_backend.repository.TogetherMemberDAO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus; // 400(잘못 보냄) · 404(없음) 같은 상태코드 이름표
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile; // 화면에서 올린 파일 한 개

import java.time.Duration; // 두 시각 사이의 길이 (모임 시간이 24시간을 넘는지 확인)
import java.time.LocalDateTime; // 날짜 + 시각 (예: 2026-11-10T19:00)
import java.util.ArrayList; // 크기가 늘어나는 목록
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional // 메서드 안의 DB 작업을 한 묶음으로
public class TogetherService {
    private static final int MAX_PHOTOS = 10; //모임 사진은 최대 10장

    private final TogetherDAO togetherDAO;
    private final TogetherMemberDAO togetherMemberDAO;
    private final FileMapper fileMapper; //사진 정보 저장 (프로필 사진과 같은 tbl_file 사용)
    private final FileStorageService fileStorageService; // 사진 파일을 실제 폴더에 저장
    private final PlaceDAO placeDAO; //장소 번호 확인 → 참여자가 볼 지도 핀이 진짜 저장된 장소인지
    // [채팅 시작] 채팅을 켤 때 아래 줄의 // 를 지우세요
    private final ChatDAO chatDAO; // 모임을 만들 때 채팅방도 같이 만들어 줄 심부름꾼
    private final ChatService chatService; // //추가 입장 안내 저장 + 참여자에게 실시간 배달 (웹소켓)
    // [채팅 끝]

    // 모임 만들기 (memberId = 로그인한 사람)
    @LogStatus
    public Long create(TogetherDTO togetherDTO, Long memberId) {
        check(togetherDTO); //규칙 검사 (성격 · 거리 · 인원 · 제목 · 내용 · 장소 ·날짜와 시간)
        togetherDAO.save(togetherDTO); // 시작 · 끝 시간은 화면에서 고른 값이 그대로 들어감 (전에는 now() 고정)

        TogetherMemberDTO host = new TogetherMemberDTO(); // 만든 사람을 모임장으로 등록 (규칙 1)
        host.setTogetherId(togetherDTO.getId()); //togetherDAO.getId() → togetherDTO.getId() (새 번호는 DTO 에 들어옴)
        host.setMemberId(memberId);
        host.setTogetherRole("host"); //"HOST" → "host" (DB enum together_role 이 소문자)
        togetherMemberDAO.save(host);

        // [채팅 시작] 채팅을 켤 때 아래 줄의 // 를 지우세요
        chatDAO.createChat(togetherDTO.getId()); // 모임 게시글 하나에 채팅방 하나를 같이 만들어요 (모임장은 처음부터 들어가 있음)
        // [채팅 끝]

        return togetherDTO.getId(); // 새 모임 번호를 컨트롤러에 돌려줌
    }

    //모임 한 개 보기
    public TogetherDTO getTogether(Long id) {
        // IllegalArgumentException(→500 서버 오류) → ApiException(→404 없는 모임)
        return togetherDAO.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "not_found", "모임을 찾을 수 없어요."));
    }

    public TogetherDTO getDetail(Long id) { //상세 화면용 = 모임 한 개 + 사진 번호 → 컨트롤러 detail · modify 가 씀
        TogetherDTO together = getTogether(id); // 없는 모임이면 여기서 404
        together.setPhotoIds(fileMapper.selectTogetherFiles(id).stream().map(FileDTO::getId).toList()); //사진 목록에서 번호만 뽑음 (예: [12, 13]) → 화면 사진 줄
        return together;
    }

    // 모임 목록
    public List<TogetherDTO> getList(Long viewerId) { // viewerId = 보는 사람 번호 → SQL 이 카드마다 joined(참여 중) 계산
        return togetherDAO.findAll(viewerId);
    }

    // 모임 고치기 (모임장만)
    @LogStatus
    public void modify(TogetherDTO togetherDTO, Long memberId) {
        togetherDAO.lock(togetherDTO.getId()); //고치는 동안 누가 들어와서 인원이 바뀌지 않게 잠금
        TogetherDTO saved = getTogether(togetherDTO.getId()); // 없는 모임이면 404
        checkHost(togetherDTO.getId(), memberId);
        if ("ended".equals(saved.getTogetherStatus())) { //끝난 모임은 기록으로만 남김
            throw conflict("ended", "끝난 모임은 고칠 수 없어요.");
        }
        check(togetherDTO);
        int count = togetherDAO.findMemberCount(togetherDTO.getId());
        if (togetherDTO.getTogetherMaxMember() < count) { // 지금 인원보다 적게 줄이면
            // IllegalArgumentException(→500) → 409 + 안내 문구
            throw conflict("too_small", "지금 참여한 " + count + "명보다 적게 줄일 수 없어요.");
        }
        togetherDAO.update(togetherDTO);
    }

    // 모집 중(open) / 마감(close) / 완료(ended) 바꾸기 (모임장만)
    @LogStatus
    public void changeStatus(Long togetherId, Long memberId, String togetherStatus) {
        togetherDAO.lock(togetherId); // 상태를 바꾸는 순간 누가 들어오지 않게 잠금
        TogetherDTO saved = getTogether(togetherId); // 없는 모임이면 404
        checkHost(togetherId, memberId);
        // "OPEN"/"CLOSE"/"ENDED" → "open"/"close"/"ended" (DB enum together_status 가 소문자)
        if (!"open".equals(togetherStatus) && !"close".equals(togetherStatus) && !"ended".equals(togetherStatus)) {
            throw invalid("모집 중, 마감, 완료 중에서 골라 주세요."); // 500 → 400
        }
        if ("ended".equals(saved.getTogetherStatus())) { //끝난 모임을 다시 열면 지난 약속이 다시 보이게 돼서 막음
            throw conflict("ended", "끝난 모임은 다시 열 수 없어요.");
        }
        togetherDAO.updateStatus(togetherId, togetherStatus);
    }

    // 끝나는 시간이 지난 모임을 완료로 (TogetherScheduler 가 5분마다 부름)
    public void endFinished() {
        togetherDAO.updateStatusToEnded();
    }

    // 모임 들어가기 (화면의 "모임 대화 들어가기" 를 처음 누를 때)
    // void → int : 들어간 뒤의 인원을 돌려줌
    @LogStatus
    public int join(Long togetherId, Long memberId) {
        // ★ 줄 세우기: 같은 모임에 동시에 온 요청을 한 명씩 처리 (이 메서드가 끝나면 자동으로 풀림)
        //   비유: 한 칸 화장실의 문 잠금. 없으면 두 번 누른 요청 둘 다 "아직 없네?" 하고 두 번 들어가요
        //   반드시 아래 검사들보다 먼저 있어야 해요
        togetherDAO.lock(togetherId);
        TogetherDTO together = getTogether(togetherId); // 없는 모임이면 여기서 멈춤
        if (!"open".equals(together.getTogetherStatus())) { // 모집 중일 때만 · "OPEN" → "open" (DB 에서 소문자로 읽혀 옴)
            throw conflict("not_open", "모집 중인 모임만 들어갈 수 있어요."); // 500 → 409
        }
        if (togetherMemberDAO.findByTogetherIdAndMemberId(togetherId, memberId).isPresent()) { // 같은 모임은 한 번만
            throw conflict("already_joined", "이미 들어온 모임이에요."); // 500 → 409 (★ 중복 입장 차단)
        }
        if (togetherDAO.findMemberCount(togetherId) >= together.getTogetherMaxMember()) { // 규칙 4: 꽉 찼으면
            throw conflict("full", "모임 인원이 다 찼어요."); // 500 → 409
        }
        TogetherMemberDTO member = new TogetherMemberDTO();
        member.setTogetherId(togetherId);
        member.setMemberId(memberId);
        member.setTogetherRole("member"); // 화면에는 프로필 닉네임이 보임 · "MEMBER" → "member"
        togetherMemberDAO.save(member); // 출석부에 한 줄 적기 = 인원 +1
        //   ★ 이 줄의 created_datetime(들어온 시각)이 "이 사람이 볼 수 있는 대화의 시작점" 이 돼요 (채팅 SQL 에서 사용)
        // [채팅 시작] 채팅을 켤 때 아래 줄의 // 를 지우세요
        chatService.joinNotice(togetherId, memberId); // //수정 chatDAO.saveJoinNotice → chatService.joinNotice: "OO님이 들어왔어요." 저장 + 먼저 있던 사람 화면에 바로 배달
        // [채팅 끝]
        return togetherDAO.findMemberCount(togetherId); // 늘어난 인원
    }

    // 모임 나가기
    @LogStatus
    public int leave(Long togetherId, Long memberId) {
        togetherDAO.lock(togetherId); // 입장과 같은 줄에 세움 → 동시에 들어오고 나가도 인원이 정확
        getTogether(togetherId); // 없는 모임이면 404
        if (memberId.equals(togetherDAO.findHostId(togetherId))) {
            throw conflict("host_cannot_leave", "모임장은 나갈 수 없어요. 모임을 '완료'로 바꿔 주세요."); // 500 → 409
        }
        //참여하지 않았는데 나가기 (두 번 누름 등)
        if (togetherMemberDAO.findByTogetherIdAndMemberId(togetherId, memberId).isEmpty()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "not_joined", "참여하지 않은 모임이에요.");
        }
        togetherMemberDAO.delete(togetherId, memberId); // 출석부에서 한 줄 삭제 = 인원 -1
        // 다시 들어오면 새 줄이 생기고 새 시각부터 대화가 보여요 (나가 있던 동안의 대화는 안 보임)
        return togetherDAO.findMemberCount(togetherId); // 줄어든 인원
    }

    @LogStatus
    public List<Long> addPhotos(Long togetherId, Long memberId, List<MultipartFile> files) { // 모임 사진 올리기 (모임장만, 최대 10장) → 컨트롤러 POST /{id}/photos 가 부름
        togetherDAO.lock(togetherId); // 동시에 두 번 올려서 10장을 넘기지 않게 잠금
        getTogether(togetherId); // 없는 모임이면 404
        checkHost(togetherId, memberId); // 모임장만
        if (files == null || files.isEmpty()) {
            throw invalid("사진을 선택해 주세요.");
        }
        int already = fileMapper.selectTogetherFiles(togetherId).size(); // 이미 올린 사진 수
        if (already + files.size() > MAX_PHOTOS) {
            throw invalid("사진은 최대 " + MAX_PHOTOS + "장까지 올릴 수 있어요.");
        }

        List<FileDTO> saved = new ArrayList<>(); // 폴더에 저장한 사진 (중간에 실패하면 지우려고 모아 둠)
        try {
            for (MultipartFile file : files) { // 사진을 한 장씩
                FileDTO dto = fileStorageService.saveImage(file); // ① 폴더(file.upload-dir)에 저장 (jpg · png · webp · gif, 5MB 이하만) — 프로필 사진과 같은 직원
                saved.add(dto);
                fileMapper.insert(dto); // ② tbl_file 에 기록 → dto.id 에 새 번호 → /api/files/{번호} 로 보임
                fileMapper.insertTogetherFile(dto.getId(), togetherId); // ③ tbl_file_together 에 "이 사진은 이 모임 것" 연결 → 상세 · 목록 사진
            }
        } catch (RuntimeException e) {
            saved.forEach(fileStorageService::delete); // 실패하면 DB 는 @Transactional 이 되돌리지만 폴더 파일은 직접 지움
            throw e;
        }
        return getDetail(togetherId).getPhotoIds(); // 올린 뒤의 사진 번호 전부
    }

    //409 오류를 만드는 도장. 409 = "요청은 맞지만 지금 상태와 안 맞아요" (이미 참여, 꽉 참 등)
    private ApiException conflict(String reason, String message) {
        return new ApiException(HttpStatus.CONFLICT, reason, message);
    }

    // 모임장인지 확인
    private void checkHost(Long togetherId, Long memberId) {
        Long hostId = togetherDAO.findHostId(togetherId);
        if (hostId == null || !hostId.equals(memberId)) {
            // IllegalArgumentException(→500) → 403(권한 없음) + 안내 문구
            throw new ApiException(HttpStatus.FORBIDDEN, "not_host", "모임장만 할 수 있어요.");
        }
    }

    //
    //아래 검사들: IllegalArgumentException(→500) → invalid()(→400 + 안내 문구)
    private void check(TogetherDTO togetherDTO) {
        String purpose = togetherDTO.getTogetherPurpose();
        if (!"meal".equals(purpose) && !"spot".equals(purpose)) { //  "MEAL"/"SPOT" → "meal"/"spot"
            throw invalid("식당 또는 관광지 중 하나를 골라 주세요.");
        }
        String area = togetherDTO.getTogetherArea();
        if (!"near".equals(area) && !"other".equals(area)) { // 규칙 3  "NEAR"/"OTHER" → "near"/"other"
            throw invalid("가까운 곳 또는 먼 곳 중 하나를 골라 주세요.");
        }
        Integer max = togetherDTO.getTogetherMaxMember();
        if (max == null || max < 2 || max > 6) { // 규칙 4: 모임장 포함 2명(단둘이)부터 6명까지
            throw invalid("최대 인원은 2명부터 6명까지예요.");
        }
        // DB 가 빈칸을 거절하는 칸은 여기서 먼저 확인 (창구 직원이 서류 빈칸을 먼저 봐 주는 것)
        if (isEmpty(togetherDTO.getTogetherTitle()) || isEmpty(togetherDTO.getTogetherContent())) {
            throw invalid("제목과 내용을 입력해 주세요.");
        }
        // place_id 를 비울 수 있게 된 대신, 사람들이 보고 모일 장소 이름은 필수
        if (isEmpty(togetherDTO.getPlaceName())) {
            throw invalid("모이는 장소를 입력해 주세요.");
        }
        Long placeId = togetherDTO.getPlaceId(); //지도에서 고른 장소 번호 (POST /api/places 로 먼저 받은 번호. 없으면 null = 이름만)
        if (placeId != null && placeDAO.findByIds(List.of(placeId)).isEmpty()) { // 없는 번호면 DB 외래키 오류(500) 대신 안내
            throw invalid("지도에서 고른 장소를 찾을 수 없어요. 다시 골라 주세요.");
        }
        LocalDateTime start = togetherDTO.getTogetherStartDate(); // 화면 "모이는 시간" 의 시작
        LocalDateTime end = togetherDTO.getTogetherEndDate(); // 끝
        if (start == null || end == null) { // 안 보냈으면 (DB 도 not null 이라 거절해요)
            throw invalid("모이는 날짜와 시간을 골라 주세요.");
        }
        if (!end.isAfter(start)) { // isAfter: end 가 start 보다 뒤인가?
            throw invalid("끝나는 시간은 시작 시간보다 늦어야 해요.");
        }
        if (Duration.between(start, end).toHours() >= 24) { // 하루를 넘는 모임은 "잠깐 함께" 하는 인연과 맞지 않음
            throw invalid("모임 시간은 24시간을 넘을 수 없어요.");
        }
    }

    // null · "" · "   "(띄어쓰기만) 모두 빈칸으로 봄
    private boolean isEmpty(String value) {
        return value == null || value.isBlank();
    }

    // 400 오류를 만드는 도장 (같은 코드를 여러 번 쓰지 않게)
    private ApiException invalid(String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, "invalid", message);
    }
}