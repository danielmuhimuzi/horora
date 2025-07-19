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

public class ContrainteExamen extends BaseDataModel {

    private final Field<Integer> cours;
    private final Field<Integer> statutEx;
    private final Field<Importance> importance;

    public static final int NO_EXAM = 1;
    public static final int ORDINAIRE = 2;
    public static final int HORS_SERIE = 3;

    public ContrainteExamen() throws DatabaseAccessException, TriggerException {
        super();
        this.cours = new Field<>("COURS");
        this.statutEx = new Field<>("STATUT_EXAMEN");
        this.importance = new Field<>("IMPORTANCE");
    }

    @Override
    public void insert() throws DatabaseAccessException, TriggerException {
        Query query = getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.INSERT);

        if (cours.getValeur() != null)
            query.putData(new Data<>(cours.getAttribut(), cours.getValeur()));
        if (statutEx.getValeur() != null)
            query.putData(new Data<>(statutEx.getAttribut(), statutEx.getValeur()));
        if (importance.getValeur() != null)
            query.putData(new Data<>(importance.getAttribut(), importance.getValeur().toString()));

        QueryBuilderDirector.execute(query);
    }

    @Override
    public void update() throws DatabaseAccessException, TriggerException {
        Query query = getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.UPDATE);

        //if (statutEx.isUpdated())
            query.putData(new Data<>(statutEx.getAttribut(), statutEx.getValeur()));
        //if (importance.isUpdated())
            query.putData(new Data<>(importance.getAttribut(), importance.getValeur().toString()));

        query.setWhereClause("WHERE COURS = " + cours.getValeur());
        QueryBuilderDirector.execute(query);
    }

    @Override
    public void select() throws DatabaseAccessException, TriggerException {
        Query query = getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.SELECT);
        query.setWhereClause("WHERE COURS = " + cours.getValeur());
        QueryBuilderDirector.execute(query);

        ResultSet rs = query.getResultatSet();
        try {
            if (rs.next()) {
                statutEx.setValeur(rs.getInt(statutEx.getAttribut()));
                importance.setValeur(Importance.valueOf(rs.getString(importance.getAttribut())));
            }
        } catch (SQLException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e);
        }
    }

    @Override
    public void delete() throws DatabaseAccessException, TriggerException {
        Query query = getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.DELETE);
        query.setWhereClause("WHERE COURS = " + cours.getValeur());
        QueryBuilderDirector.execute(query);
    }

    @Override
    public void buildQuery() {
        Query query = getQuery();
        query.setTableName("CONTRAINTE_EXAMEN");
        query.setSelectAll();
    }

    public Field<Integer> getCours() {
        return cours;
    }

    public void setCours(Integer cours) {
        this.cours.setValeur(cours);
    }

    public Field<Integer> getStatutEx() {
        return statutEx;
    }

    public void setStatutEx(Integer statutEx) {
        this.statutEx.setValeur(statutEx);
    }

    public Field<Importance> getImportance() {
        return importance;
    }

    public void setImportance(Importance importance) {
        this.importance.setValeur(importance);
    }

    public enum Importance {
        BLOCUS,
        MAJEUR,
        MINEUR
    }
}