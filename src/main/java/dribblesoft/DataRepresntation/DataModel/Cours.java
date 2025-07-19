package dribblesoft.DataRepresntation.DataModel;

import dribblesoft.DataRepresntation.Utility.Field;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.Data;
import dribblesoft.DatabaseAccess.RootAccess.Query;
import dribblesoft.DatabaseAccess.RootAccess.QueryBuilderDirector;
import dribblesoft.DatabaseAccess.RootAccess.QueryTypes;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;

import java.sql.ResultSet;
import java.sql.SQLException;

public class Cours extends BaseDataModel {
    private final Field<String> nom = new Field<>("NOM");
    private final Field<String> abrege = new Field<>("ABREVIATION");
    private final Field<Integer> classe = new Field<>("CLASSE");
    private final Field<Integer> prof = new Field<>("ENSEIGNANT");
    private ContrainteCours contrCours;
    private ContrainteExamen contrEx;

    public Cours() throws DatabaseAccessException, TriggerException {
        this.createContrCours();
        this.createContrEx();
    }

    public Cours(int ID) throws DatabaseAccessException, TriggerException {
        super(ID);
        this.createContrCours();
        this.createContrEx();
        this.select();
    }

    @Override
    public void insert() throws DatabaseAccessException, TriggerException {
        Query query = this.getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.INSERT);

        if (nom.getValeur() != null) query.putData(new Data<>(nom.getAttribut(), nom.getValeur()));
        if (abrege.getValeur() != null) query.putData(new Data<>(abrege.getAttribut(), abrege.getValeur()));
        if (classe.getValeur() != null) query.putData(new Data<>(classe.getAttribut(), classe.getValeur()));
        if (prof.getValeur() != null && prof.getValeur() != 0) query.putData(new Data<>(prof.getAttribut(), prof.getValeur()));

        QueryBuilderDirector.execute(query);
    }

    @Override
    public void update() throws DatabaseAccessException, TriggerException {
        Query query = this.getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.UPDATE);

        if (nom.isUpdated()) query.putData(new Data<>(nom.getAttribut(), nom.getValeur()));
        if (abrege.isUpdated()) query.putData(new Data<>(abrege.getAttribut(), abrege.getValeur()));
        if (classe.isUpdated()) query.putData(new Data<>(classe.getAttribut(), classe.getValeur()));
        if (prof.isUpdated() && prof.getValeur() != 0) query.putData(new Data<>(prof.getAttribut(), prof.getValeur()));

        query.setWhereClause("WHERE ID = " + getId());
        QueryBuilderDirector.execute(query);

        getContrEx().update();
        getContrCours().update();
    }

    @Override
    public void select() throws DatabaseAccessException, TriggerException {
        Query query = this.getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.SELECT);
        query.setWhereClause("WHERE ID = " + getId());
        QueryBuilderDirector.execute(query);

        ResultSet rs = query.getResultatSet();
        try {
            if (rs.next()) {
                nom.setValeur(rs.getString(nom.getAttribut()));
                abrege.setValeur(rs.getString(abrege.getAttribut()));
                classe.setValeur(rs.getInt(classe.getAttribut()));
                prof.setValeur(rs.getInt(prof.getAttribut()));
            }
        } catch (SQLException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e);
        }

        getContrEx().select();
        getContrCours().select();
    }

    @Override
    public void delete() throws DatabaseAccessException, TriggerException {
        Query query = this.getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.DELETE);
        query.setWhereClause("WHERE ID = " + getId());
        QueryBuilderDirector.execute(query);
    }

    @Override
    public void buildQuery() {
        Query query = this.getQuery();
        query.setTableName("COURS");
        query.setSelectAll();
    }

    public Field<String> getNom() { return nom; }
    public void setNom(String nom) { this.nom.setValeur(nom); }

    public Field<String> getAbrege() { return abrege; }
    public void setAbrege(String abrege) { this.abrege.setValeur(abrege); }

    public Field<Integer> getClasse() { return classe; }
    public void setClasse(Integer classe) { this.classe.setValeur(classe); }

    public Field<Integer> getProf() { return prof; }
    public void setProf(Integer prof) { this.prof.setValeur(prof); }

    public ContrainteCours getContrCours() throws DatabaseAccessException, TriggerException {
        if (contrCours == null) createContrCours();
        return contrCours;
    }

    private void createContrCours() throws DatabaseAccessException, TriggerException {
        contrCours = new ContrainteCours();
        contrCours.setCours(getId());
        contrCours.setNbrHeures(1);
        contrCours.setNbrHeuresCons(1);
        contrCours.setPreference(1);
    }

    public ContrainteExamen getContrEx() throws DatabaseAccessException, TriggerException {
        if (contrEx == null) createContrEx();
        return contrEx;
    }

    private void createContrEx() throws DatabaseAccessException, TriggerException {
        contrEx = new ContrainteExamen();
        contrEx.setCours(this.getId());
        contrEx.setCours(getId());
        contrEx.setStatutEx(2);
        contrEx.setImportance(ContrainteExamen.Importance.MAJEUR);
    }

    public void setContrainteCours(ContrainteCours contrCours) {
        this.contrCours = contrCours;
    }

    @Override
    public String toString() {
        return nom.getValeur() + " " + abrege.getValeur();
    }
}