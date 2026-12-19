# Gestion des stages — DevTec

TP de Génie Logiciel — LFI 3, FSEGS Sfax (AU 2026/2027)
Application web complète : **front React** (TanStack Start + Vite) · **API REST Spring Boot 3** (Java 17) · **H2 / MySQL 8** · **tests JUnit 5**.

```
gestion-stages/
├── frontend/   Front React (design d'origine conservé), branché sur l'API
├── backend/    Projet Maven Spring Boot (profils dev = H2, prod = MySQL) + tests JUnit
├── database/   schema.sql et data.sql pour MySQL Workbench
├── docs/       API.md · plan-de-tests.md · schema-base-de-donnees.md
└── README.md
```

---

## 1. Prérequis

| Outil | Version | Utilisé pour |
|---|---|---|
| JDK | **17** (ou plus récent) | backend |
| Maven | 3.8+ | backend (`mvn`) |
| Node.js | **18+** (testé avec Node 22) | frontend |
| MySQL Server + MySQL Workbench | 8.x | **uniquement** pour le lancement B (profil prod) |

---

## 2. Lancement A — rapide, sans MySQL (recommandé pour la démo)

Le backend démarre en profil **dev** : base **H2 en mémoire**, tables créées par JPA et données de démonstration
chargées automatiquement au démarrage (`DataInitializer`). Rien à installer à part le JDK, Maven et Node.

**Terminal 1 — backend**
```bash
cd backend
mvn spring-boot:run
```
→ API sur http://localhost:8080/api · Swagger : **http://localhost:8080/swagger-ui.html**

**Terminal 2 — frontend**
```bash
cd frontend
npm install
npm run dev
```
→ Application sur **http://localhost:5173**

`npm run dev` lit automatiquement `frontend/.env.development`, qui contient `VITE_API_URL=http://localhost:8080/api`
et `VITE_DEMO_MODE=true`.

### Comptes de démonstration

Sur l'écran de connexion, sous « *Votre accès à la plateforme dépend du rôle qui vous a été attribué* », cliquez sur
un rôle : le formulaire est **prérempli**. Cliquez ensuite sur **Se connecter**, ce qui appelle `POST /api/auth/login`.

