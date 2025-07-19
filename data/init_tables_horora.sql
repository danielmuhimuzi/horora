
-- Initialisation de INFORMATIONS_GENERALES avec des valeurs NULL
INSERT INTO INFORMATIONS_GENERALES (ATTRIBUT, VALEUR) VALUES 
('NOM', NULL),
('ANNEE SCOLAIRE', NULL),
('AGREEMENT', NULL),
('PROVINCE', NULL),
('VILLE', NULL),
('ADRESSE PHYSIQUE', NULL),
('E_MAIL', NULL),
('SITE WEB', NULL),
('TELE', NULL),
('activationKey', '5FC1-2L9A-KL03-X2G7');

-- Initialisation de ETAT_BASE_DES_DONNEES avec des valeurs FALSE
INSERT INTO ETAT_BASE_DES_DONNEES (ATTRIBUT, VALEUR) VALUES
('creation_options', FALSE),
('creation_classes', FALSE),
('creation_cours', FALSE),
('enregistrement_enseignants', FALSE),
('creation_horaires_des_cours', FALSE),
('creation_horaire_ex_1s_so', FALSE),
('creation_horaire_ex_1s_hs', FALSE),
('creation_horaire_ex_2s_so', FALSE),
('creation_horaire_ex_2s_hs', FALSE),
('assignation_place_ex_1s', FALSE),
('assignation_place_ex_2s', FALSE),
('creation_salles_examens1s', FALSE),
('horaire_ex_ratt', FALSE),
('creation_salles_examens2s', FALSE),
('creation_ecole', FALSE),
('enregistrement_eleves', FALSE),
('av', FALSE);

-- Initialisation de Option
Insert into Section (NOM, ABREVIATION, CYCLE) values ('EDUCATION DE BASE', 'EB', 'EB');