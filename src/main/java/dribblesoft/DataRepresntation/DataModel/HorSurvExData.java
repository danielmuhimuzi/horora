package dribblesoft.DataRepresntation.DataModel;

import dribblesoft.DataRepresntation.Utility.Field;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.*;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.sql.*;

public class HorSurvExData extends BaseDataModel {
    private final Field<Integer> session;
    private final Field<Date> jour;
    private final Field<Integer> salle;
    private final Field<Integer> prof;

    public HorSurvExData() throws DatabaseAccessException, TriggerException {
        super();
        this.session = new Field<>("SESSSION");
        this.jour = new Field<>("JOUR");
        this.salle = new Field<>("SALLE");
        this.prof = new Field<>("ENSEIGNANT");
    }

    @Override
    public void insert() throws DatabaseAccessException, TriggerException {
        Connection connection = null;
        PreparedStatement statement = null;

        try {
            connection = HororaConnection.getConnectionInstance().getConnection();

            StringBuilder sql = new StringBuilder("INSERT INTO ");
            sql.append(getQuery().getTableName()).append(" (");
            StringBuilder placeholders = new StringBuilder();
            ArrayList<Object> values = new ArrayList<>();

            if (this.session.getValeur() != null) {
                sql.append(this.session.getAttribut()).append(", ");
                placeholders.append("?, ");
                values.add(this.session.getValeur());
            }
            if (this.jour.getValeur() != null) {
                sql.append(this.jour.getAttribut()).append(", ");
                placeholders.append("?, ");
                values.add(this.jour.getValeur());
            }
            if (this.salle.getValeur() != null) {
                sql.append(this.salle.getAttribut()).append(", ");
                placeholders.append("?, ");
                values.add(this.salle.getValeur());
            }
            if (this.prof.getValeur() != null) {
                sql.append(this.prof.getAttribut()).append(", ");
                placeholders.append("?, ");
                values.add(this.prof.getValeur());
            }

            if (values.isEmpty()) return;

            sql.setLength(sql.length() - 2);         // remove last ", "
            placeholders.setLength(placeholders.length() - 2);

            sql.append(") VALUES (").append(placeholders).append(")");

            statement = connection.prepareStatement(sql.toString());

            for (int i = 0; i < values.size(); i++) {
                Object val = values.get(i);
                if (val instanceof Integer)
                    statement.setInt(i + 1, (Integer) val);
                else if (val instanceof java.sql.Date)
                    statement.setDate(i + 1, (java.sql.Date) val);
                else if (val instanceof Boolean)
                    statement.setBoolean(i + 1, (Boolean) val);
                else
                    statement.setObject(i + 1, val);
            }

            statement.executeUpdate();

        } catch (SQLException e) {
            DatabaseAccessException dae = new DatabaseAccessException();
            dae.setSource((SQLException) e);
            throw dae;
        } finally {
            try {
                if (statement != null) statement.close();
            } catch (SQLException e) {
                // Ignored
            }
        }
    }

    @Override
    public void update() throws DatabaseAccessException, TriggerException {
        Connection connection = null;
        PreparedStatement statement = null;

        try {
            connection = HororaConnection.getConnectionInstance().getConnection();

            StringBuilder sql = new StringBuilder("UPDATE ");
            sql.append(getQuery().getTableName()).append(" SET ");
            ArrayList<Object> values = new ArrayList<>();

            if (this.session.isUpdated()) {
                sql.append(this.session.getAttribut()).append(" = ?, ");
                values.add(this.session.getValeur());
            }
            if (this.jour.isUpdated()) {
                sql.append(this.jour.getAttribut()).append(" = ?, ");
                values.add(this.jour.getValeur());
            }
            if (this.salle.isUpdated()) {
                sql.append(this.salle.getAttribut()).append(" = ?, ");
                values.add(this.salle.getValeur());
            }
            if (this.prof.isUpdated()) {
                sql.append(this.prof.getAttribut()).append(" = ?, ");
                values.add(this.prof.getValeur());
            }

            if (values.isEmpty()) return;

            sql.setLength(sql.length() - 2); // remove last ", "
            sql.append(" WHERE SALLE = ? AND JOUR = ? AND SESSSION = ?");

            values.add(this.salle.getValeur());
            values.add(this.jour.getValeur());
            values.add(this.session.getValeur());

            statement = connection.prepareStatement(sql.toString());

            for (int i = 0; i < values.size(); i++) {
                Object val = values.get(i);
                if (val instanceof Integer)
                    statement.setInt(i + 1, (Integer) val);
                else if (val instanceof java.sql.Date)
                    statement.setDate(i + 1, (java.sql.Date) val);
                else if (val instanceof Boolean)
                    statement.setBoolean(i + 1, (Boolean) val);
                else
                    statement.setObject(i + 1, val);
            }

            statement.executeUpdate();

        } catch (SQLException e) {
            DatabaseAccessException dae = new DatabaseAccessException();
            dae.setSource((SQLException) e);
            throw dae;
        } finally {
            try {
                if (statement != null) statement.close();
            } catch (SQLException e) {
                // Ignored
            }
        }
    }

    @Override
    public void select() throws DatabaseAccessException, TriggerException {
        Query query = getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.SELECT);

        query.setWhereClause("WHERE SALLE = " + this.salle.getValeur()
                + " AND JOUR = " + this.jour.getValeur()
                + " AND SESSSION = " + this.session.getValeur());

        QueryBuilderDirector.execute(query);

        ResultSet rs = query.getResultatSet();

        try {
            if (rs.next()) {
                this.session.setValeur(rs.getInt(this.session.getAttribut()));
                this.jour.setValeur(rs.getDate(this.jour.getAttribut()));
                this.salle.setValeur(rs.getInt(this.salle.getAttribut()));
                this.prof.setValeur(rs.getInt(this.prof.getAttribut()));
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
        query.setWhereClause("WHERE SESSSION = " + this.session.getValeur());
        QueryBuilderDirector.execute(query);
    }

    @Override
    public void buildQuery() {
        Query query = getQuery();
        query.setTableName(DatabaseObjects.HOR_SURV_EX);
        query.setSelectAll();
    }

    public Integer getSession() {
        return this.session.getValeur();
    }

    public void setSession(Integer session) {
        this.session.setValeur(session);
    }

    public Date getJour() {
        return this.jour.getValeur();
    }

    public void setJour(Date jour) {
        this.jour.setValeur(jour);
    }

    public Integer getSalle() {
        return this.salle.getValeur();
    }

    public void setSalle(Integer salle) {
        this.salle.setValeur(salle);
    }

    public Integer getProf() {
        return this.prof.getValeur();
    }

    public void setProf(Integer prof) {
        this.prof.setValeur(prof);
    }
}