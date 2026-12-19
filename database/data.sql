-- =====================================================================
--  Données de démonstration — IDENTIQUES au DataInitializer (profil dev)
--  À exécuter APRÈS schema.sql (MySQL Workbench).
--
--  Comptes de démonstration (mot de passe en clair → hash BCrypt réel stocké) :
--    admin@devtec.com     / Admin@123      ADMIN
--    rh@devtec.com        / Rh@12345       RESPONSABLE_RH
--    rh2@devtec.com       / Rh@12345       RESPONSABLE_RH
--    mentor@devtec.com    / Mentor@123     MENTOR
--    ines.trabelsi@devtec.com / Mentor@123 MENTOR (compte désactivé)
--    stagiaire@devtec.com / Stagiaire@123  STAGIAIRE
--  ⚠ À supprimer / modifier avant une vraie mise en production.
-- =====================================================================
USE gestion_stages;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE convention_stage;
TRUNCATE TABLE compte;
TRUNCATE TABLE stagiaire;
TRUNCATE TABLE candidature_competence;
TRUNCATE TABLE candidature;
TRUNCATE TABLE tache;
TRUNCATE TABLE projet_niveau;
TRUNCATE TABLE projet_competence;
TRUNCATE TABLE projet_stage;
TRUNCATE TABLE competence;
TRUNCATE TABLE niveau_etudes;
TRUNCATE TABLE mentor;
TRUNCATE TABLE agent_rh;
TRUNCATE TABLE administrateur;
TRUNCATE TABLE utilisateur;
SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------- Personnes (1 admin, 2 RH, 3 mentors)
INSERT INTO utilisateur (id, type_utilisateur, nom, prenom, adresse, email, telephone) VALUES
  (1, 'ADMIN',    'Ayari',     'Sami',    'Tunis',  'admin@devtec.com',      '+216 70 000 001'),
  (2, 'AGENT_RH', 'Mejri',     'Hela',    'Sfax',   'rh@devtec.com',         '+216 70 000 002'),
  (3, 'AGENT_RH', 'Kallel',    'Amine',   'Sfax',   'a.kallel@devtec.com',   '+216 70 000 003'),
  (4, 'MENTOR',   'Ben Salah', 'Karim',   'Sfax',   'k.bensalah@devtec.com', '+216 22 100 200'),
  (5, 'MENTOR',   'Trabelsi',  'Ines',    'Ariana', 'i.trabelsi@devtec.com', '+216 22 300 400'),
  (6, 'MENTOR',   'Gharbi',    'Youssef', 'Sousse', 'y.gharbi@devtec.com',   '+216 22 500 600');

INSERT INTO administrateur (id) VALUES (1);
INSERT INTO agent_rh (id) VALUES (2), (3);
INSERT INTO mentor (id, specialite) VALUES
  (4, 'Développement back-end et mobile'),
  (5, 'Data & IA'),
  (6, 'Front-end & UX');

-- ---------------------------------------------------------------- Référentiels
INSERT INTO competence (id, libelle) VALUES
  (1, 'Java'), (2, 'Spring Boot'), (3, 'React'), (4, 'TypeScript'), (5, 'SQL'),
  (6, 'Docker'), (7, 'Python'), (8, 'Machine Learning'), (9, 'UX Design'), (10, 'DevOps'),
  (11, 'Angular'), (12, 'Tests unitaires'), (13, 'Développement mobile'), (14, 'API REST'), (15, 'Oracle');

INSERT INTO niveau_etudes (id, niveau) VALUES (1, 'LICENCE'), (2, 'MASTERE'), (3, 'INGENIEUR');

