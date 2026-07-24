import { apiDelete, apiGet, apiPatch, apiPost } from "./client";

export function listUsers({ q, page = 0, size = 20 } = {}) {
  const params = new URLSearchParams({ page, size });
  if (q) params.set("q", q);
  return apiGet(`/api/admin/users?${params.toString()}`);
}
export const updateUserStatus = (id, status) => apiPatch(`/api/admin/users/${id}/status`, { status });

export function listAdminProducts({ keyword, page = 0, size = 20 } = {}) {
  const params = new URLSearchParams({ page, size });
  if (keyword) params.set("keyword", keyword);
  return apiGet(`/api/admin/products?${params.toString()}`);
}
export const updateProductStatus = (id, status) => apiPatch(`/api/admin/products/${id}/status`, { status });
export const deleteAdminProduct = (id) => apiDelete(`/api/admin/products/${id}`);

export const listReports = ({ page = 0, size = 20 } = {}) => apiGet(`/api/admin/reports?page=${page}&size=${size}`);
export const markReportHandled = (id) => apiPatch(`/api/admin/reports/${id}`);

export const chargePoints = (userId, amount) => apiPost(`/api/admin/points/${userId}/charge`, { amount });
export const deductPoints = (userId, amount) => apiPost(`/api/admin/points/${userId}/deduct`, { amount });

export const listLogs = ({ page = 0, size = 20 } = {}) => apiGet(`/api/admin/logs?page=${page}&size=${size}`);
