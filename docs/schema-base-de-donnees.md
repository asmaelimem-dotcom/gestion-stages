# Modèle relationnel — module « gérer stages » (question 4 du TP)

Script complet : [`database/schema.sql`](../database/schema.sql) (MySQL 8) · données : [`database/data.sql`](../database/data.sql).

## 1. Passage du diagramme de classes aux tables

| Élément UML | Règle de passage appliquée | Table(s) |
|---|---|---|
| Classe `Compte` (login, mdp) + rôle | une classe → une table ; `login` UNIQUE ; `mdp` = hash BCrypt | `compte` |
| `AgentRH 0..1 ── Compte`, `Mentor 0..1 ── Compte`, contrainte **{XOR, totalité}** | super-classe `Utilisateur` (héritage **JOINED**) ; `compte.utilisateur_id` NOT NULL **UNIQUE** → un compte appartient à un seul utilisateur, d'un seul sous-type | `utilisateur`, `agent_rh`, `mentor`, (+ `administrateur`, `stagiaire`) |
| Classe `Competence` | une table, `libelle` UNIQUE | `competence` |
| Classe `ProjetStage` (titre, dateDebut, dateFin, objectifs) | une table ; durée **dérivée** → pas de colonne ; CHECK `date_fin > date_debut` | `projet_stage` |
| `Mentor 1 ── 0..* ProjetStage` | clé étrangère côté « plusieurs » : `projet_stage.mentor_id` | `projet_stage` |
| Classe d'association `CompetenceProjet` (poids) | table de jointure portant l'attribut ; UNIQUE (projet, compétence) ; CHECK poids 1..5 | `projet_competence` |
| `ProjetStage 0..* ── 1..* NiveauEtudes` | plusieurs-à-plusieurs → table de jointure, PK composée | `projet_niveau` |
| `Tache` **composition** avec `ProjetStage` | FK `tache.projet_id` NOT NULL **ON DELETE CASCADE** | `tache` |
| Classe `NiveauEtudes` | une table ; CHECK niveau ∈ {LICENCE, MASTERE, INGENIEUR} | `niveau_etudes` |
| Classe `Candidature` (+ `/score` **dérivé**) | une table ; pas de colonne score ; CHECK statut | `candidature` |
| `Candidature 0..* ── 1 ProjetStage` et `── 1 NiveauEtudes` | FK NOT NULL côté candidature | `candidature` |
| `Candidature 0..* ── 1..* Competence` | table de jointure | `candidature_competence` |
| `«enumeration» StatutCandidature` | colonne VARCHAR + CHECK (EN_ATTENTE, ACCEPTEE, REFUSEE) | `candidature.statut` |
| `Candidature 1 ── 0..1 ConventionStage` | FK `convention_stage.candidature_id` **UNIQUE** | `convention_stage` |
| `ConventionStage.numero` « NN-M-AAAA » | UNIQUE + CHECK par expression régulière | `convention_stage` |

## 2. Schéma (diagramme entité-association)

```mermaid
erDiagram
    UTILISATEUR ||--o| COMPTE : "possède (0..1)"
    UTILISATEUR ||--o| AGENT_RH : "est un"
    UTILISATEUR ||--o| MENTOR : "est un"
    UTILISATEUR ||--o| STAGIAIRE : "est un"
    UTILISATEUR ||--o| ADMINISTRATEUR : "est un"
    MENTOR ||--o{ PROJET_STAGE : "encadre"
    PROJET_STAGE ||--o{ TACHE : "se compose de"
    PROJET_STAGE ||--o{ PROJET_COMPETENCE : "requiert"
    COMPETENCE ||--o{ PROJET_COMPETENCE : "pondérée (poids)"
    PROJET_STAGE ||--o{ PROJET_NIVEAU : "souhaite"
    NIVEAU_ETUDES ||--o{ PROJET_NIVEAU : "lie"
    PROJET_STAGE ||--o{ CANDIDATURE : "reçoit"
    NIVEAU_ETUDES ||--o{ CANDIDATURE : "niveau du candidat"
    CANDIDATURE ||--o{ CANDIDATURE_COMPETENCE : "déclare"
    COMPETENCE ||--o{ CANDIDATURE_COMPETENCE : "lie"
    CANDIDATURE ||--o| CONVENTION_STAGE : "donne lieu à (0..1)"
    CANDIDATURE ||--o| STAGIAIRE : "devient"

    UTILISATEUR {
        bigint id PK
        varchar type_utilisateur
        varchar nom
        varchar prenom
        varchar adresse
        varchar email
        varchar telephone
    }
    COMPTE {
        bigint id PK
        varchar login UK
        varchar mdp "hash BCrypt"
        varchar role
        boolean actif
        bigint utilisateur_id FK, UK
    }
    MENTOR {
        bigint id PK, FK
        varchar specialite
    }
    STAGIAIRE {
        bigint id PK, FK
        bigint niveau_etudes_id FK
        bigint candidature_id FK, UK
    }
    PROJET_STAGE {
        bigint id PK
        varchar titre
        date date_debut
        date date_fin
        varchar objectifs
        boolean publie
        date date_limite
        bigint mentor_id FK
    }
    PROJET_COMPETENCE {
        bigint id PK
        bigint projet_id FK
        bigint competence_id FK
        int poids
    }
    TACHE {
        bigint id PK
        varchar libelle
        boolean terminee
        bigint projet_id FK
    }
    CANDIDATURE {
        bigint id PK
        varchar nom_candidate
        varchar prenom
        varchar email
        date date_candidature
        varchar statut
        varchar cv_nom
        bigint projet_id FK
        bigint niveau_etudes_id FK
    }
    CONVENTION_STAGE {
        bigint id PK
        varchar numero UK
        date date_creation
        bigint candidature_id FK, UK
    }
```

## 3. Actions référentielles (ON DELETE)

| Clé étrangère | Action | Justification |
|---|---|---|
| `tache.projet_id` | CASCADE | composition : la tâche n'existe pas sans son projet |
| `projet_competence.projet_id`, `projet_niveau.projet_id` | CASCADE | lignes de jointure du projet |
| `projet_stage.mentor_id` | RESTRICT | multiplicité « 1 » côté mentor : on ne supprime pas un mentor qui encadre |
| `candidature.projet_id` | RESTRICT | on ne perd pas l'historique des candidatures |
| `convention_stage.candidature_id` | RESTRICT | une convention signée doit rester rattachée |
| `compte.utilisateur_id` | CASCADE | un compte n'a pas de sens sans son propriétaire |
| `agent_rh.id`, `mentor.id`, `stagiaire.id`, `administrateur.id` | CASCADE | héritage : la ligne fille suit la ligne mère |
| `stagiaire.candidature_id`, `stagiaire.niveau_etudes_id` | SET NULL | le dossier du stagiaire reste consultable |

## 4. Attributs dérivés (non stockés)

- `ProjetStage.duree` = nombre de mois entre `date_debut` et `date_fin` (arrondi au mois le plus proche).
- `Candidature./score` = `arrondi(Σ poids des compétences possédées / Σ poids requis × 100 × coefNiveau)`,
  avec `coefNiveau = 1` si le niveau du candidat est souhaité par le projet, `0,8` sinon.
