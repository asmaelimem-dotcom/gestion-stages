import type { Candidature, CandidatureInput, StatutCandidature } from "@/types";
import { api } from "./api";

/** Candidatures — le tri (niveau d'études puis score) et le calcul du score sont faits par le backend. */
export const candidatureService = {
  async getAll(): Promise<Candidature[]> {
    return (await api.get<Candidature[]>("/candidatures")).data;
  },
  /** Candidatures de l'utilisateur connecté (le backend les retrouve grâce au jeton, l'e-mail n'est plus envoyé). */
  async getMesCandidatures(_email?: string): Promise<Candidature[]> {
    return (await api.get<Candidature[]>("/candidatures/moi")).data;
  },
  async getByProjets(projetIds: number[]): Promise<Candidature[]> {
    if (projetIds.length === 0) return [];
    return (await api.get<Candidature[]>("/candidatures", { params: { projets: projetIds.join(",") } })).data;
  },
  async soumettre(input: CandidatureInput): Promise<Candidature> {
    return (await api.post<Candidature>("/candidatures", input)).data;
  },
  async changerStatut(id: number, statut: StatutCandidature): Promise<Candidature> {
    return (await api.patch<Candidature>(`/candidatures/${id}/statut`, { statut })).data;
  },
};
