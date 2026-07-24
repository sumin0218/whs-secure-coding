import { apiGet, apiPatch } from "./client";

export const getMe = () => apiGet("/api/users/me");
export const getPublicProfile = (id) => apiGet(`/api/users/${id}`);
export const updateProfile = (bio) => apiPatch("/api/users/me", { bio });
export const changePassword = (currentPassword, newPassword) =>
  apiPatch("/api/users/me/password", { currentPassword, newPassword });
