import axios, { AxiosError } from "axios";

/**
 * Couche d'accès CENTRALISÉE à l'API Spring Boot.
 * - baseURL lue dans .env (VITE_API_URL), ex. http://localhost:8080/api
 * - intercepteur de requête : ajoute « Authorization: Bearer <jeton> »
 * - intercepteur de réponse : transforme toute erreur en Error avec un message en français
 *   (celui renvoyé par le backend) ; un 401 déclenche la déconnexion.
 */

export const TOKEN_KEY = "devtec_token";
export const SESSION_KEY = "devtec_session";
/** Événement émis quand l'API répond 401 (jeton expiré/invalide) : AuthContext déconnecte l'utilisateur. */
export const EVT_NON_AUTORISE = "devtec:non-autorise";

export const API_URL: string = import.meta.env["VITE_API_URL"] ?? "http://localhost:8080/api";

/**
 * Stockage du jeton : sessionStorage (effacé à la fermeture de l'onglet), moins exposé que localStorage.
 * Le jeton n'est jamais utilisé pour décider d'un accès côté client : c'est le backend qui contrôle.
 */
export const tokenStore = {
  get: (): string | null => (typeof window === "undefined" ? null : sessionStorage.getItem(TOKEN_KEY)),
  set: (t: string) => sessionStorage.setItem(TOKEN_KEY, t),
  clear: () => {
    sessionStorage.removeItem(TOKEN_KEY);
    sessionStorage.removeItem(SESSION_KEY);
  },
};

export const api = axios.create({
  baseURL: API_URL,
  headers: { "Content-Type": "application/json" },
  timeout: 15000,
});

api.interceptors.request.use((config) => {
  const token = tokenStore.get();
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

/** Format des erreurs du backend (GlobalExceptionHandler → ApiErreur). */
interface ApiErreur { status?: number; message?: string; details?: Record<string, string> }

/** Erreur enrichie : status HTTP et détails de validation éventuels. */
export class ApiError extends Error {
  constructor(message: string, public status: number, public details?: Record<string, string>) {
    super(message);
    this.name = "ApiError";
  }
}

export const MSG_SERVEUR_INDISPONIBLE = "Serveur indisponible, lancez le backend (mvn spring-boot:run) puis réessayez.";

api.interceptors.response.use(
  (r) => r,
  (err: AxiosError<ApiErreur>) => {
    // Pas de réponse du tout : backend arrêté, mauvaise URL ou CORS.
    if (!err.response) {
      return Promise.reject(new ApiError(MSG_SERVEUR_INDISPONIBLE, 0));
    }
    const { status, data } = err.response;
    const estLogin = (err.config?.url ?? "").includes("/auth/login");
    let message = data?.message;
    if (!message) {
      if (status === 401) message = "Votre session a expiré. Veuillez vous reconnecter.";
      else if (status === 403) message = "Accès refusé : votre rôle ne permet pas cette action.";
      else if (status === 404) message = "Ressource introuvable.";
      else message = "Une erreur est survenue. Réessayez.";
    }
    // 401 hors connexion = jeton expiré ou invalide → déconnexion + retour à l'écran de connexion.
    if (status === 401 && !estLogin && typeof window !== "undefined") {
      tokenStore.clear();
      window.dispatchEvent(new Event(EVT_NON_AUTORISE));
    }
    return Promise.reject(new ApiError(message, status, data?.details));
  },
);
