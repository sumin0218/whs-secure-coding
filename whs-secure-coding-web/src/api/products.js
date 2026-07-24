import { apiDelete, apiGet, apiPatch, apiPost, apiUpload } from "./client";

export function listProducts({ keyword, minPrice, maxPrice, page = 0, size = 20 } = {}) {
  const params = new URLSearchParams({ page, size });
  if (keyword) params.set("keyword", keyword);
  if (minPrice) params.set("minPrice", minPrice);
  if (maxPrice) params.set("maxPrice", maxPrice);
  return apiGet(`/api/products?${params.toString()}`);
}

export const getProduct = (id) => apiGet(`/api/products/${id}`);
export const createProduct = (data) => apiPost("/api/products", data);
export const updateProduct = (id, data) => apiPatch(`/api/products/${id}`, data);
export const deleteProduct = (id) => apiDelete(`/api/products/${id}`);

export function myProducts({ page = 0, size = 20 } = {}) {
  return apiGet(`/api/users/me/products?page=${page}&size=${size}`);
}

export function uploadProductImage(file) {
  const formData = new FormData();
  formData.append("file", file);
  return apiUpload("/api/products/images", formData);
}
