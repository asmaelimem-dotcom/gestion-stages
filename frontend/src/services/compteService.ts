import type { AgentRH, Compte, CompteInput, Mentor, Stagiaire } from "@/types";
import { api } from "./api";

type Personne<T> = Omit<T, "id"> & { id?: number };

/** Comptes (administrateur) et informations personnelles (RH : mentors, stagiaires, agents RH). */
export const compteService = {
  async getAll(): Promise<Compte[]> {
    return (await api.get<Compte[]>("/comptes")).data;
  },
  async create(input: CompteInput): Promise<Compte> {
    return (await api.post<Compte>("/comptes", input)).data;
  },
  async update(id: number, input: CompteInput): Promise<Compte> {
    return (await api.put<Compte>(`/comptes/${id}`, input)).data;
  },
  async remove(id: number): Promise<void> {
    await api.delete(`/comptes/${id}`);
  },
  async setActif(id: number, actif: boolean): Promise<Compte> {
    return (await api.patch<Compte>(`/comptes/${id}/actif`, { actif })).data;
  },
  async resetMotDePasse(id: number): Promise<{ motDePasseTemporaire: string }> {
    return (await api.post<{ motDePasseTemporaire: string }>(`/comptes/${id}/reset-mdp`)).data;
  },

  // Mentors
  async getMentors(): Promise<Mentor[]> {
    return (await api.get<Mentor[]>("/mentors")).data;
  },
  async saveMentor(m: Personne<Mentor>): Promise<Mentor> {
    return (m.id ? await api.put<Mentor>(`/mentors/${m.id}`, m) : await api.post<Mentor>("/mentors", m)).data;
  },
  async removeMentor(id: number): Promise<void> {
    await api.delete(`/mentors/${id}`);
  },

  // Stagiaires
  async getStagiaires(): Promise<Stagiaire[]> {
    return (await api.get<Stagiaire[]>("/stagiaires")).data;
  },
  async saveStagiaire(s: Personne<Stagiaire>): Promise<Stagiaire> {
    return (s.id ? await api.put<Stagiaire>(`/stagiaires/${s.id}`, s) : await api.post<Stagiaire>("/stagiaires", s)).data;
  },
  async removeStagiaire(id: number): Promise<void> {
    await api.delete(`/stagiaires/${id}`);
  },

  // Agents RH
  async getAgentsRH(): Promise<AgentRH[]> {
    return (await api.get<AgentRH[]>("/agents-rh")).data;
  },
  async saveAgentRH(a: Personne<AgentRH>): Promise<AgentRH> {
    return (a.id ? await api.put<AgentRH>(`/agents-rh/${a.id}`, a) : await api.post<AgentRH>("/agents-rh", a)).data;
  },
  async removeAgentRH(id: number): Promise<void> {
    await api.delete(`/agents-rh/${id}`);
  },
};
