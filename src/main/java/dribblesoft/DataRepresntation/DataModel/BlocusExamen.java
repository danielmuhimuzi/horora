package dribblesoft.DataRepresntation.DataModel;

import dribblesoft.DataRepresntation.Utility.Field;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.HororaConnection;

import java.sql.*;
import java.util.ArrayList;

public class BlocusExamen extends BaseDataModel {
    private final Field<Date> jour;
    private final Field<Integer> ossature;
    private final Field<Integer> session;
    private ArrayList<BlocusExamen> selectResult;

    public BlocusExamen() throws DatabaseAccessException, TriggerException {
        super();
        this.jour = new Field<>("JOUR");
        this.ossature = new Field<>("OSSATURE");
        this.session = new Field<>("SESSSION");
        this.selectResult = new ArrayList<>();
    }

    @Override
    public void insert() throws DatabaseAccessException, TriggerException {
        String sql = "INSERT INTO BLOCUS_EXAMENS (JOUR, OSSATURE, SESSSION) VALUES (?, ?, ?)";

        try (Connection connection = HororaConnection.getConnectionInstance().getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setDate(1, jour.getValeur());
            stmt.setInt(2, ossature.getValeur());
            stmt.setInt(3, session.getValeur());

            stmt.executeUpdate();

        } catch (SQLException e) {
            DatabaseAccessException dae = new DatabaseAccessException();
            dae.setSource((SQLException) e);
            throw dae;
        }
    }

    @Override
    public void update() throws DatabaseAccessException, TriggerException {
        // Méthode vide volontairement
    }

    @Override
    public void select() throws DatabaseAccessException, TriggerException {
        String sql = "SELECT * FROM BLOCUS_EXAMENS WHERE SESSSION = ? AND OSSATURE = ?";

        try (Connection connection = HororaConnection.getConnectionInstance().getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setInt(1, session.getValeur());
            stmt.setInt(2, ossature.getValeur());

            ResultSet rs = stmt.executeQuery();
            this.selectResult = new ArrayList<>();

            while (rs.next()) {
                BlocusExamen bc = new BlocusExamen();
                bc.setJour(rs.getDate(jour.getAttribut()));
                bc.setOssature(rs.getInt(ossature.getAttribut()));
                bc.setSession(rs.getInt(session.getAttribut()));
                this.selectResult.add(bc);
            }

        } catch (SQLException e) {
            DatabaseAccessException dae = new DatabaseAccessException();
            dae.setSource((SQLException) e);
            throw dae;
        }
    }

    @Override
    public void delete() throws DatabaseAccessException, TriggerException {
        String sql = "DELETE FROM BLOCUS_EXAMENS WHERE JOUR = ? AND OSSATURE = ? AND SESSSION = ?";

        try (Connection connection = HororaConnection.getConnectionInstance().getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setDate(1, jour.getValeur());
            stmt.setInt(2, ossature.getValeur());
            stmt.setInt(3, session.getValeur());

            stmt.executeUpdate();

        } catch (SQLException e) {
            DatabaseAccessException dae = new DatabaseAccessException();
            dae.setSource((SQLException) e);
            throw dae;
        }
    }

    @Override
    public void buildQuery() {
        this.getQuery().setTableName("BLOCUS_EXAMENS");
        this.getQuery().setSelectAll();
    }

    public ArrayList<BlocusExamen> getSelectResult() {
        return this.selectResult;
    }

    public Date getJour() {
        return this.jour.getValeur();
    }

    public void setJour(Date jour) {
        this.jour.setValeur(jour);
    }

    public Integer getOssature() {
        return this.ossature.getValeur();
    }

    public void setOssature(Integer ossature) {
        this.ossature.setValeur(ossature);
    }

    public Integer getSession() {
        return this.session.getValeur();
    }

    public void setSession(Integer session) {
        this.session.setValeur(session);
    }
}