| Rôle | Identifiant | Mot de passe | Ce que l'on voit |
|---|---|---|---|
| Administrateur | `admin@devtec.com` | `Admin@123` | 6 comptes (dont un désactivé), création / rôles / activation / réinitialisation |
| Responsable RH | `rh@devtec.com` | `Rh@12345` | tableau de bord, 5 projets, 8 candidatures (3 à trier), 2 conventions, 1 convention à générer |
| Mentor | `mentor@devtec.com` | `Mentor@123` | 3 projets (dont l'application mobile), 2 stagiaires, tâches |
| Stagiaire | `stagiaire@devtec.com` | `Stagiaire@123` | son stage « Développement d'une application mobile », 10 tâches (50 %), convention **01-6-2026** |

Autres comptes : `rh2@devtec.com` / `Rh@12345` (2ᵉ RH) et `ines.trabelsi@devtec.com` / `Mentor@123` (compte **désactivé** :
la connexion est refusée).

Le **catalogue public** (candidat sans compte) est accessible par le lien « Catalogue des stages » de l'écran de
connexion, ou directement sur http://localhost:5173/candidat.

**Console H2** (profil dev uniquement) : http://localhost:8080/h2-console
JDBC URL `jdbc:h2:mem:gestion_stages`, utilisateur `sa`, mot de passe vide.

> **Backend arrêté ?** Le front affiche « *Serveur indisponible, lancez le backend…* ». Aucune connexion n'est simulée.

---

## 3. Lancement B — complet, avec MySQL 8 (profil prod)

1. Ouvrez **MySQL Workbench** et connectez-vous à votre serveur local.
2. *File → Open SQL Script…* → `database/schema.sql` → bouton ⚡ **Execute** (crée la base `gestion_stages` et les 15 tables).
3. Même opération avec `database/data.sql` (mêmes données de démonstration que le profil dev).
4. Lancez le backend en profil **prod**, avec vos identifiants MySQL passés en variables d'environnement :

**Windows (PowerShell)**
```powershell
cd backend
$env:SPRING_PROFILES_ACTIVE="prod"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="votre_mot_de_passe"
$env:JWT_SECRET="une-cle-secrete-longue-d-au-moins-32-caracteres"
mvn spring-boot:run
```
**Linux / macOS**
```bash
cd backend
SPRING_PROFILES_ACTIVE=prod DB_USERNAME=root DB_PASSWORD=votre_mot_de_passe \
JWT_SECRET=une-cle-secrete-longue-d-au-moins-32-caracteres mvn spring-boot:run
```
Variables facultatives : `DB_URL` (par défaut `jdbc:mysql://localhost:3306/gestion_stages?...`), `CORS_ORIGINS`, `PORT`.
En profil prod, `ddl-auto=none` : le schéma vient uniquement de `schema.sql`, et la console H2 est désactivée.

5. Lancez le front comme en A (`npm run dev`).

---

## 4. Tests

```bash
cd backend && mvn test        # JUnit 5 + Mockito + @DataJpaTest + MockMvc (rapports : target/surefire-reports)
cd frontend && npm test       # Vitest (14 tests)
```
Le plan de tests (cas, données, oracle, résultat, verdict), prêt pour le rapport : **[docs/plan-de-tests.md](docs/plan-de-tests.md)**.

| Classe de test | Type | Ce qui est testé |
|---|---|---|
| `GestionStagesServiceTest` | unitaire (Mockito) | score, n° de convention (03-6-2026), tri/filtre par niveau, délai (avant / après / le jour même), dates du projet, cas limites (vide, null, doublons), `@BeforeAll/@AfterAll/@BeforeEach/@AfterEach/@Disabled` |
| `AuthServiceTest` | unitaire | login correct / incorrect / compte désactivé, hachage BCrypt |
| `CandidatureServiceTest`, `ConventionServiceTest` | unitaire | dépôt, doublon, acceptation + e-mail, génération de convention |
| `JwtServiceTest`, `EntityMapperTest` | unitaire | jeton JWT, score dérivé dans le JSON |
| `RepositoryJpaTest` | intégration `@DataJpaTest` | composition Projet ◆ Tâche, contraintes UNIQUE |
| `SecuriteEtApiIntegrationTest` | intégration `@SpringBootTest` + MockMvc | **200 / 401 / 403** par rôle, scénarios métier de bout en bout |

---

## 5. Architecture du backend

```
com.devtec.stages
├── config       SecurityConfig (JWT, CORS, rôles), AppConfig (Clock, Swagger), DataInitializer (données dev)
├── security     JwtService, JwtAuthenticationFilter, UtilisateurConnecte, RestSecurityHandlers (401/403 JSON)
├── entity       Utilisateur ← AgentRH, Mentor, Stagiaire, Administrateur ; Compte ; Competence ; NiveauEtudes ;
│                ProjetStage ; CompetenceProjet ; Tache ; Candidature ; ConventionStage ; enums
├── repository   interfaces Spring Data JPA
├── dto          records Java (mêmes noms de champs que les types TypeScript du front)
├── mapper       EntityMapper (entité → DTO, calcul de /score)
├── service      GestionStagesService (méthodes métier du module « gérer stages »), AuthService, CompteService,
│                PersonneService, ReferentielService, ProjetService, CandidatureService, ConventionService,
│                EspaceStagiaireService, DashboardService, MailService (e-mails simulés dans les logs)
├── controller   AuthController, CompteController, PersonneController, ReferentielController, ProjetController,
│                CandidatureController, ConventionController
└── exception    GlobalExceptionHandler (@RestControllerAdvice, messages en français) + exceptions métier
```

### Méthodes métier (classe `GestionStagesService`)

| Méthode | Règle |
|---|---|
| `calculerScore(candidature)` | `score = arrondi( Σ poids des compétences requises possédées / Σ poids requis × 100 × coefNiveau )`, avec `coefNiveau = 1` si le niveau du candidat est souhaité par le projet, `0,8` sinon. Les compétences en double sont comptées une fois ; un projet sans compétence donne 0. |
| `trierCandidatures(projet)` | 1) niveau d'études souhaité d'abord, 2) score décroissant, 3) diplôme le plus élevé, 4) premier arrivé |
| `filtrerParNiveau(liste, niveau)` | filtre par niveau d'études (null = pas de filtre) |
| `accepterCandidature` / `refuserCandidature` (`CandidatureService`) | uniquement si la candidature est EN_ATTENTE ; e-mail simulé ; l'acceptation crée le Stagiaire |
| `genererNumeroConvention(mois, annee)` | `NN-M-AAAA`, mois ∈ {1, 6}, rang = plus grand rang de la session + 1 (ex. 3ᵉ de juin 2026 → `03-6-2026`) |
| `verifierDelaiCandidature(dateLimite)` | autorisé jusqu'au jour de la date limite **inclus** |
| `validerDatesProjet(debut, fin)` | `dateFin` strictement après `dateDebut` |
| `calculerProgression(taches)` | % de tâches terminées (suivi d'avancement par le mentor) |

Contrat d'API complet, endpoint par endpoint et avec l'écran du front qui l'utilise : **[docs/API.md](docs/API.md)**.
Modèle relationnel et passage UML → tables : **[docs/schema-base-de-donnees.md](docs/schema-base-de-donnees.md)**.

---

## 6. Correspondance écran → endpoint → statut

| Écran (route du front) | Endpoint(s) | Statut |
|---|---|---|
| `/` et `/login` — Connexion | `POST /auth/login`, `POST /auth/forgot-password` | Branché (+ rôles cliquables, mot de passe oublié) |
| `/candidat` — Catalogue (public) | `GET /projets/catalogue`, `GET /competences` | Branché, rendu **public** |
| `/candidat/projets/$id` — Détail + candidature | `GET /projets/{id}`, `GET /competences`, `POST /candidatures` | Branché |
| `/stagiaire` — Mon stage | `GET /stagiaire/mon-stage` | **Nouvel écran** |
| `/stagiaire/convention` — Ma convention | `GET /stagiaire/mon-stage` | **Nouvel écran** |
| `/stagiaire/candidatures` — Mes candidatures | `GET /candidatures/moi` | Déplacé (ancien `/candidat/candidatures`) |
| `/rh` — Tableau de bord | `GET /dashboard` | Branché |
| `/rh/projets` — Projets | `GET /projets`, `GET /mentors`, `PATCH /projets/{id}/publication`, `PATCH /projets/{id}/mentor`, `DELETE /projets/{id}` | Branché (+ suppression) |
| `/rh/candidatures` — Tri et décision | `GET /candidatures`, `GET /projets`, `PATCH /candidatures/{id}/statut` | Branché |
| `/rh/conventions` — Conventions | `GET /conventions`, `GET /candidatures`, `POST /conventions` | Branché |
| `/rh/conventions/$numero` — Aperçu imprimable | `GET /conventions/{numero}` | Branché |
| `/rh/personnes` — Stagiaires, mentors, agents RH | `GET/POST/PUT/DELETE /stagiaires`, `/mentors`, `/agents-rh` | Branché (+ onglet Agents RH) |
| `/rh/competences` — Compétences | `GET/POST/PUT/DELETE /competences`, `GET /niveaux` | **Nouvel écran** |
| `/mentor` — Mes projets | `GET /mentors/{id}/projets`, `GET /competences`, `POST/PUT/DELETE /projets` | Branché |
| `/mentor/projets/$id` — Tâches | `GET /projets/{id}`, `POST/PATCH/DELETE /projets/{id}/taches/...` | Branché |
| `/mentor/stagiaires` — Suivi | `GET /mentors/{id}/projets`, `GET /candidatures?projets=` | Branché |
| `/admin` — Comptes | `GET/POST/PUT/DELETE /comptes`, `PATCH /comptes/{id}/actif`, `POST /comptes/{id}/reset-mdp` | Branché |
| `/403` | — | Inchangé |

Tous les écrans affichent désormais les états **chargement / vide / erreur** (avec « Réessayer ») et des messages de
succès ou d'erreur venant de l'API.

### Ce qui a été modifié dans le front

- `src/services/api.ts` : client axios centralisé (`VITE_API_URL`, intercepteur JWT, messages d'erreur en français,
  401 → déconnexion, backend injoignable → « Serveur indisponible »). `mockDb.ts` et le mode `VITE_USE_MOCK` sont supprimés.
- `src/services/*Service.ts` : appels API réels (signatures conservées) ; ajout de `stagiaireService.ts`.
- `src/config/demoAccounts.js` (+ `.d.ts`) : le **seul** fichier contenant des identifiants, actif seulement si `VITE_DEMO_MODE=true`.
- `src/context/AuthContext.tsx` : jeton en `sessionStorage`, expiration du jeton, redirection selon le rôle renvoyé par l'API.
- `LoginPage.tsx` : bloc « Votre accès à la plateforme dépend du rôle… », mot de passe oublié, lien vers le catalogue.
- `RoleLayout.tsx` : prise en charge d'un espace public. `ConventionDocument.tsx` est extrait de l'aperçu RH.
- Nouvelles routes : `stagiaire*.tsx`, `rh.competences.tsx`. Les autres routes sont inchangées, à part les états et les rôles.
- `vite.config.ts` (port 5173), `.env.example`, `.env.development`, `.npmrc` (`legacy-peer-deps`, nécessaire pour `npm install`).

---

## 7. Hypothèses et choix de conception

1. **Rôles** : le front d'origine utilisait `RH` et `CANDIDAT`. Ils sont alignés sur `ADMIN`, `RESPONSABLE_RH`, `MENTOR`,
   `STAGIAIRE` (libellés : Administrateur, Responsable RH, Mentor, Stagiaire).
2. **Informations personnelles** : super-classe abstraite `Utilisateur` (nom, prénom, adresse, e-mail, téléphone),
   avec un héritage JOINED vers `AgentRH`, `Mentor`, `Stagiaire` et `Administrateur` (ces deux dernières classes sont
   ajoutées au diagramme). Le compte référence un seul utilisateur (`utilisateur_id` UNIQUE), ce qui garantit la
   contrainte **{XOR, totalité}** : un compte appartient à un seul type de personne.
3. **Champs ajoutés au diagramme** parce que le front les utilise : `Candidature.prenom/adresse/telephone/cvNom`,
   `ProjetStage.description/publie/dateLimite`, `Tache.terminee`, `Compte.role/actif`.
4. **Attributs dérivés non stockés** : `ProjetStage.duree` (mois entre les deux dates, arrondi au mois le plus proche ;
   la valeur `duree` envoyée par le front est ignorée) et `Candidature./score` (calculé par le service).
5. **Objectifs** d'un projet : un seul attribut texte, un objectif par ligne (exposé en tableau par l'API).
6. **Session de la convention** : mois de **début du stage** (janvier–mai → 1, juin–décembre → 6) et année de début.
   Numérotation séquentielle par session (plus grand rang + 1).
