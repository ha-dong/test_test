// //추가 (새 파일) [종 알림] 종(🔔) 시트 맨 위의 "모임 대화" 알림 목록
//   한 줄 = 모임 하나: 모임 이름 · 시각 / 보낸 사람 + 마지막 내용 / 안 본 개수(빨간 숫자)
//   누르면 시트를 닫고 그 모임 대화방으로 바로 들어감 → 들어가면 그 줄은 사라짐 (ChatBanner 가 지움)
//   알림이 없으면 아무것도 그리지 않음 (아래 친구 신청 목록만 보임)
import { useChatAlerts } from '../lib/chatAlerts'; // 안 본 모임 대화 목록
import { useOpenChat } from './ChatBanner'; // 대화방 바로 열기 (배너와 같은 함수)
import { Avatar } from './WorldParts'; // 마지막 메시지 보낸 사람 프로필 동그라미 (사진 없으면 닉네임 첫 글자)

export function ChatAlertList({ onOpen }: { onOpen: () => void }) { // onOpen = 시트 닫기
  const alerts = useChatAlerts();
  const openChat = useOpenChat();
  if (alerts.length === 0) return null;

  return (
    <section className="chat-alert-section" aria-labelledby="chat-alert-title">
      <h3 id="chat-alert-title" className="chat-alert-heading">모임 대화</h3>
      <ul className="friend-list">
        {alerts.map((a) => (
          <li key={a.togetherId} className="friend-row">
            <button
              type="button"
              className="friend-who chat-alert-row"
              onClick={() => {
                onOpen(); // 시트 닫기
                void openChat(a.togetherId); // 그 모임 대화방으로 바로
              }}
              aria-label={`${a.title} 대화방 열기, 안 본 메시지 ${a.count}개`}
            >
              <Avatar nickname={a.sender} avatar={a.avatar ?? 'initial'} size={40} /> {/* 마지막 메시지 보낸 사람 프로필 */}
              <span className="chat-alert-body">
                <span className="chat-alert-top">
                  <strong>{a.title}</strong>
                  <small>{a.time}</small>
                </span>
                <span className="chat-alert-bottom">
                  <span className="chat-alert-text">
                    <b>{a.sender}</b> {a.text}
                  </span>
                  <span className="chat-alert-count">{a.count > 99 ? '99+' : a.count}</span>
                </span>
              </span>
            </button>
          </li>
        ))}
      </ul>
    </section>
  );
}
