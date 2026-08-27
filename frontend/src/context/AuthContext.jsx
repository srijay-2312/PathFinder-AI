import { createContext, useContext, useMemo, useState } from "react";
import api from "../services/api";

const AuthContext = createContext(null);
export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => JSON.parse(localStorage.getItem("pf_user") || sessionStorage.getItem("pf_user") || "null"));
  function persist(data, remember = false) {
    const storage = remember ? localStorage : sessionStorage;
    storage.setItem("pf_token", data.accessToken); storage.setItem("pf_user", JSON.stringify(data.user)); setUser(data.user);
  }
  async function login(payload, remember) { const { data } = await api.post("/auth/login", payload); persist(data, remember); return data.user; }
  async function register(payload) { const { data } = await api.post("/auth/register", payload); persist(data); return data.user; }
  function logout() { [localStorage, sessionStorage].forEach((s) => { s.removeItem("pf_token"); s.removeItem("pf_user"); }); setUser(null); }
  const value = useMemo(() => ({ user, setUser, login, register, logout, isAuthenticated: Boolean(user) }), [user]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
export const useAuth = () => useContext(AuthContext);
