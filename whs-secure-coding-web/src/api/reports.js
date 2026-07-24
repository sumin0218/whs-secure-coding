import { apiPost } from "./client";

export function createReport({ targetType, targetId, reason }) {
  return apiPost("/api/reports", { targetType, targetId, reason });
}
