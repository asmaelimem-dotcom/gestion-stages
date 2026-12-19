import type { AuthResponse } from "@/types";
import { api } from "./api";

/** Authentification réelle : POST /api/auth/login (aucune connexion simulée). */
export const authService = {
  async login(login: string, mdp: string): Promise<AuthResponse> {
    return (await api.post<AuthResponse>("/auth/login", { login, mdp })).data;
  },
  async motDePasseOublie(login: string): Promise<{ message: string }> {
    return (await api.post<{ message: string }>("/auth/forgot-password", { login })).data;
  },
};
