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
import java.util.ArrayList;

public class ContrainteCours extends BaseDataModel {

    private final Field<Integer> cours;
    private final Field<Integer> nbrHeures;
    private final Field<Integer> nbrHeuresCons;
    private final Field<Integer> preference;

    public ContrainteCours() throws DatabaseAccessException, TriggerException {
        super();
        this.cours = new Field<>("COURS");
        this.nbrHeures = new Field<>("NOMBRE_HEURES");
        this.nbrHeuresCons = new Field<>("NBR_HEURES_CONSECUT");
        this.preference = new Field<>("PREFERENCE");
    }

    @Override
    public void insert() throws DatabaseAccessException, TriggerException {
        Query query = getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.INSERT);

        ArrayList<Field<Integer>> insertList = new ArrayList<>();
        insertList.add(cours);
        insertList.add(nbrHeures);
        insertList.add(nbrHeuresCons);
        insertList.add(preference);

        for (Field<Integer> field : insertList) {
            if (field.getValeur() != null)
                query.putData(new Data<>(field.getAttribut(), field.getValeur()));
        }

        QueryBuilderDirector.execute(query);
    }

    @Override
    public void update() throws DatabaseAccessException, TriggerException {
        Query query = this.getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.UPDATE);

        if (this.nbrHeures.isUpdated()) {
            query.putData(new Data<>(this.nbrHeures.getAttribut(), this.nbrHeures.getValeur()));
        }
        if (this.nbrHeuresCons.isUpdated()) {
            query.putData(new Data<>(this.nbrHeuresCons.getAttribut(), this.nbrHeuresCons.getValeur()));
        }
        if (this.preference.isUpdated()) {
            query.putData(new Data<>(this.preference.getAttribut(), this.preference.getValeur()));
        }
        query.setWhereClause("WHERE COURS = " + this.cours.getValeur());
        QueryBuilderDirector.execute(query);
    }

    @Override
    public void select() throws DatabaseAccessException, TriggerException {
        Query query = this.getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.SELECT);
        query.setWhereClause("WHERE COURS = " + this.cours.getValeur());
        QueryBuilderDirector.execute(query);
        ResultSet rs = query.getResultatSet();
        try {
            if (rs.next()) {
                this.cours.setValeur(rs.getInt(this.cours.getAttribut()));
                this.nbrHeures.setValeur(rs.getInt(this.nbrHeures.getAttribut()));
                this.nbrHeuresCons.setValeur(rs.getInt(this.nbrHeuresCons.getAttribut()));
                this.preference.setValeur(rs.getInt(this.preference.getAttribut()));
                if (this.nbrHeuresCons.getValeur() == 0) {
                    this.nbrHeuresCons.setValeur(1);
                }
            }
        } catch (SQLException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
        }
    }

    @Override
    public void delete() throws DatabaseAccessException, TriggerException {
        Query query = this.getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.DELETE);
        query.setWhereClause("WHERE COURS = " + this.cours.getValeur());
        QueryBuilderDirector.execute(query);
    }

    @Override
    public void buildQuery() {
        Query query = this.getQuery();
        query.setTableName("CONTRAINTE_COURS");
        query.setSelectAll();
    }

    public Field<Integer> getCours() {
        return this.cours;
    }

    public void setCours(Integer cours) {
        this.cours.setValeur(cours);
    }

    public Field<Integer> getNbrHeures() {
        return this.nbrHeures;
    }

    public void setNbrHeures(Integer nbrHeures) {
        this.nbrHeures.setValeur(nbrHeures);
    }

    public Field<Integer> getNbrHeuresCons() {
        return this.nbrHeuresCons;
    }

    public void setNbrHeuresCons(Integer nbrHeuresCons) {
        this.nbrHeuresCons.setValeur(nbrHeuresCons);
    }

    public Field<Integer> getPreference() {
        return this.preference;
    }

    public void setPreference(Integer preference) {
        this.preference.setValeur(preference);
    }

    public interface Preference {
        int AVP = 1;
        int SUPP = 2;
    }
}