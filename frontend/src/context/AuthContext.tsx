import { createContext, useCallback, useContext, useEffect, useState, type ReactNode } from "react";
import type { AuthResponse, Role, Utilisateur } from "@/types";
import { authService } from "@/services/authService";
import { EVT_NON_AUTORISE, SESSION_KEY, tokenStore } from "@/services/api";

interface Session { token: string; role: Role; login: string; utilisateur: Utilisateur }
interface AuthState {
  session: Session | null;
  ready: boolean;
  login: (login: string, mdp: string) => Promise<AuthResponse>;
  logout: () => void;
}

const AuthContext = createContext<AuthState | null>(null);

/** Tableau de bord de chaque rôle (redirection après connexion, d'après le rôle RENVOYÉ PAR L'API). */
export const ESPACE_PAR_ROLE: Record<Role, "/stagiaire" | "/rh" | "/mentor" | "/admin"> = {
  STAGIAIRE: "/stagiaire",
  RESPONSABLE_RH: "/rh",
  MENTOR: "/mentor",
  ADMIN: "/admin",
};

/** Lit la date d'expiration (exp) du JWT, sans vérifier la signature (c'est le rôle du backend). */
function jetonExpire(token: string): boolean {
  try {
    const payload = JSON.parse(atob(token.split(".")[1]!.replace(/-/g, "+").replace(/_/g, "/"))) as { exp?: number };
    return !payload.exp || payload.exp * 1000 < Date.now();
  } catch {
    return true;
  }
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [session, setSession] = useState<Session | null>(null);
  const [ready, setReady] = useState(false);

  useEffect(() => {
    // Restaure la session de l'onglet si le jeton est encore valide.
    const raw = sessionStorage.getItem(SESSION_KEY);
    const token = tokenStore.get();
    if (raw && token && !jetonExpire(token)) {
      try { setSession(JSON.parse(raw) as Session); } catch { tokenStore.clear(); }
    } else {
      tokenStore.clear();
    }
    setReady(true);

    // L'API a répondu 401 (jeton expiré) → on déconnecte ; RoleLayout redirige vers /login.
    const onNonAutorise = () => setSession(null);
    window.addEventListener(EVT_NON_AUTORISE, onNonAutorise);
    return () => window.removeEventListener(EVT_NON_AUTORISE, onNonAutorise);
  }, []);

  const login = useCallback(async (l: string, mdp: string) => {
    const res = await authService.login(l, mdp);
    const s: Session = { token: res.token, role: res.role, login: res.login, utilisateur: res.utilisateur };
    tokenStore.set(res.token);
    sessionStorage.setItem(SESSION_KEY, JSON.stringify(s));
    setSession(s);
    return res;
  }, []);

  const logout = useCallback(() => {
    tokenStore.clear();
    setSession(null);
  }, []);

  return <AuthContext.Provider value={{ session, ready, login, logout }}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error("useAuth doit être utilisé dans AuthProvider");
  return ctx;
}
