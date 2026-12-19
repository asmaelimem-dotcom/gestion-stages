import type { Competence, NiveauEtudes } from "@/types";
import { api } from "./api";

export const competenceService = {
  async getAll(): Promise<Competence[]> {
    return (await api.get<Competence[]>("/competences")).data;
  },
  async getNiveaux(): Promise<NiveauEtudes[]> {
    return (await api.get<NiveauEtudes[]>("/niveaux")).data;
  },
  async create(libelle: string): Promise<Competence> {
    return (await api.post<Competence>("/competences", { libelle })).data;
  },
  async update(id: number, libelle: string): Promise<Competence> {
    return (await api.put<Competence>(`/competences/${id}`, { libelle })).data;
  },
  async remove(id: number): Promise<void> {
    await api.delete(`/competences/${id}`);
  },
};
