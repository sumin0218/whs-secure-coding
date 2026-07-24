import { apiGet, apiPost, refreshAccessToken, setAccessToken } from "./client";

export function signup({ username, password, nickname }) {
  return apiPost("/api/auth/signup", { username, password, nickname });
}

export function checkUsername(username) {
  return apiGet(`/api/auth/check-username?username=${encodeURIComponent(username)}`);
}

export async function login({ username, password }) {
  const data = await apiPost("/api/auth/login", { username, password });
  setAccessToken(data.accessToken);
  return data;
}

export async function restoreSession() {
  const token = await refreshAccessToken();
  return token;
}

export async function logout() {
  try {
    await apiPost("/api/auth/logout");
  } finally {
    setAccessToken(null);
  }
}
