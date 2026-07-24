import { Client } from "@stomp/stompjs";
import { useEffect, useRef, useState } from "react";
import { createOrGetDirectRoom, getMessages, listRooms, wsUrl } from "../api/chat";

export default function ChatPage() {
  const [rooms, setRooms] = useState([]);
  const [activeRoomId, setActiveRoomId] = useState(null);
  const [messages, setMessages] = useState([]);
  const [content, setContent] = useState("");
  const [peerId, setPeerId] = useState("");
  const [connected, setConnected] = useState(false);
  const [error, setError] = useState(null);

  const clientRef = useRef(null);
  const messagesEndRef = useRef(null);

  useEffect(() => {
    listRooms()
      .then(setRooms)
      .catch((err) => setError(err.message));
  }, []);

  useEffect(() => {
    const client = new Client({
      brokerURL: wsUrl(),
      reconnectDelay: 3000,
      onConnect: () => {
        setConnected(true);
        client.subscribe("/user/queue/errors", (msg) => {
          try {
            const body = JSON.parse(msg.body);
            setError(body.message);
          } catch {
            setError("메시지 처리 중 오류가 발생했습니다.");
          }
        });
      },
      onStompError: () => setError("채팅 서버 연결에 실패했습니다."),
      onWebSocketClose: () => setConnected(false),
    });
    client.activate();
    clientRef.current = client;
    return () => {
      client.deactivate();
    };
  }, []);

  useEffect(() => {
    if (!activeRoomId || !connected) {
      return;
    }
    const client = clientRef.current;
    setMessages([]);
    getMessages(activeRoomId).then((data) => {
      setMessages([...data.content].reverse());
    });

    const sub = client.subscribe(`/topic/rooms/${activeRoomId}`, (msg) => {
      const body = JSON.parse(msg.body);
      setMessages((prev) => [...prev, body]);
    });

    return () => sub.unsubscribe();
  }, [activeRoomId, connected]);

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: "smooth" });
  }, [messages]);

  const sendMessage = (e) => {
    e.preventDefault();
    if (!content.trim() || !activeRoomId || !clientRef.current?.connected) {
      return;
    }
    clientRef.current.publish({
      destination: `/app/rooms/${activeRoomId}/send`,
      body: JSON.stringify({ content }),
    });
    setContent("");
  };

  const openDirectRoom = async (e) => {
    e.preventDefault();
    if (!peerId) {
      return;
    }
    try {
      const room = await createOrGetDirectRoom(Number(peerId));
      const list = await listRooms();
      setRooms(list);
      setActiveRoomId(room.id);
      setPeerId("");
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div style={{ display: "flex", gap: 24, height: "70vh" }}>
      <aside style={{ width: 220, borderRight: "1px solid var(--color-border)", paddingRight: 16 }}>
        <h2 style={{ fontSize: 16 }}>채팅방</h2>
        <div className="stack">
          {rooms.map((r) => (
            <button
              key={r.id}
              type="button"
              className={`btn btn-sm ${activeRoomId === r.id ? "btn-primary" : ""}`}
              onClick={() => setActiveRoomId(r.id)}
            >
              {r.type === "GLOBAL" ? "전체 채팅" : `1:1 (유저 #${r.peerId})`}
            </button>
          ))}
        </div>
        <form onSubmit={openDirectRoom} className="stack" style={{ marginTop: 20 }}>
          <label className="help-text" htmlFor="peerId">
            1:1 채팅 시작
          </label>
          <input
            id="peerId"
            className="input"
            type="number"
            placeholder="상대방 유저 ID"
            value={peerId}
            onChange={(e) => setPeerId(e.target.value)}
          />
          <button type="submit" className="btn btn-sm">
            시작
          </button>
        </form>
      </aside>

      <section style={{ flex: 1, display: "flex", flexDirection: "column" }}>
        {!connected && <p className="help-text">연결 중...</p>}
        {error && <p className="error-text">{error}</p>}
        <div
          style={{
            flex: 1,
            overflowY: "auto",
            border: "1px solid var(--color-border)",
            borderRadius: 8,
            padding: 12,
            marginBottom: 12,
          }}
        >
          {!activeRoomId && <p className="help-text">채팅방을 선택하세요.</p>}
          {messages.map((m) => (
            <div key={m.id} style={{ marginBottom: 8 }}>
              <span className="help-text">#{m.senderId}</span> <span>{m.content}</span>
            </div>
          ))}
          <div ref={messagesEndRef} />
        </div>
        <form onSubmit={sendMessage} className="row">
          <input
            className="input"
            value={content}
            onChange={(e) => setContent(e.target.value)}
            placeholder="메시지 입력"
            disabled={!activeRoomId}
          />
          <button type="submit" className="btn btn-primary" disabled={!activeRoomId}>
            전송
          </button>
        </form>
      </section>
    </div>
  );
}
