import type { ConventionStage } from "@/types";
import { api } from "./api";

/** Conventions — le numéro "NN-M-AAAA" est généré par le backend (genererNumeroConvention). */
export const conventionService = {
  async getAll(): Promise<ConventionStage[]> {
    return (await api.get<ConventionStage[]>("/conventions")).data;
  },
  async getByNumero(numero: string): Promise<ConventionStage> {
    return (await api.get<ConventionStage>(`/conventions/${encodeURIComponent(numero)}`)).data;
  },
  async generer(candidatureId: number): Promise<ConventionStage> {
    return (await api.post<ConventionStage>("/conventions", { candidatureId })).data;
  },
};
