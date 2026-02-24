package dribblesoft.DatabaseAccess.RootAccess;

/**
 * Class containing all SQL scripts as constants to avoid external SQL files.
 * This provides better security and simplifies deployment.
 */
public final class EmbeddedSqlScripts {

    // Main database structure creation script
    public static final String DATABASE_STRUCTURE =
            """
                    -- Script de création complet de la base H2 : hororaDatabase
                    
                    CREATE TABLE INFORMATIONS_GENERALES (
                        ATTRIBUT VARCHAR(120) NOT NULL,
                        VALEUR   VARCHAR(250),
                        PRIMARY KEY (ATTRIBUT)
                    );
                    
                    CREATE TABLE ETAT_BASE_DES_DONNEES (
                        ATTRIBUT VARCHAR(64) NOT NULL,
                        VALEUR   BOOLEAN,
                        PRIMARY KEY (ATTRIBUT)
                    );
                    
                    CREATE TABLE SECTION (
                        ID           INTEGER AUTO_INCREMENT PRIMARY KEY,
                        NOM          VARCHAR(256) NOT NULL,
                        ABREVIATION  VARCHAR(24) NOT NULL,
                        CYCLE        VARCHAR(8)
                    );
                    
                    CREATE TABLE STRUCT_HORAIRE_COURS (
                        ID           INTEGER AUTO_INCREMENT PRIMARY KEY,
                        NBR_H_AVP    INTEGER NOT NULL,
                        NBR_H_APP    INTEGER NOT NULL,
                        NBR_H_SUPP   INTEGER,
                        LUNDI        INTEGER NOT NULL,
                        MARDI        INTEGER NOT NULL,
                        MERCREDI     INTEGER NOT NULL,
                        JEUDI        INTEGER NOT NULL,
                        VENDREDI     INTEGER NOT NULL,
                        SAMEDI       INTEGER,
                        PROF         BOOLEAN
                    );
                    
                    CREATE TABLE CLASSE (
                        ID                   INTEGER AUTO_INCREMENT PRIMARY KEY,
                        SECTION              INTEGER NOT NULL,
                        ORDRE                CHAR(1),
                        DEGRE                INTEGER,
                        STRUCT_HORAIRE_COURS INTEGER,
                        FOREIGN KEY (SECTION) REFERENCES SECTION(ID) ON DELETE CASCADE,
                        FOREIGN KEY (STRUCT_HORAIRE_COURS) REFERENCES STRUCT_HORAIRE_COURS(ID) ON DELETE SET NULL
                    );
                    
                    CREATE TABLE SALLE_EXAMENS (
                        ID                   INTEGER AUTO_INCREMENT PRIMARY KEY,
                        NOM                  VARCHAR(32) NOT NULL,
                        ABREVIATION          VARCHAR(8),
                        CLASSE               INTEGER,
                        NBR_PLACES_PAR_BANC  INTEGER NOT NULL,
                        NBR_BANCS_PAR_RANGEE INTEGER NOT NULL,
                        NBR_RANGEES          INTEGER NOT NULL,
                        NBR_SURVEILLANTS     INTEGER NOT NULL,
                        FOREIGN KEY (CLASSE) REFERENCES CLASSE(ID) ON DELETE SET NULL
                    );
                    
                    CREATE TABLE ELEVE (
                        ID       INTEGER AUTO_INCREMENT PRIMARY KEY,
                        NOM      VARCHAR(64) NOT NULL,
                        POST_NOM VARCHAR(64) NOT NULL,
                        PRENOM   VARCHAR(64),
                        CLASSE   INTEGER,
                        NUMERO   INTEGER,
                        FOREIGN KEY (CLASSE) REFERENCES CLASSE(ID) ON DELETE CASCADE
                    );
                    
                    CREATE TABLE ENSEIGNANT (
                        ID                 INTEGER AUTO_INCREMENT PRIMARY KEY,
                        NOM                VARCHAR(64) NOT NULL,
                        POST_NOM           VARCHAR(64) NOT NULL,
                        PRENOM             VARCHAR(64),
                        DOMAINE_PRINCIPAL  VARCHAR(64)
                    );
                    
                    CREATE TABLE COURS (
                        ID          INTEGER AUTO_INCREMENT PRIMARY KEY,
                        NOM         VARCHAR(128) NOT NULL,
                        ABREVIATION VARCHAR(8) NOT NULL,
                        CLASSE      INTEGER NOT NULL,
                        ENSEIGNANT  INTEGER,
                        FOREIGN KEY (CLASSE) REFERENCES CLASSE(ID) ON DELETE CASCADE,
                        FOREIGN KEY (ENSEIGNANT) REFERENCES ENSEIGNANT(ID) ON DELETE SET NULL
                    );
                    
                    CREATE TABLE CONTRAINTE_COURS (
                        COURS                INTEGER NOT NULL PRIMARY KEY,
                        NOMBRE_HEURES        INTEGER,
                        NBR_HEURES_CONSECUT  INTEGER,
                        PREFERENCE           INTEGER,
                        FOREIGN KEY (COURS) REFERENCES COURS(ID) ON DELETE CASCADE
                    );
                    
                    CREATE TABLE CONTRAINTE_EXAMEN (
                        COURS          INTEGER NOT NULL PRIMARY KEY,
                        IMPORTANCE     VARCHAR(32),
                        STATUT_EXAMEN  INTEGER,
                        FOREIGN KEY (COURS) REFERENCES COURS(ID) ON DELETE CASCADE
                    );
                    
                    CREATE TABLE INDISPONIBILITE_HORAIRE_COURS (
                        ID                   INTEGER AUTO_INCREMENT PRIMARY KEY,
                        TYPE_HORAIRE         INTEGER,
                        TYPE_INDISPONIBILITE INTEGER,
                        CLASSE               INTEGER,
                        ENSEIGNANT           INTEGER,
                        JOUR                 INTEGER,
                        INDICE               INTEGER,
                        MESSAGE              VARCHAR(32),
                        FOREIGN KEY (CLASSE) REFERENCES CLASSE(ID) ON DELETE CASCADE,
                        FOREIGN KEY (ENSEIGNANT) REFERENCES ENSEIGNANT(ID) ON DELETE CASCADE
                    );
                    
                    CREATE TABLE HORAIRE_COURS (
                        CLASSE        INTEGER NOT NULL,
                        JOUR          INTEGER NOT NULL,
                        NUMERO_HEURE  INTEGER NOT NULL,
                        COURS         INTEGER,
                        ENSEIGNANT    INTEGER,
                        MESSAGE       VARCHAR(16),
                        PRIMARY KEY (COURS, JOUR, NUMERO_HEURE),
                        FOREIGN KEY (CLASSE) REFERENCES CLASSE(ID) ON DELETE CASCADE,
                        FOREIGN KEY (ENSEIGNANT) REFERENCES ENSEIGNANT(ID) ON DELETE CASCADE
                    );
                    
                    CREATE TABLE OSSATURE_HORAIRE_EXAMENS (
                        ID                 INTEGER AUTO_INCREMENT PRIMARY KEY,
                        SESSSION           INTEGER NOT NULL,
                        DEBUT              DATE,
                        FIN                DATE,
                        NBR_MAX_EX_PAR_JR  INTEGER,
                        PROF               BOOLEAN,
                        SATURDAY           BOOLEAN
                    );
                    
                    CREATE TABLE ASSIGN_OSS_HOR_EX (
                        CLASSE    INTEGER NOT NULL,
                        OSSATURE  INTEGER,
                        SESSSION  INTEGER NOT NULL,
                        PRIMARY KEY (CLASSE, SESSSION),
                        FOREIGN KEY (CLASSE) REFERENCES CLASSE(ID) ON DELETE CASCADE,
                        FOREIGN KEY (OSSATURE) REFERENCES OSSATURE_HORAIRE_EXAMENS(ID) ON DELETE CASCADE
                    );
                    
                    CREATE TABLE BLOCUS_EXAMENS (
                        JOUR      DATE NOT NULL,
                        OSSATURE  INTEGER NOT NULL,
                        SESSSION  INTEGER NOT NULL,
                        PRIMARY KEY (JOUR, OSSATURE, SESSSION),
                        FOREIGN KEY (OSSATURE) REFERENCES OSSATURE_HORAIRE_EXAMENS(ID) ON DELETE CASCADE
                    );
                    
                    CREATE TABLE CONTRAINTE_CLASSE (
                        COURS            INTEGER NOT NULL,
                        CLASSE           INTEGER NOT NULL,
                        TYPE_CONTRAINTE  VARCHAR(16) NOT NULL,
                        ID               INTEGER NOT NULL,
                        PRIMARY KEY (COURS, CLASSE, TYPE_CONTRAINTE),
                        FOREIGN KEY (COURS) REFERENCES COURS(ID) ON DELETE CASCADE,
                        FOREIGN KEY (CLASSE) REFERENCES CLASSE(ID) ON DELETE CASCADE
                    );
                    
                    CREATE TABLE HORS_SERIE (
                        ID        INTEGER NOT NULL PRIMARY KEY,
                        SESSSION  INTEGER NOT NULL,
                        DEBUT     DATE,
                        FOREIGN KEY (ID) REFERENCES OSSATURE_HORAIRE_EXAMENS(ID) ON DELETE CASCADE
                    );
                    
                    CREATE TABLE SURVEILLANTS (
                        ID         INTEGER AUTO_INCREMENT PRIMARY KEY,
                        NOM        VARCHAR(64) NOT NULL,
                        POST_NOM   VARCHAR(64) NOT NULL,
                        PRENOM     VARCHAR(64) NOT NULL,
                        ENSEIGNANT INTEGER,
                        FOREIGN KEY (ENSEIGNANT) REFERENCES ENSEIGNANT(ID) ON DELETE SET NULL
                    );
                    
                    CREATE TABLE HORAIRE_EXAMEN (
                        CLASSE      INTEGER NOT NULL,
                        JOUR        DATE NOT NULL,
                        COURS       INTEGER NOT NULL,
                        INDICE      INTEGER NOT NULL,
                        ENSEIGNANT  INTEGER NOT NULL,
                        SESSSION    INTEGER NOT NULL,
                        PRIMARY KEY (COURS, SESSSION, JOUR, INDICE),
                        FOREIGN KEY (COURS) REFERENCES COURS(ID) ON DELETE CASCADE,
                        FOREIGN KEY (CLASSE) REFERENCES CLASSE(ID) ON DELETE CASCADE,
                        FOREIGN KEY (ENSEIGNANT) REFERENCES ENSEIGNANT(ID) ON DELETE CASCADE
                    );
                    
                    CREATE TABLE ASSIGNATION_SALLE_EX (
                        ELEVE         INTEGER NOT NULL PRIMARY KEY,
                        SALLE         INTEGER NOT NULL,
                        NUMERO_RANGE  INTEGER,
                        NUMERO_BANC   INTEGER,
                        NUMERO_PLACE  INTEGER,
                        FOREIGN KEY (ELEVE) REFERENCES ELEVE(ID) ON DELETE CASCADE,
                        FOREIGN KEY (SALLE) REFERENCES SALLE_EXAMENS(ID) ON DELETE CASCADE
                    );
                    
                    CREATE TABLE HORAIRE_SURVEILLANCE_EX (
                        SESSSION     INTEGER NOT NULL,
                        JOUR         DATE NOT NULL,
                        SALLE        INTEGER NOT NULL,
                        SURVEILLANT  INTEGER NOT NULL,
                        PRIMARY KEY (SESSSION, JOUR, SALLE, SURVEILLANT),
                        FOREIGN KEY (SALLE) REFERENCES SALLE_EXAMENS(ID) ON DELETE CASCADE,
                        FOREIGN KEY (SURVEILLANT) REFERENCES SURVEILLANTS(ID) ON DELETE CASCADE
                    );
                    """;

