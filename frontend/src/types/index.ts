// Rôles renvoyés par l'API Spring Boot (enum Role côté backend).
export type Role = "ADMIN" | "RESPONSABLE_RH" | "MENTOR" | "STAGIAIRE";
export type Niveau = "LICENCE" | "MASTERE" | "INGENIEUR";
export type StatutCandidature = "EN_ATTENTE" | "ACCEPTEE" | "REFUSEE";

export interface Utilisateur {
  id: number;
  nom: string;
  prenom: string;
  adresse: string;
  email: string;
  telephone: string;
  specialite?: string | undefined;   // renseigné pour un mentor
  niveauEtudes?: Niveau | undefined; // renseigné pour un stagiaire
}
export interface Mentor extends Utilisateur { specialite: string }
export type AgentRH = Utilisateur;
export interface Stagiaire extends Utilisateur { niveauEtudes?: Niveau }

export interface Compte {
  id: number;
  login: string;
  mdp?: string | undefined;
  role: Role;
  actif: boolean;
  utilisateur: Utilisateur;
}

export interface Competence { id: number; libelle: string }
export interface NiveauEtudes { id: number; niveau: Niveau }
export interface CompetenceRequise { competence: Competence; poids: number }
export interface Tache { id: number; libelle: string; terminee: boolean; projetId: number }

export interface ProjetStage {
  id: number;
  titre: string;
  description?: string | undefined;
  dateDebut: string;
  dateFin: string;
  duree: number; // en mois
  objectifs: string[];
  niveauxEtudes: NiveauEtudes[];
  competencesRequises: CompetenceRequise[];
  mentor: Mentor | null;
  taches: Tache[];
  publie: boolean;
  dateLimite: string | null;
}

export interface Candidature {
  id: number;
  nomCandidate: string;
  prenom: string;
  adresse: string;
  email: string;
  telephone: string;
  dateCandidature: string;
  statut: StatutCandidature;
  score: number;
  niveauEtudes: NiveauEtudes;
  competences: Competence[];
  cvNom: string;
  projet: ProjetStage;
}

export interface ConventionStage {
  id?: number;
  numero: string;
  dateCreation: string;
  candidature: Candidature;
  projet: ProjetStage;
  mentor: Mentor | null;
}

/** Réponse de GET /api/stagiaire/mon-stage (écran « Mon stage »). */
export interface MonStage {
  stagiaire: Utilisateur;
  candidature: Candidature | null;
  projet: ProjetStage | null;
  mentor: Mentor | null;
  convention: ConventionStage | null;
  progression: number;
}

export interface AuthResponse { token: string; role: Role; login: string; utilisateur: Utilisateur }

export interface CandidatureInput {
  nomCandidate: string;
  prenom: string;
  adresse: string;
  email: string;
  telephone: string;
  niveau: Niveau;
  competenceIds: number[];
  cvNom: string;
  projetId: number;
}

export interface ProjetInput {
  titre: string;
  description?: string | undefined;
  dateDebut: string;
  dateFin: string;
  duree: number;
  objectifs: string[];
  niveaux: Niveau[];
  competencesRequises: { competenceId: number; poids: number }[];
  mentorId?: number | null;
}

export interface CompteInput {
  login: string;
  mdp?: string | undefined;
  role: Role;
  nom: string;
  prenom: string;
  email: string;
  telephone: string;
  adresse: string;
}

export const NIVEAU_LABELS: Record<Niveau, string> = {
  LICENCE: "Licence",
  MASTERE: "Mastère",
  INGENIEUR: "Ingénieur",
};
export const STATUT_LABELS: Record<StatutCandidature, string> = {
  EN_ATTENTE: "En attente",
  ACCEPTEE: "Acceptée",
  REFUSEE: "Refusée",
};
export const ROLE_LABELS: Record<Role, string> = {
  ADMIN: "Administrateur",
  RESPONSABLE_RH: "Responsable RH",
  MENTOR: "Mentor",
  STAGIAIRE: "Stagiaire",
};
