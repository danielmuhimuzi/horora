package dribblesoft.DataRepresntation.horaireExamen;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.Utility.Field;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.Data;
import dribblesoft.DatabaseAccess.RootAccess.DatabaseObjects;
import dribblesoft.DatabaseAccess.RootAccess.Query;
import dribblesoft.DatabaseAccess.RootAccess.QueryBuilderDirector;
import dribblesoft.DatabaseAccess.RootAccess.QueryTypes;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Map.Entry;
import java.util.TreeMap;

public class HoraireSurvExSurveillant extends BaseDataModel {

    private final TreeMap<LocalDate, Integer> data;
    private final Field<Integer> session;
    private final Field<Integer> surv;

    public HoraireSurvExSurveillant() throws DatabaseAccessException, TriggerException {
        super();
        this.data = new TreeMap<>();
        this.surv = new Field<>("SURVEILLANT");
        this.session = new Field<>("SESSSION");
    }

    public HoraireSurvExSurveillant(int prof, int session) throws DatabaseAccessException, TriggerException {
        super(0);
        this.data = new TreeMap<>();
        this.surv = new Field<>("SURVEILLANT", prof);
        this.session = new Field<>("SESSSION", session);
        this.select();
    }

    @Override
    public void insert() throws DatabaseAccessException, TriggerException {
        for (Entry<LocalDate, Integer> entry : this.data.entrySet()) {
            LocalDate date = entry.getKey();
            int salle = entry.getValue();

            Query query = this.getQuery();
            query.eraseData();
            query.setQueryType(QueryTypes.INSERT);

            query.putData(new Data<>(this.session.getAttribut(), this.session.getValeur()));
            query.putData(new Data<>("JOUR", Date.valueOf(date)));
            query.putData(new Data<>(this.surv.getAttribut(), this.surv.getValeur()));
            query.putData(new Data<>("SALLE", salle));

            QueryBuilderDirector.execute(query);
        }
    }

    @Override
    public void update() throws DatabaseAccessException, TriggerException {
        // Non implémenté
    }

    @Override
    public void select() throws DatabaseAccessException, TriggerException {
        Query query = this.getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.SELECT);
        query.setWhereClause("WHERE SESSSION = " + getSession() + " AND SURVEILLANT = " + getProf());

        QueryBuilderDirector.execute(query);
        ResultSet rs = query.getResultatSet();

        try {
            boolean hasData = false;
            int rowCount = 0;

            while (rs.next()) {
                hasData = true;
                rowCount++;
                LocalDate date = rs.getDate("JOUR").toLocalDate();
                int salle = rs.getInt("SALLE");
                this.put(date, salle);
            }
        } catch (SQLException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e);
        }
    }

    @Override
    public void delete() throws DatabaseAccessException, TriggerException {
        Query query = this.getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.DELETE);
        query.setWhereClause("WHERE SESSSION = " + getSession() + " AND SURVEILLANT = " + getProf());

        QueryBuilderDirector.execute(query);
    }

    @Override
    public void buildQuery() {
        this.getQuery().setTableName(DatabaseObjects.HOR_SURV_EX);
        this.getQuery().setSelectAll();
    }

    public void put(LocalDate date, int salle) {
        this.data.put(date, salle);
    }

    public void setSession(int session) {
        this.session.setValeur(session);
    }

    public int getSession() {
        return this.session.getValeur();
    }

    public void setProf(int prof) {
        this.surv.setValeur(prof);
    }

    public int getProf() {
        return this.surv.getValeur();
    }

    public TreeMap<LocalDate, Integer> getData() {
        return this.data;
    }
}