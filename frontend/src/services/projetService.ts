import type { ProjetInput, ProjetStage, Tache } from "@/types";
import { api } from "./api";

/** Projets de stage et tâches (composition : supprimer un projet supprime ses tâches). */
export const projetService = {
  async getAll(): Promise<ProjetStage[]> {
    return (await api.get<ProjetStage[]>("/projets")).data;
  },
  async getCatalogue(): Promise<ProjetStage[]> {
    return (await api.get<ProjetStage[]>("/projets/catalogue")).data;
  },
  async getById(id: number): Promise<ProjetStage> {
    return (await api.get<ProjetStage>(`/projets/${id}`)).data;
  },
  async getByMentor(mentorId: number): Promise<ProjetStage[]> {
    return (await api.get<ProjetStage[]>(`/mentors/${mentorId}/projets`)).data;
  },
  async create(input: ProjetInput): Promise<ProjetStage> {
    return (await api.post<ProjetStage>("/projets", input)).data;
  },
  async update(id: number, input: ProjetInput): Promise<ProjetStage> {
    return (await api.put<ProjetStage>(`/projets/${id}`, input)).data;
  },
  async remove(id: number): Promise<void> {
    await api.delete(`/projets/${id}`);
  },
  async publier(id: number, publie: boolean, dateLimite: string | null): Promise<ProjetStage> {
    return (await api.patch<ProjetStage>(`/projets/${id}/publication`, { publie, dateLimite })).data;
  },
  async affecterMentor(id: number, mentorId: number | null): Promise<ProjetStage> {
    return (await api.patch<ProjetStage>(`/projets/${id}/mentor`, { mentorId })).data;
  },
  async addTache(projetId: number, libelle: string): Promise<Tache> {
    return (await api.post<Tache>(`/projets/${projetId}/taches`, { libelle })).data;
  },
  async updateTache(projetId: number, tacheId: number, patch: Partial<Pick<Tache, "libelle" | "terminee">>): Promise<Tache> {
    return (await api.patch<Tache>(`/projets/${projetId}/taches/${tacheId}`, patch)).data;
  },
  async removeTache(projetId: number, tacheId: number): Promise<void> {
    await api.delete(`/projets/${projetId}/taches/${tacheId}`);
  },
};