-- ---------------------------------------------------------------- Projets de stage
INSERT INTO projet_stage (id, titre, description, date_debut, date_fin, objectifs, publie, date_limite, mentor_id) VALUES
  (1, 'Plateforme de gestion RH en microservices',
      'Concevoir des microservices Spring Boot pour la gestion des congés et de la paie.',
      '2027-02-01', '2027-06-30',
      'Concevoir l''architecture microservices\nSécuriser l''API avec JWT\nDéployer avec Docker',
      TRUE, '2027-01-15', 4),
  (2, 'Détection d''anomalies par Machine Learning',
      'Analyser des flux de transactions et détecter les comportements suspects.',
      '2027-02-15', '2027-07-15',
      'Préparer le jeu de données\nEntraîner et comparer des modèles\nExposer le modèle via une API',
      TRUE, '2027-01-31', 5),
  (3, 'Refonte du portail client en React',
      'Moderniser l''interface du portail client avec React et TypeScript.',
      '2026-07-01', '2026-09-30',
      'Audit UX\nDesign system\nMigration progressive des écrans',
      TRUE, '2026-06-15', 6),
  (4, 'Pipeline CI/CD et observabilité',
      'Mettre en place une chaîne d''intégration continue et des tableaux de bord de supervision.',
      '2027-03-01', '2027-06-30',
      'Automatiser les builds\nMettre en place la supervision',
      FALSE, NULL, 4),
  (5, 'Développement d''une application mobile',
      'Créer une application mobile conviviale, sécurisée et multiplateforme (Android/iOS).',
      '2026-06-01', '2026-09-30',
      'Créer une application mobile conviviale\nImplémenter des fonctionnalités clés (connexion sécurisée, notifications en temps réel)\nAssurer la compatibilité multiplateforme (iOS et Android)',
      TRUE, '2026-05-15', 4);

-- Classe d'association CompetenceProjet (poids 1 à 5)
INSERT INTO projet_competence (id, projet_id, competence_id, poids) VALUES
  (1, 1, 1, 5), (2, 1, 2, 5), (3, 1, 6, 3), (4, 1, 5, 2),
  (5, 2, 7, 5), (6, 2, 8, 5), (7, 2, 5, 2),
  (8, 3, 3, 5), (9, 3, 4, 4), (10, 3, 9, 3),
  (11, 4, 10, 5), (12, 4, 6, 4), (13, 4, 12, 2),
  (14, 5, 13, 5), (15, 5, 9, 4), (16, 5, 14, 3);

-- Niveaux d'études souhaités
INSERT INTO projet_niveau (projet_id, niveau_id) VALUES
  (1, 2), (1, 3),
  (2, 2), (2, 3),
  (3, 1), (3, 2),
  (4, 1), (4, 3),
  (5, 1), (5, 3);

-- Tâches (composition)
INSERT INTO tache (id, libelle, terminee, projet_id) VALUES
  (1,  'Étude de l''existant', TRUE, 1),
  (2,  'Modélisation UML', TRUE, 1),
  (3,  'Service d''authentification', FALSE, 1),
  (4,  'Conteneurisation', FALSE, 1),
  (5,  'Collecte des données', TRUE, 2),
  (6,  'Nettoyage', FALSE, 2),
  (7,  'Modélisation', FALSE, 2),
  (8,  'Audit UX', TRUE, 3),
  (9,  'Maquettes', TRUE, 3),
  (10, 'Composants de base', TRUE, 3),
  (11, 'Pages profil', FALSE, 3),
  (12, 'Créer des maquettes', TRUE, 5),
  (13, 'Valider le design avec les parties prenantes', TRUE, 5),
  (14, 'Implémenter les écrans principaux', TRUE, 5),
  (15, 'Ajouter les animations et transitions', TRUE, 5),
  (16, 'Configurer l''API pour les données utilisateur', TRUE, 5),
  (17, 'Mettre en place le système de notifications', FALSE, 5),
  (18, 'Effectuer des tests unitaires', FALSE, 5),
  (19, 'Corriger les bugs identifiés', FALSE, 5),
  (20, 'Déployer l''application sur les stores', FALSE, 5),
  (21, 'Rédiger le guide utilisateur', FALSE, 5);

