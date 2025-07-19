package dribblesoft.DataRepresntation.DataModel;


import dribblesoft.DataRepresntation.Utility.Field;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.DatabaseObjects;
import dribblesoft.DatabaseAccess.RootAccess.HororaConnection;

import java.sql.*;
import java.util.ArrayList;

public class StructHorEx extends BaseDataModel {
    private final Field<Integer> session;
    private final Field<Date> debut;
    private final Field<Date> fin;
    private final Field<Integer> nbrExParJour;
    private final Field<Boolean> prof;
    private final Field<Boolean> saturday;

    public StructHorEx() throws DatabaseAccessException, TriggerException {
        // TODO Auto-generated constructor stub
        this.session = new Field<>("SESSSION");
        this.debut = new Field<>("DEBUT");
        this.fin = new Field<>("FIN");
        this.nbrExParJour = new Field<>("NBR_MAX_EX_PAR_JR");
        this.prof = new Field<>("PROF", false);
        this.saturday = new Field<>("SATURDAY", true);
    }

    public StructHorEx(int id) throws DatabaseAccessException, TriggerException {
        super(id);
        // TODO Auto-generated constructor stub
        this.session = new Field<>("SESSSION");
        this.debut = new Field<>("DEBUT");
        this.fin = new Field<>("FIN");
        this.nbrExParJour = new Field<>("NBR_MAX_EX_PAR_JR");
        this.prof = new Field<>("PROF", false);
        this.saturday = new Field<>("SATURDAY", true);

        this.select();
    }

    @Override
    public void insert() throws DatabaseAccessException, TriggerException {
        System.out.println("INSERTION DU STRUCT_HOR_EXAMEN : sess, prof, saturday " +  session.getValeur() + prof.getValeur() + saturday.getValeur());
        String sql = "INSERT INTO " + DatabaseObjects.STRUCT_HOR_EXAMEN +
                " (SESSSION, PROF, SATURDAY) VALUES (?, ?, ?)";

        try (Connection connection = HororaConnection.getConnectionInstance().getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, session.getValeur());
            stmt.setBoolean(2, prof.getValeur());
            stmt.setBoolean(3, saturday.getValeur());

            stmt.executeUpdate();
        } catch (SQLException e) {
            DatabaseAccessException dae = new DatabaseAccessException();
            dae.setSource( e);
            throw dae;
        }
    }

    @Override
    public void select() throws DatabaseAccessException, TriggerException {
        String sql = "SELECT * FROM " + DatabaseObjects.STRUCT_HOR_EXAMEN + " WHERE ID = ?";

        try (Connection connection = HororaConnection.getConnectionInstance().getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setInt(1, this.getId());
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                this.session.setValeur(rs.getInt(session.getAttribut()));
                this.debut.setValeur(rs.getDate(debut.getAttribut()));
                this.fin.setValeur(rs.getDate(fin.getAttribut()));
                this.nbrExParJour.setValeur(rs.getInt(nbrExParJour.getAttribut()));
                this.prof.setValeur(rs.getBoolean(prof.getAttribut()));
                this.saturday.setValeur(rs.getBoolean(saturday.getAttribut()));
            }

        } catch (SQLException e) {
            DatabaseAccessException dae = new DatabaseAccessException();
            dae.setSource(e);
            throw dae;
        }
    }

    @Override
    public void update() throws DatabaseAccessException, TriggerException {
        Connection connection = null;
        PreparedStatement statement = null;

        try {
            connection = HororaConnection.getConnectionInstance().getConnection();

            StringBuilder sql = new StringBuilder("UPDATE ");
            sql.append(DatabaseObjects.STRUCT_HOR_EXAMEN).append(" SET ");
            ArrayList<Object> values = new ArrayList<>();

            if (session.isUpdated()) {
                sql.append(session.getAttribut()).append(" = ?, ");
                values.add(session.getValeur());
            }
            if (debut.isUpdated()) {
                sql.append(debut.getAttribut()).append(" = ?, ");
                values.add(debut.getValeur());
            }
            if (fin.isUpdated()) {
                sql.append(fin.getAttribut()).append(" = ?, ");
                values.add(fin.getValeur());
            }
            if (nbrExParJour.isUpdated()) {
                sql.append(nbrExParJour.getAttribut()).append(" = ?, ");
                values.add(nbrExParJour.getValeur());
            }
            if (prof.isUpdated()) {
                sql.append(prof.getAttribut()).append(" = ?, ");
                values.add(prof.getValeur());
            }
            if (saturday.isUpdated()) {
                sql.append(saturday.getAttribut()).append(" = ?, ");
                values.add(saturday.getValeur());
            }

            if (values.isEmpty()) return;

            sql.setLength(sql.length() - 2); // supprimer ", " final
            sql.append(" WHERE ID = ?");
            values.add(getId());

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
        }
    }


    @Override
    public void delete() throws DatabaseAccessException, TriggerException {
        String sql = "DELETE FROM " + DatabaseObjects.STRUCT_HOR_EXAMEN + " WHERE ID = ?";

        try (Connection connection = HororaConnection.getConnectionInstance().getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setInt(1, this.getId());
            stmt.executeUpdate();

        } catch (SQLException e) {
            DatabaseAccessException dae = new DatabaseAccessException();
            dae.setSource((SQLException) e);
            throw dae;
        }
    }

    @Override
    public void buildQuery() {
        // non utilisé avec PreparedStatement, mais nécessaire si hérité
        this.getQuery().setTableName(DatabaseObjects.STRUCT_HOR_EXAMEN);
        this.getQuery().setSelectAll();
    }

    public Integer getSession() {
        return session.getValeur();
    }

    public void setSession(Integer session) {
        this.session.setValeur(session);
    }

    public Date getDebut() {
        return debut.getValeur();
    }

    public void setDebut(Date debut) {
        this.debut.setValeur(debut);
    }

    public Date getFin() {
        return fin.getValeur();
    }

    public void setFin(Date fin) {
        this.fin.setValeur(fin);
    }

    public Integer getNbrExParJour() {
        return nbrExParJour.getValeur();
    }

    public void setNbrExParJour(Integer nbrExParJour) {
        this.nbrExParJour.setValeur(nbrExParJour);
    }

    public boolean getProf() {
        return prof.getValeur();
    }

    public void setProf(boolean prof) {
        this.prof.setValeur(prof);
    }

    public boolean getSaturday() {
        return saturday.getValeur();
    }

    public void setSaturday(boolean saturday) {
        this.saturday.setValeur(saturday);
    }
}
