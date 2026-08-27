import axios from "axios";

const api = axios.create({ baseURL: import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api", timeout: 35000 });
api.interceptors.request.use((config) => {
  const token = localStorage.getItem("pf_token") || sessionStorage.getItem("pf_token");
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});
api.interceptors.response.use((response) => response, (error) => {
  if (error.response?.status === 401) {
    localStorage.removeItem("pf_token"); sessionStorage.removeItem("pf_token");
    if (!window.location.pathname.includes("login")) window.location.assign("/login");
  }
  return Promise.reject(error);
});
export const messageFrom = (error) => error.response?.data?.message || "Unable to complete that request. Please try again.";
export default api;
