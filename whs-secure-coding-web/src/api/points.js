import { apiGet, apiPost } from "./client";

export function getMyPoints({ page = 0, size = 20 } = {}) {
  return apiGet(`/api/points/me?page=${page}&size=${size}`);
}

export const transferPoints = (toUserId, amount) =>
  apiPost("/api/points/transfer", { toUserId, amount });
