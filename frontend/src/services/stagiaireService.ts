import type { MonStage } from "@/types";
import { api } from "./api";

/** Espace stagiaire et tableau de bord. */
export const stagiaireService = {
  async monStage(): Promise<MonStage> {
    return (await api.get<MonStage>("/stagiaire/mon-stage")).data;
  },
};

/** Statistiques renvoyées par GET /api/dashboard (le contenu dépend du rôle connecté). */
export interface DashboardRH {
  projets: number;
  projetsPublies: number;
  candidatures: number;
  acceptees: number;
  conventions: number;
  parStatut: Record<"EN_ATTENTE" | "ACCEPTEE" | "REFUSEE", number>;
  parProjet: { projetId: number; titre: string; total: number }[];
}

export const dashboardService = {
  async get<T = Record<string, unknown>>(): Promise<T> {
    return (await api.get<T>("/dashboard")).data;
  },
};
