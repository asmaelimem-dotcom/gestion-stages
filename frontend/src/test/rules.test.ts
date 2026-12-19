import { describe, expect, it } from "vitest";
import { calculerScore, dateLimiteDepassee, genererNumeroConvention, progressionTaches } from "@/lib/rules";
import type { ProjetStage } from "@/types";

const projet = {
  competencesRequises: [
    { competence: { id: 1, libelle: "Java" }, poids: 5 },
    { competence: { id: 2, libelle: "React" }, poids: 3 },
    { competence: { id: 3, libelle: "SQL" }, poids: 2 },
  ],
  niveauxEtudes: [{ id: 2, niveau: "MASTERE" }],
  dateLimite: "2026-06-30",
} as unknown as ProjetStage;

describe("règles métier", () => {
  it("score pondéré par les poids", () => {
    expect(calculerScore(projet, [{ id: 1, libelle: "Java" }, { id: 3, libelle: "SQL" }], "MASTERE")).toBe(70);
  });
  it("niveau non souhaité réduit le score", () => {
    expect(calculerScore(projet, [{ id: 1, libelle: "Java" }, { id: 3, libelle: "SQL" }], "LICENCE")).toBe(56);
  });
  it("numéro de convention de juin : 3e stagiaire", () => {
    expect(genererNumeroConvention(new Date(2026, 6, 2), ["01-6-2026", "02-6-2026", "05-1-2026"])).toBe("03-6-2026");
  });
  it("numéro de convention de janvier", () => {
    expect(genererNumeroConvention(new Date(2026, 1, 10), [])).toBe("01-1-2026");
  });
  it("date limite dépassée", () => {
    expect(dateLimiteDepassee(projet, new Date(2026, 6, 1))).toBe(true);
    expect(dateLimiteDepassee(projet, new Date(2026, 5, 30, 12))).toBe(false);
  });
  it("progression des tâches", () => {
    expect(progressionTaches([{ terminee: true }, { terminee: false }, { terminee: true }, { terminee: true }])).toBe(75);
  });
});