    // Initial data for tables
    public static final String INIT_TABLES =
            """
                    -- Initialisation de INFORMATIONS_GENERALES avec des valeurs NULL
                    INSERT INTO INFORMATIONS_GENERALES (ATTRIBUT, VALEUR) VALUES\s
                    ('NOM', NULL),
                    ('ANNEE SCOLAIRE', NULL),
                    ('AGREEMENT', NULL),
                    ('PROVINCE', NULL),
                    ('VILLE', NULL),
                    ('ADRESSE PHYSIQUE', NULL),
                    ('E_MAIL', NULL),
                    ('SITE WEB', NULL),
                    ('TELE', NULL),
                    ('activationKey', '5FC1-2L9A-KL03-X2G7'),
                    -- Ajout des identifiants matériels pour la vérification d'activation
                    ('PC_MAC_ADDRESS', NULL),
                    ('PC_DISK_SERIAL', NULL),
                    ('PC_MOTHERBOARD_ID', NULL),
                    ('PC_CPU_ID', NULL),
                    ('PC_HARDWARE_HASH', NULL);
                    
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
                    """;

    // Clean school year script
    public static final String CLEAN_SCHOOL_YEAR =
            """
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
                    
                    -- Supprimer les ossatures d'horaire d'examen
                    DELETE FROM OSSATURE_HORAIRE_EXAMENS;
                    
                    -- Supprimer les surveillants
                    DELETE FROM SURVEILLANTS;
                    
                    -- Supprimer les salles d'examen (lié à assignation, mais non concerné ici)
                    DELETE FROM SALLE_EXAMENS;
                    """;

    // Private constructor to prevent instantiation
    private EmbeddedSqlScripts() {
        // This class should not be instantiated
    }
}
