const API_BASE = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080";

// Access token lives only in memory (never localStorage) so an XSS payload
// can't read it off disk — matches the backend's token-handling design.
let accessToken = null;
let onAuthExpired = null;

export function setAccessToken(token) {
  accessToken = token;
}

export function getAccessToken() {
  return accessToken;
}

export function setOnAuthExpired(callback) {
  onAuthExpired = callback;
}

async function rawRequest(path, options) {
  const headers = new Headers(options.headers || {});
  if (accessToken) {
    headers.set("Authorization", `Bearer ${accessToken}`);
  }
  if (options.body && !(options.body instanceof FormData) && !headers.has("Content-Type")) {
    headers.set("Content-Type", "application/json");
  }
  return fetch(`${API_BASE}${path}`, {
    ...options,
    headers,
    credentials: "include",
  });
}

export async function refreshAccessToken() {
  const res = await fetch(`${API_BASE}/api/auth/refresh`, {
    method: "POST",
    credentials: "include",
  });
  if (!res.ok) {
    return null;
  }
  const data = await res.json();
  accessToken = data.accessToken;
  return accessToken;
}

async function parseError(res) {
  let message = `요청에 실패했습니다 (${res.status})`;
  try {
    const data = await res.json();
    if (data?.message) {
      message = data.message;
    }
  } catch {
    // 응답 본문이 JSON이 아닌 경우 기본 메시지 사용
  }
  const error = new Error(message);
  error.status = res.status;
  return error;
}

export async function apiRequest(path, options = {}) {
  let res = await rawRequest(path, options);

  const isAuthEndpoint = path.startsWith("/api/auth/");
  if (res.status === 401 && !isAuthEndpoint) {
    const refreshed = await refreshAccessToken();
    if (refreshed) {
      res = await rawRequest(path, options);
    } else {
      accessToken = null;
      if (onAuthExpired) {
        onAuthExpired();
      }
    }
  }

  if (!res.ok) {
    throw await parseError(res);
  }
  if (res.status === 204) {
    return null;
  }
  const contentType = res.headers.get("content-type") || "";
  if (contentType.includes("application/json")) {
    return res.json();
  }
  return null;
}

function jsonBody(body) {
  return body === undefined ? undefined : JSON.stringify(body);
}

export const apiGet = (path) => apiRequest(path);
export const apiPost = (path, body) => apiRequest(path, { method: "POST", body: jsonBody(body) });
export const apiPatch = (path, body) => apiRequest(path, { method: "PATCH", body: jsonBody(body) });
export const apiDelete = (path) => apiRequest(path, { method: "DELETE" });
export const apiUpload = (path, formData) => apiRequest(path, { method: "POST", body: formData });

export { API_BASE };