7. **Date limite** : incluse (on peut postuler le jour même). Seuls les projets **publiés** acceptent des candidatures.
   Une seconde candidature avec le même e-mail au même projet est refusée (409).
8. **Décision du RH** : l'énoncé prévoit le tri après la date limite, mais l'application n'empêche pas d'accepter ou de
   refuser avant, pour pouvoir faire la démonstration à tout moment. Le tri est automatique (backend).
9. **Stagiaire** : l'acceptation d'une candidature crée automatiquement le Stagiaire (dossier personnel). L'administrateur
   crée ensuite son compte STAGIAIRE ; un compte créé avec le même e-mail est rattaché automatiquement au dossier.
10. **Candidat sans compte** : il consulte le catalogue et postule (espace public `/candidat`). Le RH lui répond par
    e-mail, comme le prévoit l'énoncé. « Mes candidatures » demande un compte et passe dans l'espace stagiaire.
11. **CV** : seul le nom du fichier est enregistré (pas de stockage de fichiers dans ce TP).
12. **E-mails** (acceptation, refus, mot de passe oublié) : simulés par `MailService`, visibles dans la console du backend.
13. **Mot de passe oublié** : réponse générique (on ne révèle pas si le compte existe). L'administrateur génère un mot de
    passe temporaire.
14. **Niveaux d'études** : les trois valeurs de l'énoncé, fixes. Le RH peut les consulter ; l'API permet de recréer ou
    supprimer un niveau inutilisé.
