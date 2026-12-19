/**
 * COMPTES DE DÉMONSTRATION — unique endroit du front où figurent des identifiants.
 *
 * - Utilisés UNIQUEMENT pour préremplir le formulaire de connexion quand on clique sur un rôle.
 * - Actifs seulement si VITE_DEMO_MODE=true (fichier .env / .env.development).
 * - Ils ne servent JAMAIS à décider d'un accès : la connexion passe toujours par
 *   POST /api/auth/login et c'est le backend qui vérifie le mot de passe (BCrypt).
 *
 * ⚠ En production : VITE_DEMO_MODE=false et comptes de démo supprimés/modifiés en base.
 */
export const DEMO_MODE = import.meta.env.VITE_DEMO_MODE === "true";

const COMPTES = [
  { role: "ADMIN", label: "Administrateur", login: "admin@devtec.com", mdp: "Admin@123" },
  { role: "RESPONSABLE_RH", label: "Responsable RH", login: "rh@devtec.com", mdp: "Rh@12345" },
  { role: "MENTOR", label: "Mentor", login: "mentor@devtec.com", mdp: "Mentor@123" },
  { role: "STAGIAIRE", label: "Stagiaire", login: "stagiaire@devtec.com", mdp: "Stagiaire@123" },
];

/** Liste vide quand le mode démo est désactivé : aucun identifiant n'est alors exposé à l'interface. */
export const DEMO_ACCOUNTS = DEMO_MODE ? COMPTES : [];

/** Libellés des rôles affichés sous « Votre accès à la plateforme dépend du rôle… » (sans identifiants). */
export const ROLES_PLATEFORME = COMPTES.map(({ role, label }) => ({ role, label }));
