package dribblesoft.application.utilities;

import dribblesoft.DataRepresntation.DataModel.ContrainteClasse;
import dribblesoft.DataRepresntation.DataModel.ContrainteClasse.TypeContrCl;
import dribblesoft.DataRepresntation.DataModel.ContrainteCours;
import dribblesoft.DataRepresntation.DataModel.ContrainteExamen;
import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.DatabaseObjects;
import dribblesoft.DatabaseAccess.RootAccess.Query;
import dribblesoft.DatabaseAccess.RootAccess.QueryBuilderDirector;
import dribblesoft.DatabaseAccess.RootAccess.QueryTypes;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;

public class ContrainteCoursGraphicHandler {
    private Cours cours;
    private final HashSet<Cours> listCours;
    private final HashSet<Integer> classeIds;
    private ContrainteClasse troncCommun;
    private ContrainteClasse parallele;
    private ContrainteCours contrCours;
    private ContrainteExamen contrEx;

    public ContrainteCoursGraphicHandler() {
        this.listCours = new HashSet<>();
        this.classeIds = new HashSet<>();
        try {
            this.troncCommun = new ContrainteClasse(TypeContrCl.TRONC_COMMUN);
            this.parallele = new ContrainteClasse(TypeContrCl.PARALLELE);
            this.contrCours = new ContrainteCours();
            this.contrEx = new ContrainteExamen();
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }

    public ContrainteCoursGraphicHandler(Cours cours) {
        this();
        this.cours = cours;
    }

    public void insertCours() {
        try {
            this.cours.insert();
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.INSERT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }

    public void insertTroncCommun1() {
        try {
            if (!this.classeIds.isEmpty()) {
                for (int idCl : this.classeIds) {
                    Cours c = new Cours();
                    c.setNom(this.cours.getNom().getValeur());
                    c.setAbrege(this.cours.getAbrege().getValeur());
                    c.setClasse(idCl);
                    c.setContrainteCours(this.cours.getContrCours());

                    Query query = new Query();
                    query.setQueryType(QueryTypes.SELECT);
                    query.setSelectAll();
                    query.setTableName(DatabaseObjects.COURS);
                    query.setWhereClause("WHERE NOM = '" + this.cours.getNom().getValeur() + "' AND CLASSE = " + idCl);
                    QueryBuilderDirector.execute(query);

                    ResultSet rs = query.getResultatSet();

                    if (!rs.next()) {
                        c.insert();

                        query.eraseData();
                        query.setQueryType(QueryTypes.SELECT);
                        query.setSelectAll();
                        query.setTableName(DatabaseObjects.COURS);
                        query.setWhereClause("WHERE NOM = '" + this.cours.getNom().getValeur() + "' AND CLASSE = " + idCl);
                        QueryBuilderDirector.execute(query);

                        rs = query.getResultatSet();
                        rs.next();
                        c.setId(rs.getInt("ID"));
                    } else {
                        c.setId(rs.getInt("ID"));
                    }

                    this.listCours.add(c);
                    this.troncCommun.addCours_Classe(c.getId(), idCl);
                }

                this.troncCommun.addCours_Classe(this.cours.getId(), this.cours.getClasse().getValeur());
                this.troncCommun.insert();
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        } catch (SQLException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
        }
    }

    public void insertTroncCommun2() {
        for (Cours c : this.listCours) {
            this.troncCommun.addCours_Classe(c.getId(), c.getClasse().getValeur());
        }

        try {
            this.troncCommun.insert();
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.INSERT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }

    public void insertParallele1() {
        try {
            if (!this.classeIds.isEmpty()) {
                for (int idCl : this.classeIds) {
                    Cours c = new Cours();
                    c.setNom(this.cours.getNom().getValeur());
                    c.setAbrege(this.cours.getAbrege().getValeur());
                    c.setClasse(idCl);
                    c.setContrainteCours(this.cours.getContrCours());

                    Query query = new Query();
                    query.setQueryType(QueryTypes.SELECT);
                    query.setSelectAll();
                    query.setTableName(DatabaseObjects.COURS);
                    query.setWhereClause("WHERE NOM = '" + this.cours.getNom().getValeur() + "' AND CLASSE = " + idCl);
                    QueryBuilderDirector.execute(query);

                    ResultSet rs = query.getResultatSet();

                    if (!rs.next()) {
                        c.insert();

                        query.eraseData();
                        query.setQueryType(QueryTypes.SELECT);
                        query.setSelectAll();
                        query.setTableName(DatabaseObjects.COURS);
                        query.setWhereClause("WHERE NOM = '" + this.cours.getNom().getValeur() + "' AND CLASSE = " + idCl);
                        QueryBuilderDirector.execute(query);

                        rs = query.getResultatSet();
                        rs.next();
                        c.setId(rs.getInt("ID"));
                    } else {
                        c.setId(rs.getInt("ID"));
                    }

                    this.listCours.add(c);
                    this.parallele.addCours_Classe(c.getId(), idCl);
                }

                this.parallele.addCours_Classe(this.cours.getId(), this.cours.getClasse().getValeur());
                this.parallele.insert();
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        } catch (SQLException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
        }
    }

    public void insertParallele2() {
        for (Cours c : this.listCours) {
            this.parallele.addCours_Classe(c.getId(), c.getClasse().getValeur());
        }

        try {
            this.parallele.insert();
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.INSERT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }

    public void insertContraintesCours1() {
        try {
            for (Cours c : this.listCours) {
                ContrainteCours cc = c.getContrCours();
                cc.setNbrHeures(this.contrCours.getNbrHeures().getValeur());
                cc.setNbrHeuresCons(this.contrCours.getNbrHeuresCons().getValeur());
                cc.setPreference(this.contrCours.getPreference().getValeur());
                cc.insert();
            }

            ContrainteCours cc = this.cours.getContrCours();
            cc.setNbrHeures(this.contrCours.getNbrHeures().getValeur());
            cc.setNbrHeuresCons(this.contrCours.getNbrHeuresCons().getValeur());
            cc.setPreference(this.contrCours.getPreference().getValeur());
            cc.insert();
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.INSERT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }

    public void insertContraintesCours2() {
        try {
            for (Cours c : this.listCours) {
                ContrainteCours cc = c.getContrCours();
                cc.setNbrHeures(this.contrCours.getNbrHeures().getValeur());
                cc.setNbrHeuresCons(this.contrCours.getNbrHeuresCons().getValeur());
                cc.setPreference(this.contrCours.getPreference().getValeur());
                cc.update();
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.UPDATE, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }

    public void insertContrainteExamen1() {
        try {
            for (Cours c : this.listCours) {
                ContrainteExamen ce = c.getContrEx();
                ce.setStatutEx(this.contrEx.getStatutEx().getValeur());
                ce.setImportance(this.contrEx.getImportance().getValeur());
                ce.insert();
            }

            ContrainteExamen ce = this.cours.getContrEx();
            ce.setStatutEx(this.contrEx.getStatutEx().getValeur());
            ce.setImportance(this.contrEx.getImportance().getValeur());
            ce.insert();
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.INSERT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }

    public void insertContrainteExamen2() {
        try {
            for (Cours c : this.listCours) {
                ContrainteExamen ce = c.getContrEx();
                ce.setStatutEx(this.contrEx.getStatutEx().getValeur());
                ce.setImportance(this.contrEx.getImportance().getValeur());
                ce.update();
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.UPDATE, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }

    public HashSet<Integer> getListClasses() {
        return this.classeIds;
    }

    public HashSet<Cours> getListCours() {
        return this.listCours;
    }

    public ContrainteCours getContrCours() {
        return contrCours;
    }

    public void setContrCours(ContrainteCours contrCours) {
        this.contrCours = contrCours;
    }

    public ContrainteExamen getContrEx() {
        return contrEx;
    }

    public void setContrEx(ContrainteExamen contrEx) {
        this.contrEx = contrEx;
    }

    public Cours getCours() {
        return this.cours;
    }

    public Cours getCours(int cl) {
        for (Cours c : this.listCours) {
            if (this.cours.getClasse().getValeur() == cl) {
                return c;
            }
        }
        return null;
    }
}