-- =====================================================================
--  Gestion des stages — DevTec  (TP Génie Logiciel LFI3 — FSEGS)
--  Schéma relationnel MySQL 8  —  profil Spring "prod"
--
--  Exécution : MySQL Workbench → File → Open SQL Script → schema.sql → ⚡ (Execute)
--              puis data.sql.
--  Le script est rejouable : il supprime puis recrée les tables.
--
--  Correspondance avec le diagramme de classes :
--    Compte, AgentRH, Mentor, Competence, ProjetStage, CompetenceProjet (classe d'association,
--    table projet_competence), Tache (composition → ON DELETE CASCADE), NiveauEtudes,
--    Candidature, ConventionStage, + Utilisateur / Administrateur / Stagiaire (voir Hypothèses).
--  Héritage Utilisateur → sous-types : stratégie JOINED (une table par classe, même id).
-- =====================================================================

CREATE DATABASE IF NOT EXISTS gestion_stages
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gestion_stages;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS convention_stage;
DROP TABLE IF EXISTS compte;
DROP TABLE IF EXISTS stagiaire;
DROP TABLE IF EXISTS candidature_competence;
DROP TABLE IF EXISTS candidature;
DROP TABLE IF EXISTS tache;
DROP TABLE IF EXISTS projet_niveau;
DROP TABLE IF EXISTS projet_competence;
DROP TABLE IF EXISTS projet_stage;
DROP TABLE IF EXISTS competence;
DROP TABLE IF EXISTS niveau_etudes;
DROP TABLE IF EXISTS mentor;
DROP TABLE IF EXISTS agent_rh;
DROP TABLE IF EXISTS administrateur;
DROP TABLE IF EXISTS utilisateur;
SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------------
-- UTILISATEUR : informations personnelles gérées par le RH
-- ---------------------------------------------------------------------
CREATE TABLE utilisateur (
  id               BIGINT       NOT NULL AUTO_INCREMENT,
  type_utilisateur VARCHAR(20)  NOT NULL,
  nom              VARCHAR(80)  NOT NULL,
  prenom           VARCHAR(80)  NOT NULL,
  adresse          VARCHAR(255) NULL,
  email            VARCHAR(120) NOT NULL,
  telephone        VARCHAR(30)  NULL,
  CONSTRAINT pk_utilisateur PRIMARY KEY (id),
  CONSTRAINT ck_utilisateur_type CHECK (type_utilisateur IN ('ADMIN', 'AGENT_RH', 'MENTOR', 'STAGIAIRE')),
  CONSTRAINT ck_utilisateur_email CHECK (email LIKE '%_@_%._%')
) ENGINE = InnoDB;

CREATE INDEX idx_utilisateur_email ON utilisateur (email);

CREATE TABLE administrateur (
  id BIGINT NOT NULL,
  CONSTRAINT pk_administrateur PRIMARY KEY (id),
  CONSTRAINT fk_administrateur_utilisateur FOREIGN KEY (id) REFERENCES utilisateur (id) ON DELETE CASCADE
) ENGINE = InnoDB;

-- AgentRH (diagramme) : membre du service RH
CREATE TABLE agent_rh (
  id BIGINT NOT NULL,
  CONSTRAINT pk_agent_rh PRIMARY KEY (id),
  CONSTRAINT fk_agent_rh_utilisateur FOREIGN KEY (id) REFERENCES utilisateur (id) ON DELETE CASCADE
) ENGINE = InnoDB;

