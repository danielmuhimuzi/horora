package dribblesoft.DataRepresntation.horaireExamen;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.SalleExamen;
import dribblesoft.DataRepresntation.Utility.Field;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.*;
import dribblesoft.flyWeight.FlyWeight;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Map.Entry;
import java.util.TreeMap;

public class HoraireSurvExSalle extends BaseDataModel {

    private final TreeMap<LocalDate, ArrayList<Integer>> data;
    private final Field<Integer> session;
    private final Field<Integer> salle;
    private int nbrSurveillants;

    public HoraireSurvExSalle() throws DatabaseAccessException, TriggerException {
        super();
        this.data = new TreeMap<>();
        this.session = new Field<>("SESSSION");
        this.salle = new Field<>("SALLE");
    }

    public HoraireSurvExSalle(int salle, int session) throws DatabaseAccessException, TriggerException {
        super(0);
        this.data = new TreeMap<>();
        this.session = new Field<>("SESSSION", session);
        this.salle = new Field<>("SALLE");
        this.setSalle(salle);
        this.select();
    }

    @Override
    public void insert() throws DatabaseAccessException, TriggerException {
        for (Entry<LocalDate, ArrayList<Integer>> entry : this.data.entrySet()) {
            LocalDate date = entry.getKey();
            ArrayList<Integer> surveillants = entry.getValue();

            for (int prof : surveillants) {
                Query query = this.getQuery();
                query.eraseData();
                query.setQueryType(QueryTypes.INSERT);

                query.putData(new Data<>(this.session.getAttribut(), this.session.getValeur()));
                query.putData(new Data<>("JOUR", Date.valueOf(date)));
                query.putData(new Data<>(this.salle.getAttribut(), this.salle.getValeur()));
                query.putData(new Data<>("SURVEILLANT", prof));

                QueryBuilderDirector.execute(query);
            }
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
        query.setWhereClause("WHERE SESSSION = " + getSession() + " AND SALLE = " + getSalle());

        QueryBuilderDirector.execute(query);
        ResultSet rs = query.getResultatSet();

        try {
            while (rs.next()) {
                LocalDate date = rs.getDate("JOUR").toLocalDate();
                int prof = rs.getInt("SURVEILLANT");
                this.put(date, prof);
            }
        } catch (SQLException e) {
            DatabaseAccessException dae = new DatabaseAccessException();
            dae.setSource(e);
            throw dae;
        }
    }

    @Override
    public void delete() throws DatabaseAccessException, TriggerException {
        Query query = this.getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.DELETE);
        query.setWhereClause("WHERE SESSSION = " + getSession() + " AND SALLE = " + getSalle());

        QueryBuilderDirector.execute(query);
    }

    @Override
    public void buildQuery() {
        this.getQuery().setTableName(DatabaseObjects.HOR_SURV_EX);
        this.getQuery().setSelectAll();
    }

    public void put(LocalDate date, int prof) {
        this.data.computeIfAbsent(date, k -> new ArrayList<>()).add(prof);
    }

    public void put(LocalDate date, ArrayList<Integer> listProfs) {
        this.data.put(date, listProfs);
    }

    public void setSession(int session) {
        this.session.setValeur(session);
    }

    public int getSession() {
        return this.session.getValeur();
    }

    public void setSalle(int salle) throws DatabaseAccessException, TriggerException {
        this.salle.setValeur(salle);
        SalleExamen salleEx = (SalleExamen) FlyWeight.getFlyWeight(FlyWeight.SALLE_EX).get(salle);
        this.nbrSurveillants = salleEx.getNbrSurveillants();
    }

    public int getSalle() {
        return this.salle.getValeur();
    }

    public TreeMap<LocalDate, ArrayList<Integer>> getData() {
        return this.data;
    }

    public int getNbrSurveillants() {
        return this.nbrSurveillants;
    }
}