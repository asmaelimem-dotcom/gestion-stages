# Plan de tests — module « gérer stages » (JUnit 5)

Ce plan suit le processus de test vu en cours :
**cas de test → données de test → oracle (résultat attendu) → exécution → comparaison → verdict (succès/échec)**.

- Outils : JUnit 5 (`@Test`, `@BeforeEach`, `@AfterEach`, `@BeforeAll`, `@AfterAll`, `@Disabled`, `@Nested`, `@DisplayName`),
  Mockito (doublures des dépôts), `@DataJpaTest` (persistance), `@SpringBootTest` + MockMvc (API REST sécurisée).
- Assertions utilisées : `assertEquals`, `assertTrue`, `assertFalse`, `assertNull`, `assertNotNull`, `assertSame`,
  `assertNotSame`, `assertThrows`, `assertDoesNotThrow`, `fail`.
- Lancement : `cd backend && mvn test` → rapports dans `backend/target/surefire-reports/`.
- Chaque test porte dans son `@DisplayName` l'identifiant **CT-xx** de ce tableau.

> **État de la vérification avant livraison** (voir README, section « Vérifications effectuées »).
> L'environnement de génération n'avait pas accès à Maven Central : `mvn test` n'a pas pu y être exécuté.
> - **CT-01 à CT-29** : la classe métier `GestionStagesService` et les entités ont été **réellement compilées
>   (javac)** et chaque oracle a été rejoué par un programme de vérification. La colonne « Résultat obtenu »
>   indique la valeur effectivement calculée.
> - **CT-30 à CT-73** : résultat à relever lors de votre exécution de `mvn test` (colonne à compléter :
>   « Succès » si la ligne est verte dans l'IDE ou absente des échecs du rapport Surefire).

## 1. Tests unitaires — `GestionStagesServiceTest` (sans base, dépôts simulés par Mockito)

Projet de référence (`DonneesDeTest.projetReference()`) : compétences **Java (poids 5), React (3), SQL (2)** → total 10 ;
niveau souhaité : **MASTERE** ; dates 01/06/2026 → 30/09/2026 ; date limite 15/05/2026. Date du jour figée : **01/05/2026**.

| Cas | Méthode | Données de test | Résultat attendu (oracle) | Résultat obtenu | Verdict |
|---|---|---|---|---|---|
| CT-01 | calculerScore | MASTERE ; Java + SQL | 7/10 × 100 × 1 = **70** | 70 | Succès |
| CT-02 | calculerScore | LICENCE (non souhaité) ; Java + SQL | 7/10 × 100 × 0,8 = **56** | 56 | Succès |
| CT-03 | calculerScore | MASTERE ; Java + React + SQL | **100** | 100 | Succès |
| CT-04 | calculerScore | MASTERE ; Python (non requise) | **0** | 0 | Succès |
| CT-05 | calculerScore | MASTERE ; Java ×3 (doublons) | **50** (doublons comptés une fois) | 50 | Succès |
| CT-06 | calculerScore | MASTERE ; liste vide | **0** | 0 | Succès |
| CT-07 | calculerScore | projet sans compétence requise | **0** (pas de division par 0) | 0 | Succès |
| CT-08 | calculerScore | candidature `null` | `IllegalArgumentException` | exception levée | Succès |
| CT-09 | calculerScore | INGENIEUR ; Java + React | 0 ≤ score ≤ 100 | 64 | Succès |
| CT-10 | genererNumeroConvention(6, 2026) | conventions existantes : 01-6-2026, 02-6-2026 | **"03-6-2026"** (exemple de l'énoncé) | "03-6-2026" | Succès |
| CT-11 | genererNumeroConvention(1, 2027) | aucune convention | **"01-1-2027"** | "01-1-2027" | Succès |
| CT-12 | prochainNumero | {01-6-2026, 02-6-2026, 05-1-2026} puis {01-6-2026, 03-6-2026} | "03-6-2026" puis "04-6-2026" | "03-6-2026" / "04-6-2026" | Succès |
| CT-13 | genererNumeroConvention(3, 2026) | mois = 3 | `IllegalArgumentException` (mois 1 ou 6) | exception levée | Succès |
| CT-14 | prochainNumero / formaterNumero | existants = `null` ; rang = 100 | "01-6-2026" ; "100-6-2026" | identiques | Succès |
| CT-15 | sessionRecrutement | 01/02/2027 ; 01/06/2026 ; 01/07/2026 | 1 ; 6 ; 6 | 1 ; 6 ; 6 | Succès |
| CT-16 | verifierDelaiCandidature | limite 15/05/2026 (avant) | `true` | true | Succès |
| CT-17 | verifierDelaiCandidature | limite = aujourd'hui (le jour même) | `true` | true | Succès |
| CT-18 | verifierDelaiCandidature | limite 30/04/2026 (dépassée) | `false` | false | Succès |
| CT-19 | verifierDelaiCandidature | limite `null` | `true` | true | Succès |
| CT-20 | trierCandidatures | Licence (80), Master (70), Master (100) | Master100, Master70, Licence ; nouvelle liste | ordre identique ; liste différente | Succès |
| CT-21 | trierCandidatures | 2 Masters à 50, dates 20/04 et 02/04 | celui du 02/04 en premier | 02/04 en premier | Succès |
| CT-22 | trierCandidatures | liste vide ; `null` | liste vide (jamais `null`) | listes vides | Succès |
| CT-23 | trierCandidatures(projet) | dépôt simulé : A (50), B (80) | [B, A] ; dépôt appelé 1 fois | [B, A] | Succès |
| CT-24 | filtrerParNiveau | L, M, I ; filtre MASTERE ; filtre `null` ; liste `null` | [M] ; 3 éléments ; vide | identiques | Succès |
| CT-25 | validerDatesProjet | 01/06/2026 → 30/09/2026 | aucune exception | aucune exception | Succès |
| CT-26 | validerDatesProjet | 30/09/2026 → 01/06/2026 | `RegleMetierException` « La date de fin doit être postérieure… » | message identique | Succès |
| CT-27 | validerDatesProjet | dates égales ; début `null` | `RegleMetierException` | exception levée | Succès |
| CT-28 | getDuree (attribut dérivé) | 01/06/2026 → 30/09/2026 | **4** mois | 4 | Succès |
| CT-29 | calculerProgression | 3 tâches terminées sur 4 ; liste vide ; `null` | 75 ; 0 ; 0 | 75 ; 0 ; 0 | Succès |
| CT-30 | (bonus ancienneté) | — | test **@Disabled** (illustration) | ignoré | Ignoré |

## 2. Tests unitaires des autres services (Mockito)

| Cas | Classe / méthode | Données de test | Résultat attendu | Résultat obtenu | Verdict |
|---|---|---|---|---|---|
| CT-31 | AuthService.login | mentor@devtec.com / Mentor@123 (hash BCrypt) | jeton renvoyé, rôle MENTOR, utilisateur id 4 | | |
| CT-32 | AuthService.login | mot de passe « mauvais » | `AuthentificationException` « Identifiant ou mot de passe incorrect. » ; aucun jeton généré | | |
| CT-33 | AuthService.login | login inconnu | même message (ne révèle pas l'existence du compte) | | |
| CT-34 | AuthService.login | compte désactivé | « Ce compte est désactivé… » | | |
| CT-35 | BCrypt | mot de passe Mentor@123 | stocké ≠ clair, préfixe `$2a$`, `matches` = vrai | | |
| CT-36 | AuthService.motDePasseOublie | login inconnu | message générique, aucun e-mail | | |
| CT-37 | CandidatureService.soumettre | 01/05/2026, limite 15/05 ; compétences [1, 3, 1] | statut EN_ATTENTE, date du jour, 2 compétences | | |
| CT-38 | CandidatureService.soumettre | 16/05/2026 (après la limite) | `RegleMetierException` « La date limite de candidature est dépassée. », rien enregistré | | |
| CT-39 | CandidatureService.soumettre | 15/05/2026 (le jour même) | aucune exception | | |
| CT-40 | CandidatureService.soumettre | même e-mail déjà candidat au projet | exception de type conflit (409) | | |
| CT-41 | CandidatureService.soumettre | projet non publié | `RegleMetierException` | | |
| CT-42 | CandidatureService.accepterCandidature | candidature EN_ATTENTE | ACCEPTEE, stagiaire créé et lié, e-mail d'acceptation | | |
| CT-43 | CandidatureService.refuserCandidature | candidature déjà ACCEPTEE | `RegleMetierException`, aucun e-mail | | |
| CT-44 | ConventionService.generer | acceptée, stage juin 2026, 2 conventions existantes | convention **"03-6-2026"** datée du 20/05/2026 | | |
| CT-45 | ConventionService.generer | candidature EN_ATTENTE | `RegleMetierException`, rien enregistré | | |
| CT-46 | ConventionService.generer | convention déjà existante | conflit (409) | | |
| CT-47 | JwtService | jeton généré pour rh@devtec.com | login extrait = rh@devtec.com | | |
| CT-48 | JwtService | jeton modifié / autre clé / vide | rejeté (Optional vide) | | |
| CT-49 | JwtService | clé de 6 caractères | `IllegalStateException` | | |
| CT-50 | EntityMapper | Master, Java + SQL | DTO avec score = 70 | | |
| CT-51 | EntityMapper | projet + mentor | durée 4, 2 objectifs, spécialité du mentor | | |
| CT-52 | EntityMapper | agent RH ; `null` | `specialite` null, `niveauEtudes` null ; DTO null | | |

## 3. Tests d'intégration de la persistance — `RepositoryJpaTest` (`@DataJpaTest`, H2)

| Cas | Données de test | Résultat attendu | Résultat obtenu | Verdict |
|---|---|---|---|---|
| CT-53 | projet avec 2 tâches, puis suppression du projet | 2 tâches puis 0 (composition) | | |
| CT-54 | deux comptes avec le login rh@devtec.com | `DataIntegrityViolationException` (UNIQUE) | | |
| CT-55 | conventions 01-6-2026, 02-6-2026, 01-1-2027 | 2 conventions pour le suffixe « -6-2026 » | | |
| CT-56 | deux conventions pour la même candidature | `DataIntegrityViolationException` (UNIQUE) | | |

## 4. Tests d'intégration de l'API REST — `SecuriteEtApiIntegrationTest` (`@SpringBootTest` + MockMvc)

Base H2 chargée avec les données de démonstration ; date figée au **01/12/2026**.

| Cas | Requête | Données de test | Résultat attendu | Résultat obtenu | Verdict |
|---|---|---|---|---|---|
| CT-57 | POST /api/auth/login | rh@devtec.com / Rh@12345 | **200**, jeton, rôle RESPONSABLE_RH, prénom Hela | | |
| CT-58 | POST /api/auth/login | rh@devtec.com / faux | **401**, message français | | |
| CT-59 | POST /api/auth/login | compte désactivé ines.trabelsi | **401** | | |
| CT-60 | GET /api/comptes | sans jeton | **401** | | |
| CT-61 | GET /api/comptes | jeton RESPONSABLE_RH | **403** | | |
| CT-62 | GET /api/comptes | jeton ADMIN | **200**, 6 comptes | | |
| CT-63 | GET /api/candidatures | jeton falsifié | **401** | | |
| CT-64 | GET /api/projets/catalogue | sans jeton | **200**, 4 projets publiés dont « Développement d'une application mobile » | | |
| CT-65 | GET /api/candidatures?projetId=1 | jeton RH | ordre : Mehdi (100), Amira (80), Sarra | | |
| CT-66 | POST /api/candidatures | projet 5 (limite 15/05/2026) | **400** « La date limite de candidature est dépassée. » | | |
| CT-67 | POST /api/candidatures | projet 1, Master, Java + Spring Boot | **201**, EN_ATTENTE, score 67 | | |
| CT-68 | POST /api/candidatures | e-mail « pas-un-email » | **400**, détail `email` | | |
| CT-69 | POST /api/conventions | jeton RH, candidature de Mehdi (stage février 2027) | **201**, numéro **"01-1-2027"**, mentor Ben Salah | | |
| CT-70 | POST /api/conventions | jeton MENTOR | **403** | | |
| CT-71 | GET /api/stagiaire/mon-stage | jeton STAGIAIRE | projet mobile, convention 01-6-2026, progression 50 %, 10 tâches | | |
| CT-72 | PATCH /api/projets/2/taches/6 | jeton du mentor Karim (projet d'Ines) | **403** | | |
| CT-73 | POST /api/projets | jeton RH, dateFin < dateDebut | **400** « La date de fin doit être postérieure… » | | |

## 5. Tests du front (Vitest) — exécutés avant livraison

`cd frontend && npm test` → **3 fichiers, 14 tests, tous réussis** :
règles d'affichage (`rules.test.ts`), routage (`app-routing.test.tsx`), couche API et comptes de démo (`api.test.ts` :
message « Serveur indisponible », message d'erreur du backend, déconnexion sur 401, redirection par rôle, mode démo).

## 6. Couverture des exigences

| Exigence de l'énoncé / du TP | Cas de test |
|---|---|
| Score des candidatures (niveau + compétences pondérées) | CT-01 à CT-09, CT-50, CT-67 |
| Numéro de convention NN-M-AAAA (3e recruté en juin 2026 → 03-6-2026) | CT-10 à CT-15, CT-44, CT-55, CT-69 |
| Tri / filtre par niveau d'études | CT-20 à CT-24, CT-65 |
| Délai de candidature (avant, après, le jour même) | CT-16 à CT-19, CT-37 à CT-39, CT-66 |
| Validation des dates du projet | CT-25 à CT-28, CT-73 |
| Cas limites (vide, null, doublons) | CT-05, CT-06, CT-07, CT-08, CT-14, CT-22, CT-24, CT-40, CT-46, CT-54, CT-56 |
| Authentification (correct / incorrect) | CT-31 à CT-36, CT-47 à CT-49, CT-57 à CT-59 |
| Sécurité par rôle (200 / 401 / 403) | CT-60 à CT-63, CT-70, CT-72 |
| Composition Projet ◆ Tâche | CT-53 |
