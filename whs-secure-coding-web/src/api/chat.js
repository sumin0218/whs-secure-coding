import { API_BASE, apiGet, apiPost, getAccessToken } from "./client";

export const listRooms = () => apiGet("/api/chat/rooms");
export const createOrGetDirectRoom = (peerId) => apiPost(`/api/chat/rooms/direct/${peerId}`);

export function getMessages(roomId, { page = 0, size = 30 } = {}) {
  return apiGet(`/api/chat/rooms/${roomId}/messages?page=${page}&size=${size}`);
}

export function wsUrl() {
  const httpBase = API_BASE.replace(/^http/, "ws");
  const token = getAccessToken();
  return `${httpBase}/ws?token=${encodeURIComponent(token || "")}`;
}
