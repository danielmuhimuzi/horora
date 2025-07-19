
-- Script de nettoyage pour nouvelle année scolaire

-- Supprimer les contraintes dépendantes
DELETE FROM HORAIRE_COURS;
DELETE FROM INDISPONIBILITE_HORAIRE_COURS;
DELETE FROM ELEVE;

-- Supprimer les contraintes liées aux ossatures
DELETE FROM HORAIRE_SURVEILLANCE_EX;
DELETE FROM HORAIRE_EXAMEN;
DELETE FROM BLOCUS_EXAMENS;
DELETE FROM ASSIGN_OSS_HOR_EX;
DELETE FROM HORS_SERIE;

-- Supprimer les contraintes de cours par classe
DELETE FROM CONTRAINTE_CLASSE;

-- Supprimer les ossatures d'horaire d'examen
DELETE FROM OSSATURE_HORAIRE_EXAMENS;

-- Supprimer les surveillants
DELETE FROM SURVEILLANTS;

-- Supprimer les salles d'examen (lié à assignation, mais non concerné ici)
DELETE FROM SALLE_EXAMENS;

-- Supprimer les structures d’horaires de cours
DELETE FROM STRUCT_HORAIRE_COURS;