-- Mentor (diagramme) : nom, specialite
CREATE TABLE mentor (
  id         BIGINT       NOT NULL,
  specialite VARCHAR(120) NOT NULL,
  CONSTRAINT pk_mentor PRIMARY KEY (id),
  CONSTRAINT fk_mentor_utilisateur FOREIGN KEY (id) REFERENCES utilisateur (id) ON DELETE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- RÉFÉRENTIELS
-- ---------------------------------------------------------------------
CREATE TABLE niveau_etudes (
  id     BIGINT      NOT NULL AUTO_INCREMENT,
  niveau VARCHAR(20) NOT NULL,
  CONSTRAINT pk_niveau_etudes PRIMARY KEY (id),
  CONSTRAINT uk_niveau_etudes_niveau UNIQUE (niveau),
  CONSTRAINT ck_niveau_etudes_niveau CHECK (niveau IN ('LICENCE', 'MASTERE', 'INGENIEUR'))
) ENGINE = InnoDB;

CREATE TABLE competence (
  id      BIGINT       NOT NULL AUTO_INCREMENT,
  libelle VARCHAR(100) NOT NULL,
  CONSTRAINT pk_competence PRIMARY KEY (id),
  CONSTRAINT uk_competence_libelle UNIQUE (libelle)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- PROJET DE STAGE  (Mentor 1 ── 0..* ProjetStage)
-- La durée est un attribut DÉRIVÉ (calculée à partir des dates) : pas de colonne.
-- ---------------------------------------------------------------------
CREATE TABLE projet_stage (
  id          BIGINT        NOT NULL AUTO_INCREMENT,
  titre       VARCHAR(200)  NOT NULL,
  description VARCHAR(1000) NULL,
  date_debut  DATE          NOT NULL,
  date_fin    DATE          NOT NULL,
  objectifs   VARCHAR(2000) NULL,       -- un objectif par ligne
  publie      BOOLEAN       NOT NULL DEFAULT FALSE,
  date_limite DATE          NULL,       -- date limite de réception des candidatures
  mentor_id   BIGINT        NULL,       -- NULL seulement tant que le projet est en brouillon
  CONSTRAINT pk_projet_stage PRIMARY KEY (id),
  CONSTRAINT fk_projet_mentor FOREIGN KEY (mentor_id) REFERENCES mentor (id) ON DELETE RESTRICT,
  CONSTRAINT ck_projet_dates CHECK (date_fin > date_debut)
  -- Règle « un projet publié a une date limite et un mentor » : vérifiée par ProjetService
  -- (MySQL interdit un CHECK sur une colonne utilisée par une clé étrangère).
) ENGINE = InnoDB;

-- Classe d'association CompetenceProjet (attribut poids)
CREATE TABLE projet_competence (
  id            BIGINT NOT NULL AUTO_INCREMENT,
  projet_id     BIGINT NOT NULL,
  competence_id BIGINT NOT NULL,
  poids         INT    NOT NULL,
  CONSTRAINT pk_projet_competence PRIMARY KEY (id),
  CONSTRAINT uk_projet_competence UNIQUE (projet_id, competence_id),
  CONSTRAINT fk_pc_projet FOREIGN KEY (projet_id) REFERENCES projet_stage (id) ON DELETE CASCADE,
  CONSTRAINT fk_pc_competence FOREIGN KEY (competence_id) REFERENCES competence (id) ON DELETE RESTRICT,
  CONSTRAINT ck_pc_poids CHECK (poids BETWEEN 1 AND 5)
) ENGINE = InnoDB;

-- ProjetStage 0..* ── 1..* NiveauEtudes
CREATE TABLE projet_niveau (
  projet_id BIGINT NOT NULL,
  niveau_id BIGINT NOT NULL,
  CONSTRAINT pk_projet_niveau PRIMARY KEY (projet_id, niveau_id),
  CONSTRAINT fk_pn_projet FOREIGN KEY (projet_id) REFERENCES projet_stage (id) ON DELETE CASCADE,
  CONSTRAINT fk_pn_niveau FOREIGN KEY (niveau_id) REFERENCES niveau_etudes (id) ON DELETE RESTRICT
) ENGINE = InnoDB;

-- Tâche : COMPOSITION avec ProjetStage → supprimée avec son projet
CREATE TABLE tache (
  id        BIGINT       NOT NULL AUTO_INCREMENT,
  libelle   VARCHAR(255) NOT NULL,
  terminee  BOOLEAN      NOT NULL DEFAULT FALSE,
  projet_id BIGINT       NOT NULL,
  CONSTRAINT pk_tache PRIMARY KEY (id),
  CONSTRAINT fk_tache_projet FOREIGN KEY (projet_id) REFERENCES projet_stage (id) ON DELETE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- CANDIDATURE  (/score est DÉRIVÉ : calculé par l'application, pas de colonne)
-- ---------------------------------------------------------------------
CREATE TABLE candidature (
  id               BIGINT       NOT NULL AUTO_INCREMENT,
  nom_candidate    VARCHAR(80)  NOT NULL,
  prenom           VARCHAR(80)  NOT NULL,
  adresse          VARCHAR(255) NULL,
  email            VARCHAR(120) NOT NULL,
  telephone        VARCHAR(30)  NULL,
  date_candidature DATE         NOT NULL,
  statut           VARCHAR(20)  NOT NULL DEFAULT 'EN_ATTENTE',
  cv_nom           VARCHAR(255) NULL,
  projet_id        BIGINT       NOT NULL,
  niveau_etudes_id BIGINT       NOT NULL,
  CONSTRAINT pk_candidature PRIMARY KEY (id),
  CONSTRAINT uk_candidature_email_projet UNIQUE (email, projet_id),   -- pas de doublon
  CONSTRAINT fk_candidature_projet FOREIGN KEY (projet_id) REFERENCES projet_stage (id) ON DELETE RESTRICT,
  CONSTRAINT fk_candidature_niveau FOREIGN KEY (niveau_etudes_id) REFERENCES niveau_etudes (id) ON DELETE RESTRICT,
  CONSTRAINT ck_candidature_statut CHECK (statut IN ('EN_ATTENTE', 'ACCEPTEE', 'REFUSEE')),
  CONSTRAINT ck_candidature_email CHECK (email LIKE '%_@_%._%')
) ENGINE = InnoDB;

CREATE INDEX idx_candidature_statut ON candidature (statut);

-- Candidature 0..* ── 1..* Competence
CREATE TABLE candidature_competence (
  candidature_id BIGINT NOT NULL,
  competence_id  BIGINT NOT NULL,
  CONSTRAINT pk_candidature_competence PRIMARY KEY (candidature_id, competence_id),
  CONSTRAINT fk_cc_candidature FOREIGN KEY (candidature_id) REFERENCES candidature (id) ON DELETE CASCADE,
  CONSTRAINT fk_cc_competence FOREIGN KEY (competence_id) REFERENCES competence (id) ON DELETE RESTRICT
) ENGINE = InnoDB;

-- Stagiaire : candidat accepté (créé lors de l'acceptation de la candidature)
CREATE TABLE stagiaire (
  id               BIGINT NOT NULL,
  niveau_etudes_id BIGINT NULL,
  candidature_id   BIGINT NULL,
  CONSTRAINT pk_stagiaire PRIMARY KEY (id),
  CONSTRAINT uk_stagiaire_candidature UNIQUE (candidature_id),
  CONSTRAINT fk_stagiaire_utilisateur FOREIGN KEY (id) REFERENCES utilisateur (id) ON DELETE CASCADE,
  CONSTRAINT fk_stagiaire_niveau FOREIGN KEY (niveau_etudes_id) REFERENCES niveau_etudes (id) ON DELETE SET NULL,
  CONSTRAINT fk_stagiaire_candidature FOREIGN KEY (candidature_id) REFERENCES candidature (id) ON DELETE SET NULL
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- COMPTE  (AgentRH/Mentor/… 1 ── 0..1 Compte ; contrainte {XOR} : un seul propriétaire)
-- ---------------------------------------------------------------------
CREATE TABLE compte (
  id             BIGINT       NOT NULL AUTO_INCREMENT,
  login          VARCHAR(120) NOT NULL,
  mdp            VARCHAR(100) NOT NULL,      -- hash BCrypt, jamais le mot de passe en clair
  role           VARCHAR(20)  NOT NULL,
  actif          BOOLEAN      NOT NULL DEFAULT TRUE,
  utilisateur_id BIGINT       NOT NULL,
  CONSTRAINT pk_compte PRIMARY KEY (id),
  CONSTRAINT uk_compte_login UNIQUE (login),
  CONSTRAINT uk_compte_utilisateur UNIQUE (utilisateur_id),   -- 0..1 compte par utilisateur
  CONSTRAINT fk_compte_utilisateur FOREIGN KEY (utilisateur_id) REFERENCES utilisateur (id) ON DELETE CASCADE,
  CONSTRAINT ck_compte_role CHECK (role IN ('ADMIN', 'RESPONSABLE_RH', 'MENTOR', 'STAGIAIRE')),
  CONSTRAINT ck_compte_mdp CHECK (CHAR_LENGTH(mdp) >= 60)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- CONVENTION DE STAGE  (Candidature 1 ── 0..1 ConventionStage)
-- numero = "NN-M-AAAA" : rang dans la session, mois de recrutement (1 ou 6), année
-- ---------------------------------------------------------------------
CREATE TABLE convention_stage (
  id             BIGINT      NOT NULL AUTO_INCREMENT,
  numero         VARCHAR(20) NOT NULL,
  date_creation  DATE        NOT NULL,
  candidature_id BIGINT      NOT NULL,
  CONSTRAINT pk_convention_stage PRIMARY KEY (id),
  CONSTRAINT uk_convention_numero UNIQUE (numero),
  CONSTRAINT uk_convention_candidature UNIQUE (candidature_id),
  CONSTRAINT fk_convention_candidature FOREIGN KEY (candidature_id) REFERENCES candidature (id) ON DELETE RESTRICT,
  CONSTRAINT ck_convention_numero CHECK (REGEXP_LIKE(numero, '^[0-9]{2,}-(1|6)-[0-9]{4}$'))
) ENGINE = InnoDB;
