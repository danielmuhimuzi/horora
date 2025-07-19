package dribblesoft.DataRepresntation.DataModel;

import dribblesoft.DataRepresntation.Utility.Field;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.*;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class Option extends BaseDataModel {

    private final Field<String> nom;
    private final Field<String> abreviation;
    private final Field<String> cycle;
    private final ArrayList<Integer> classes;

    public Option() throws DatabaseAccessException, TriggerException {
        super();
        nom = new Field<>("NOM");
        abreviation = new Field<>("ABREVIATION");
        cycle = new Field<>("CYCLE");
        classes = new ArrayList<>();
    }

    public Option(int id) throws DatabaseAccessException, TriggerException {
        super(id);
        nom = new Field<>("NOM");
        abreviation = new Field<>("ABREVIATION");
        cycle = new Field<>("CYCLE");
        select();
        classes = new ArrayList<>();
        selectClasses();
    }

    @Override
    public void insert() throws DatabaseAccessException, TriggerException {
        Query query = getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.INSERT);
        query.putData(new Data<>(nom.getAttribut(), nom.getValeur()));
        query.putData(new Data<>(abreviation.getAttribut(), abreviation.getValeur()));
        query.putData(new Data<>(cycle.getAttribut(), cycle.getValeur()));
        QueryBuilderDirector.execute(query);
    }

    @Override
    public void update() throws DatabaseAccessException, TriggerException {
        Query query = getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.UPDATE);

        ArrayList<Field<String>> updateList = new ArrayList<>();
        updateList.add(nom);
        updateList.add(abreviation);
        updateList.add(cycle);

        for (Field<String> field : updateList) {
            if (field.isUpdated()) {
                Data<String> data = new Data<>(field.getAttribut(), field.getValeur());
                data.setUpdated();
                query.putData(data);
            }
        }

        query.setWhereClause("where ID = " + getId());
        QueryBuilderDirector.execute(query);
    }

    @Override
    public void select() throws DatabaseAccessException, TriggerException {
        Query query = getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.SELECT);
        query.setWhereClause("WHERE ID = " + getId());

        QueryBuilderDirector.execute(query);
        ResultSet rs = query.getResultatSet();

        try {
            if (rs.next()) {
                nom.setValeur(rs.getString("NOM"));
                abreviation.setValeur(rs.getString("ABREVIATION"));
                cycle.setValeur(rs.getString("CYCLE"));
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
        query.setWhereClause("WHERE ID = " + getId());
        QueryBuilderDirector.execute(query);
    }

    @Override
    public void buildQuery() {
        getQuery().setTableName(DatabaseObjects.OPTION);
        getQuery().setSelectAll();
    }

    public Field<String> getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom.setValeur(nom);
    }

    public Field<String> getAbreviation() {
        return abreviation;
    }

    public void setAbreviation(String abreviation) {
        this.abreviation.setValeur(abreviation);
    }

    public Field<String> getCycle() {
        return cycle;
    }

    public void setCycle(String cycle) {
        this.cycle.setValeur(cycle);
    }

    public ArrayList<Integer> getClasses() {
        return classes;
    }

    private void selectClasses() throws DatabaseAccessException, TriggerException {
        Query query = new Query();
        query.setTableName(DatabaseObjects.CLASSE);
        query.setQueryType(QueryTypes.SELECT);
        query.putData(new Data<>("ID"));
        query.setWhereClause("WHERE section = " + getId());

        QueryBuilderDirector.execute(query);
        ResultSet rs = query.getResultatSet();

        try {
            while (rs.next()) {
                classes.add(rs.getInt("ID"));
            }
        } catch (SQLException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e);
        }
    }

    public static ArrayList<Option> getOptions() throws DatabaseAccessException, TriggerException {
        if (options == null) {
            initOptions();
        }
        return options;
    }

    private static void initOptions() throws DatabaseAccessException, TriggerException {
        options = new ArrayList<>();
        Query query = new Query();
        query.setTableName(DatabaseObjects.OPTION);
        query.setQueryType(QueryTypes.SELECT);
        query.putData(new Data<>("ID"));

        QueryBuilderDirector.execute(query);
        ResultSet rs = query.getResultatSet();

        try {
            while (rs.next()) {
                Option option = new Option(rs.getInt("ID"));
                options.add(option);
            }
        } catch (SQLException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e);
        }
    }

    public static final String cycleEB = "EB";
    public static final String cycleH = "H";
    public static final String cycleHT = "HT";

    private static ArrayList<Option> options;
}
