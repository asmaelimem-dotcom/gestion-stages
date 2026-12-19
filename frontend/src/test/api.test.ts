import { afterEach, describe, expect, it, vi } from "vitest";
import { AxiosError, AxiosHeaders, type InternalAxiosRequestConfig } from "axios";
import { api, ApiError, EVT_NON_AUTORISE, MSG_SERVEUR_INDISPONIBLE, tokenStore } from "@/services/api";
import { ESPACE_PAR_ROLE } from "@/context/AuthContext";

/** Rejoue l'intercepteur de réponse d'axios sur une erreur fabriquée. */
function intercepter(err: AxiosError): Promise<unknown> {
  const handlers = (api.interceptors.response as unknown as { handlers: { rejected: (e: unknown) => Promise<unknown> }[] }).handlers;
  return handlers[0]!.rejected(err);
}
const config = (url: string) => ({ url, headers: new AxiosHeaders() }) as InternalAxiosRequestConfig;

describe("couche API", () => {
  afterEach(() => tokenStore.clear());

  it("backend injoignable → message « Serveur indisponible »", async () => {
    const err = new AxiosError("Network Error", "ERR_NETWORK", config("/projets"));
    await expect(intercepter(err)).rejects.toMatchObject({ message: MSG_SERVEUR_INDISPONIBLE, status: 0 });
  });

  it("erreur métier → message français renvoyé par le backend", async () => {
    const err = new AxiosError("Bad Request", "ERR_BAD_REQUEST", config("/candidatures"), undefined, {
      status: 400, statusText: "", headers: {}, config: config("/candidatures"),
      data: { status: 400, message: "La date limite de candidature est dépassée." },
    });
    const e = await intercepter(err).catch((x: unknown) => x);
    expect(e).toBeInstanceOf(ApiError);
    expect((e as ApiError).message).toBe("La date limite de candidature est dépassée.");
  });

  it("401 hors connexion → jeton effacé et événement de déconnexion", async () => {
    tokenStore.set("jeton");
    const ecouteur = vi.fn();
    window.addEventListener(EVT_NON_AUTORISE, ecouteur);
    const err = new AxiosError("Unauthorized", "ERR_BAD_REQUEST", config("/comptes"), undefined, {
      status: 401, statusText: "", headers: {}, config: config("/comptes"), data: {},
    });
    await intercepter(err).catch(() => undefined);
    expect(tokenStore.get()).toBeNull();
    expect(ecouteur).toHaveBeenCalledOnce();
    window.removeEventListener(EVT_NON_AUTORISE, ecouteur);
  });

  it("chaque rôle renvoyé par l'API a son tableau de bord", () => {
    expect(ESPACE_PAR_ROLE.ADMIN).toBe("/admin");
    expect(ESPACE_PAR_ROLE.RESPONSABLE_RH).toBe("/rh");
    expect(ESPACE_PAR_ROLE.MENTOR).toBe("/mentor");
    expect(ESPACE_PAR_ROLE.STAGIAIRE).toBe("/stagiaire");
  });
});

describe("comptes de démonstration", () => {
  it("désactivés hors mode démo : aucun identifiant exposé", async () => {
    vi.stubEnv("VITE_DEMO_MODE", "false");
    vi.resetModules();
    const m = await import("@/config/demoAccounts");
    expect(m.DEMO_MODE).toBe(false);
    expect(m.DEMO_ACCOUNTS).toHaveLength(0);
    expect(m.ROLES_PLATEFORME.map((r) => r.label)).toEqual(["Administrateur", "Responsable RH", "Mentor", "Stagiaire"]);
    vi.unstubAllEnvs();
  });

  it("activés avec VITE_DEMO_MODE=true : 4 comptes, un par rôle", async () => {
    vi.stubEnv("VITE_DEMO_MODE", "true");
    vi.resetModules();
    const m = await import("@/config/demoAccounts");
    expect(m.DEMO_ACCOUNTS.map((d) => d.login)).toEqual(["admin@devtec.com", "rh@devtec.com", "mentor@devtec.com", "stagiaire@devtec.com"]);
    vi.unstubAllEnvs();
  });
});