-- ---------------------------------------------------------------- Candidatures (8, statuts variés)
INSERT INTO candidature (id, nom_candidate, prenom, adresse, email, telephone, date_candidature, statut, cv_nom, projet_id, niveau_etudes_id) VALUES
  (1, 'Haddad',   'Amira',  'La Marsa',  'amira.haddad@mail.com',  '+216 55 000 001', '2026-11-10', 'EN_ATTENTE', 'CV_Haddad.pdf',   1, 2),
  (2, 'Jaziri',   'Mehdi',  'Tunis',     'mehdi.jaziri@mail.com',  '+216 55 000 002', '2026-11-05', 'ACCEPTEE',   'CV_Jaziri.pdf',   1, 3),
  (3, 'Mansour',  'Sarra',  'Sfax',      'sarra.mansour@mail.com', '+216 55 000 003', '2026-11-02', 'REFUSEE',    'CV_Mansour.pdf',  1, 1),
  (4, 'Belhaj',   'Omar',   'Sousse',    'omar.belhaj@mail.com',   '+216 55 000 004', '2026-11-12', 'EN_ATTENTE', 'CV_Belhaj.pdf',   2, 2),
  (5, 'Chaabane', 'Lina',   'Ariana',    'lina.chaabane@mail.com', '+216 55 000 005', '2026-11-14', 'EN_ATTENTE', 'CV_Chaabane.pdf', 2, 3),
  (6, 'Kefi',     'Rami',   'Ben Arous', 'rami.kefi@mail.com',     '+216 55 000 006', '2026-05-20', 'ACCEPTEE',   'CV_Kefi.pdf',     3, 1),
  (7, 'Sassi',    'Nour',   'Monastir',  'nour.sassi@mail.com',    '+216 55 000 007', '2026-05-25', 'REFUSEE',    'CV_Sassi.pdf',    3, 2),
  (8, 'Ben Amor', 'Sirine', '45 Avenue de la liberté, 3021 Sfax', 'stagiaire@devtec.com', '+216 55 000 008', '2026-05-02', 'ACCEPTEE', 'CV_Ben_Amor.pdf', 5, 1);

INSERT INTO candidature_competence (candidature_id, competence_id) VALUES
  (1, 1), (1, 2), (1, 5),
  (2, 1), (2, 2), (2, 6), (2, 5),
  (3, 1),
  (4, 7), (4, 8),
  (5, 7), (5, 5),
  (6, 3), (6, 4), (6, 9),
  (7, 3), (7, 4),
  (8, 13), (8, 9), (8, 14);

-- ---------------------------------------------------------------- Stagiaires (candidats acceptés)
INSERT INTO utilisateur (id, type_utilisateur, nom, prenom, adresse, email, telephone) VALUES
  (7, 'STAGIAIRE', 'Jaziri',   'Mehdi',  'Tunis',     'mehdi.jaziri@mail.com', '+216 55 000 002'),
  (8, 'STAGIAIRE', 'Kefi',     'Rami',   'Ben Arous', 'rami.kefi@mail.com',    '+216 55 000 006'),
  (9, 'STAGIAIRE', 'Ben Amor', 'Sirine', '45 Avenue de la liberté, 3021 Sfax', 'stagiaire@devtec.com', '+216 55 000 008');

INSERT INTO stagiaire (id, niveau_etudes_id, candidature_id) VALUES
  (7, 3, 2),
  (8, 1, 6),
  (9, 1, 8);

-- ---------------------------------------------------------------- Comptes (hashs BCrypt réels, coût 10)
INSERT INTO compte (id, login, mdp, role, actif, utilisateur_id) VALUES
  (1, 'admin@devtec.com',         '$2a$10$uW65Cjd9e7MRAgPUiuALfetGOnC3jodGKK.qAxgsXzhAZbepfAIGm', 'ADMIN',          TRUE,  1),
  (2, 'rh@devtec.com',            '$2a$10$2oPPSJEvkdSoXmaav9Qwn.hRbfVuB6NnFdZHFLTxFRzwLKxwMeoy6', 'RESPONSABLE_RH', TRUE,  2),
  (3, 'rh2@devtec.com',           '$2a$10$2oPPSJEvkdSoXmaav9Qwn.hRbfVuB6NnFdZHFLTxFRzwLKxwMeoy6', 'RESPONSABLE_RH', TRUE,  3),
  (4, 'mentor@devtec.com',        '$2a$10$kPv.RKjOw7xa7ubVqSsyCudoAwocT1JUI.rM2p.AxTrlN081kPjta', 'MENTOR',         TRUE,  4),
  (5, 'ines.trabelsi@devtec.com', '$2a$10$kPv.RKjOw7xa7ubVqSsyCudoAwocT1JUI.rM2p.AxTrlN081kPjta', 'MENTOR',         FALSE, 5),
  (6, 'stagiaire@devtec.com',     '$2a$10$Fw4pJBo4gU/w4XP8S2PEv.Et3yd4QtmdL7PCr2oPZnbl94pk0Z9Ie', 'STAGIAIRE',      TRUE,  9);

-- ---------------------------------------------------------------- Conventions (session juin 2026)
INSERT INTO convention_stage (id, numero, date_creation, candidature_id) VALUES
  (1, '01-6-2026', '2026-05-25', 8),
  (2, '02-6-2026', '2026-06-20', 6);
