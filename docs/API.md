# Contrat d'API REST — Gestion des stages DevTec

Base : `http://localhost:8080/api` · Format : JSON · Dates : `AAAA-MM-JJ`
Authentification : en-tête `Authorization: Bearer <jeton JWT>` (obtenu par `POST /api/auth/login`).
Documentation interactive : **http://localhost:8080/swagger-ui.html** (bouton « Authorize » pour coller le jeton).

Rôles : `ADMIN`, `RESPONSABLE_RH`, `MENTOR`, `STAGIAIRE`. « Public » = sans jeton (candidat sans compte).

## Format des erreurs

Toutes les erreurs ont la même forme (classe `ApiErreur`, construite par `GlobalExceptionHandler`) :

```json
{ "timestamp": "2026-12-01T10:15:00", "status": 400, "erreur": "Requête invalide",
  "message": "Adresse e-mail invalide.", "chemin": "/api/candidatures",
  "details": { "email": "Adresse e-mail invalide." } }
```

| Code | Signification |
|---|---|
| 400 | Données invalides (Bean Validation) ou règle de gestion non respectée (date limite dépassée, dateFin ≤ dateDebut…) |
| 401 | Pas de jeton, jeton invalide/expiré, identifiants incorrects, compte désactivé |
| 403 | Jeton valide mais rôle insuffisant (ou ressource d'un autre mentor) |
| 404 | Ressource introuvable |
| 409 | Conflit : doublon (login, candidature, convention) ou ressource encore utilisée |

---

## 1. Authentification — `AuthController`

| Méthode | URL | Accès | Corps → Réponse | Écran du front |
|---|---|---|---|---|
| POST | `/auth/login` | Public | `{login, mdp}` → `{token, role, login, utilisateur}` | `/login` (LoginPage) |
| POST | `/auth/forgot-password` | Public | `{login}` → `{message}` (réponse générique, e-mail simulé) | `/login` (« Mot de passe oublié ? ») |
| GET | `/auth/me` | Connecté | → `Utilisateur` | (disponible, non utilisé) |

Exemple de réponse de connexion :
```json
{ "token": "eyJhbGciOi...", "role": "MENTOR", "login": "mentor@devtec.com",
  "utilisateur": { "id": 4, "nom": "Ben Salah", "prenom": "Karim", "adresse": "Sfax",
                   "email": "k.bensalah@devtec.com", "telephone": "+216 22 100 200",
                   "specialite": "Développement back-end et mobile" } }
```

## 2. Comptes (administrateur) — `CompteController`

| Méthode | URL | Accès | Corps → Réponse | Écran |
|---|---|---|---|---|
| GET | `/comptes` | ADMIN | → `Compte[]` | `/admin` |
| POST | `/comptes` | ADMIN | `CompteInput` → `Compte` (201) | `/admin` (Nouveau compte) |
| PUT | `/comptes/{id}` | ADMIN | `CompteInput` → `Compte` (rôle modifiable) | `/admin` (Modifier) |
| DELETE | `/comptes/{id}` | ADMIN | → 204 | `/admin` (Supprimer) |
| PATCH | `/comptes/{id}/actif` | ADMIN | `{actif}` → `Compte` | `/admin` (interrupteur Actif) |
| POST | `/comptes/{id}/reset-mdp` | ADMIN | → `{motDePasseTemporaire}` | `/admin` (Réinitialiser) |

`Compte = {id, login, role, actif, utilisateur}` · `CompteInput = {login, mdp?, role, nom, prenom, email, telephone, adresse, specialite?}`

## 3. Personnes (informations personnelles) — `PersonneController`

| Méthode | URL | Accès | Écran |
|---|---|---|---|
| GET | `/mentors` | RH, ADMIN | `/rh/personnes` (onglet Mentors), `/rh/projets` (liste déroulante) |
| POST / PUT / DELETE | `/mentors`, `/mentors/{id}` | RH | `/rh/personnes` |
| GET | `/mentors/{id}/projets` | RH, ADMIN, MENTOR (ses projets uniquement) | `/mentor`, `/mentor/stagiaires` |
| GET | `/stagiaires` | RH, ADMIN | `/rh/personnes` (onglet Stagiaires) |
| POST / PUT / DELETE | `/stagiaires`, `/stagiaires/{id}` | RH | `/rh/personnes` |
| GET | `/agents-rh` | RH, ADMIN | `/rh/personnes` (onglet Agents RH) |
| POST / PUT / DELETE | `/agents-rh`, `/agents-rh/{id}` | RH | `/rh/personnes` |

Corps : `PersonneInput = {nom, prenom, email, telephone, adresse, specialite?, niveauEtudes?}`.
Un mentor qui encadre encore un projet ne peut pas être supprimé (409).

## 4. Référentiels — `ReferentielController`

| Méthode | URL | Accès | Écran |
|---|---|---|---|
| GET | `/competences` | Public | `/candidat` (filtre), `/candidat/projets/$id` (formulaire), `/mentor`, `/rh/competences` |
| POST / PUT / DELETE | `/competences`, `/competences/{id}` | RH | `/rh/competences` |
| GET | `/niveaux` | Public | `/rh/competences` |
| POST / DELETE | `/niveaux`, `/niveaux/{id}` | RH | (API uniquement : les 3 niveaux sont fixés par l'énoncé) |

## 5. Projets et tâches — `ProjetController`

| Méthode | URL | Accès | Corps → Réponse | Écran |
|---|---|---|---|---|
| GET | `/projets` | RH, ADMIN (tous) ; MENTOR (les siens) | → `ProjetStage[]` | `/rh/projets`, `/rh/candidatures` (filtre) |
| GET | `/projets/catalogue` | Public | → projets **publiés** | `/candidat` |
| GET | `/projets/{id}` | Public si publié ; sinon RH / mentor du projet / stagiaire du projet | → `ProjetStage` | `/candidat/projets/$id`, `/mentor/projets/$id` |
| POST | `/projets` | RH, MENTOR | `ProjetInput` → `ProjetStage` (201) | `/mentor` (Nouveau projet) |
| PUT | `/projets/{id}` | RH, mentor du projet | `ProjetInput` → `ProjetStage` | `/mentor` (Modifier) |
| DELETE | `/projets/{id}` | RH, mentor du projet | → 204 (tâches supprimées avec le projet) | `/mentor`, `/rh/projets` |
| PATCH | `/projets/{id}/publication` | RH | `{publie, dateLimite}` → `ProjetStage` | `/rh/projets` (Publication) |
| PATCH | `/projets/{id}/mentor` | RH | `{mentorId}` → `ProjetStage` | `/rh/projets` (colonne Mentor) |
| GET | `/projets/{id}/candidatures/tri` | RH | → candidatures triées | (API — tri du cas d'utilisation) |
| GET | `/projets/{id}/taches` | Connecté (RH, mentor, stagiaire du projet) | → `Tache[]` | (les tâches sont aussi incluses dans `ProjetStage`) |
| POST | `/projets/{id}/taches` | RH, mentor du projet | `{libelle}` → `Tache` | `/mentor/projets/$id` |
| PATCH | `/projets/{id}/taches/{tid}` | RH, mentor du projet | `{libelle?, terminee?}` → `Tache` | `/mentor/projets/$id` (case à cocher, modifier) |
| DELETE | `/projets/{id}/taches/{tid}` | RH, mentor du projet | → 204 | `/mentor/projets/$id` |

```json
ProjetStage = { "id": 5, "titre": "Développement d'une application mobile", "description": "…",
  "dateDebut": "2026-06-01", "dateFin": "2026-09-30", "duree": 4,
  "objectifs": ["Créer une application mobile conviviale", "…"],
  "niveauxEtudes": [{"id":1,"niveau":"LICENCE"},{"id":3,"niveau":"INGENIEUR"}],
  "competencesRequises": [{"competence":{"id":13,"libelle":"Développement mobile"},"poids":5}, "…"],
  "mentor": { "id": 4, "nom": "Ben Salah", "prenom": "Karim", "specialite": "…", "…": "…" },
  "taches": [{"id":12,"libelle":"Créer des maquettes","terminee":true,"projetId":5}, "…"],
  "publie": true, "dateLimite": "2026-05-15" }
```
`ProjetInput = {titre, description?, dateDebut, dateFin, duree (ignoré : dérivé), objectifs[], niveaux[], competencesRequises[{competenceId, poids 1..5}], mentorId?}`

## 6. Candidatures — `CandidatureController`

| Méthode | URL | Accès | Corps → Réponse | Écran |
|---|---|---|---|---|
| GET | `/candidatures?projets=1,2&projetId=&niveau=&statut=` | RH, ADMIN ; MENTOR (ses projets) | → `Candidature[]` **triées** (niveau souhaité, puis score) | `/rh/candidatures`, `/rh/conventions`, `/mentor/stagiaires` |
| GET | `/candidatures/moi` | Connecté | → candidatures à l'e-mail de l'utilisateur | `/stagiaire/candidatures` |
| GET | `/candidatures/{id}` | RH | → `Candidature` | (API) |
| POST | `/candidatures` | **Public** | `CandidatureInput` → `Candidature` (201) ; 400 si date limite dépassée ; 409 si doublon | `/candidat/projets/$id` (formulaire) |
| PATCH | `/candidatures/{id}/statut` | RH | `{statut}` → `Candidature` (e-mail simulé) | `/rh/candidatures` (Accepter / Refuser) |
| POST | `/candidatures/{id}/accepter` · `/refuser` | RH | → `Candidature` | (API, équivalent du PATCH) |

`Candidature = {id, nomCandidate, prenom, adresse, email, telephone, dateCandidature, statut, score, niveauEtudes, competences[], cvNom, projet}`
`CandidatureInput = {nomCandidate, prenom, adresse, email, telephone, niveau, competenceIds[], cvNom, projetId}`

## 7. Conventions, espace stagiaire, tableau de bord — `ConventionController`

| Méthode | URL | Accès | Corps → Réponse | Écran |
|---|---|---|---|---|
| GET | `/conventions` | RH, ADMIN | → `ConventionStage[]` | `/rh/conventions` |
| GET | `/conventions/{numero}` | RH, ADMIN, mentor du projet, stagiaire concerné | → `ConventionStage` | `/rh/conventions/$numero` |
| POST | `/conventions` | RH | `{candidatureId}` → `ConventionStage` (numéro `NN-M-AAAA` généré) | `/rh/conventions` (Générer) |
| GET | `/stagiaire/mon-stage` | STAGIAIRE | → `{stagiaire, candidature, projet, mentor, convention, progression}` | `/stagiaire`, `/stagiaire/convention` |
| GET | `/dashboard` | Connecté | → statistiques selon le rôle | `/rh` (tableau de bord) |

`ConventionStage = {id, numero, dateCreation, candidature, projet, mentor}`
