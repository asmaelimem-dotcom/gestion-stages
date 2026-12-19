/*
 * Règles métier côté front — utilisées pour l'AFFICHAGE uniquement (badge « Clôturé », barre de progression).
 * La référence est le backend (GestionStagesService) : c'est lui qui calcule le score, trie les candidatures,
 * génère le numéro de convention et refuse une candidature hors délai.
 */
import type { Competence, Niveau, ProjetStage } from "@/types";

/** Score /100 : part du poids des compétences requises que le candidat possède, -20 % si niveau non souhaité. */
export function calculerScore(projet: ProjetStage, competences: Competence[], niveau: Niveau): number {
  const total = projet.competencesRequises.reduce((s, c) => s + c.poids, 0);
  if (total === 0) return 0;
  const ids = new Set(competences.map((c) => c.id));
  const obtenu = projet.competencesRequises
    .filter((c) => ids.has(c.competence.id))
    .reduce((s, c) => s + c.poids, 0);
  const niveauOk = projet.niveauxEtudes.some((n) => n.niveau === niveau);
  return Math.round((obtenu / total) * 100 * (niveauOk ? 1 : 0.8));
}

/** Session : 1 (janvier–mai) ou 6 (juin–décembre). */
export function sessionDuMois(date: Date): 1 | 6 {
  return date.getMonth() + 1 >= 6 ? 6 : 1;
}

/** Numéro "NN-M-AAAA" : NN = rang du stagiaire dans la session. */
export function genererNumeroConvention(date: Date, existants: string[]): string {
  const m = sessionDuMois(date);
  const a = date.getFullYear();
  const suffixe = `-${m}-${a}`;
  const max = existants
    .filter((n) => n.endsWith(suffixe))
    .reduce((acc, n) => Math.max(acc, parseInt(n.split("-")[0] ?? "0", 10)), 0);
  return `${String(max + 1).padStart(2, "0")}${suffixe}`;
}

export function dateLimiteDepassee(projet: ProjetStage, now: Date = new Date()): boolean {
  if (!projet.dateLimite) return false;
  const limite = new Date(projet.dateLimite + "T23:59:59");
  return now > limite;
}

export function progressionTaches(taches: { terminee: boolean }[]): number {
  if (taches.length === 0) return 0;
  return Math.round((taches.filter((t) => t.terminee).length / taches.length) * 100);
}