15. **Mentor d'un projet** : obligatoire pour **publier** un projet. Un brouillon peut ne pas en avoir encore. Un mentor qui
    encadre encore un projet ne peut pas être supprimé.
16. Un projet qui a déjà reçu des candidatures ne peut pas être supprimé (historique conservé) : il suffit de le retirer
    du catalogue.
17. **Jeton JWT** : stocké en `sessionStorage`, effacé à la fermeture de l'onglet. Un cookie `HttpOnly` serait plus sûr
    en production. La garde des routes côté client sert seulement à l'affichage : le backend contrôle chaque accès.
18. **Données de démo** : les noms et libellés reprennent ceux du front d'origine et des annexes de l'énoncé (projet
    « Développement d'une application mobile », stagiaire Sirine, convention 01-6-2026). Le mentor « Ahmed » de l'annexe
    est remplacé par Karim Ben Salah, mentor du front d'origine.
19. La page de connexion du zip reçu ne contenait pas encore la phrase « Votre accès à la plateforme dépend du rôle… ».
    Elle a été ajoutée dans le même style que l'encadré de démonstration existant.

---

## 8. Sécurité — à faire avant une mise en production

- **Désactivez le mode démo** : `VITE_DEMO_MODE=false` (valeur de `.env.example`) et ne déployez pas `.env.development`.
- **Supprimez ou modifiez les comptes de démonstration** (`data.sql`, `DataInitializer`), dont les mots de passe sont publics.
- Définissez un `JWT_SECRET` long et secret, des identifiants MySQL dédiés (pas `root`) et `CORS_ORIGINS` sur l'URL réelle du front.
- Servez l'application en HTTPS.

---

## 9. Vérifications effectuées avant livraison

| Vérification | Résultat |
|---|---|
| Front : `npx tsc --noEmit` (TypeScript strict) | ✅ aucune erreur |
| Front : `npm run build` | ✅ réussi |
| Front : `npm test` (Vitest) | ✅ 14 / 14 |
| Front branché, testé dans Chrome contre un serveur respectant le contrat JSON de `docs/API.md` : préremplissage par rôle sans connexion automatique, redirection par rôle, 403, Mon stage, Ma convention, catalogue public, mauvais mot de passe, backend arrêté | ✅ 11 / 11 |
| Backend : syntaxe Java des 76 fichiers (analyseur du JDK) | ✅ 0 erreur |
| Backend : entités + `GestionStagesService` **compilés avec javac** et oracles CT-01 à CT-29 rejoués | ✅ 36 / 36 |
| `schema.sql` + `data.sql` rejoués dans un moteur SQL : clés étrangères, UNIQUE, CHECK, CASCADE/RESTRICT | ✅ 0 violation ; les données invalides sont bien rejetées |
| Hashs BCrypt des comptes de démo | ✅ vérifiés |
| **`mvn spring-boot:run` et `mvn test`** | ⚠️ **non exécutés** : l'environnement de génération n'avait pas accès au dépôt Maven Central (téléchargement de Spring Boot impossible) |

➡️ À votre premier lancement, exécutez `cd backend && mvn test`. Si un test échoue, le rapport
`target/surefire-reports` indique le cas CT-xx concerné. Le tableau de `docs/plan-de-tests.md` comporte une colonne
« Résultat obtenu » à compléter pour les cas CT-31 à CT-73.

## 10. Dépannage

| Problème | Solution |
|---|---|
| `npm install` échoue (conflit de dépendances) | le fichier `frontend/.npmrc` active `legacy-peer-deps` ; vérifiez qu'il est bien présent |
| « Serveur indisponible » dans le front | lancez le backend ; vérifiez `VITE_API_URL` et que le port 8080 est libre |
| Erreur CORS dans la console du navigateur | le front doit tourner sur http://localhost:5173 (sinon, ajoutez son URL à `CORS_ORIGINS`) |
| `Port 8080 already in use` | `PORT=8081 mvn spring-boot:run` et `VITE_API_URL=http://localhost:8081/api` |
| Profil prod : `Access denied for user` | vérifiez `DB_USERNAME` / `DB_PASSWORD` ; exécutez d'abord `schema.sql` puis `data.sql` |
