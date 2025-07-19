package dribblesoft.DataRepresntation.DataModel;

import dribblesoft.DataRepresntation.Utility.Field;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.*;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;

import java.sql.*;
import java.util.ArrayList;
import java.util.Objects;

public class HoraireExamenData extends BaseDataModel {
    private final Field<Integer> classe;
    private final Field<Date> jour;
    private final Field<Integer> cours;
    private final Field<Integer> indice;
    private final Field<Integer> prof;
    private final Field<Integer> session;
    private ContrainteClasse ctrCl;
    private int type;
    private boolean selected;

    public HoraireExamenData() throws DatabaseAccessException, TriggerException {
        super();
        this.classe = new Field<>("CLASSE");
        this.jour = new Field<>("JOUR");
        this.cours = new Field<>("COURS");
        this.indice = new Field<>("INDICE");
        this.prof = new Field<>("ENSEIGNANT");
        this.session = new Field<>("SESSSION");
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

            if (this.classe.getValeur() != null) {
                sql.append(this.classe.getAttribut()).append(", ");
                placeholders.append("?, ");
                values.add(this.classe.getValeur());
            }
            if (this.jour.getValeur() != null) {
                sql.append(this.jour.getAttribut()).append(", ");
                placeholders.append("?, ");
                values.add(this.jour.getValeur());
            }
            if (this.cours.getValeur() != null) {
                sql.append(this.cours.getAttribut()).append(", ");
                placeholders.append("?, ");
                values.add(this.cours.getValeur());
            }
            if (this.indice.getValeur() != null) {
                sql.append(this.indice.getAttribut()).append(", ");
                placeholders.append("?, ");
                values.add(this.indice.getValeur());
            }
            if (this.prof.getValeur() != null) {
                sql.append(this.prof.getAttribut()).append(", ");
                placeholders.append("?, ");
                values.add(this.prof.getValeur());
            }
            if (this.session.getValeur() != null) {
                sql.append(this.session.getAttribut()).append(", ");
                placeholders.append("?, ");
                values.add(this.session.getValeur());
            }

            // Supprimer la virgule finale
            if (values.isEmpty()) return;

            sql.setLength(sql.length() - 2);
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

            StringBuilder sql = new StringBuilder("UPDATE " + DatabaseObjects.HORAIRE_EX + " SET ");
            ArrayList<Object> values = new ArrayList<>();

            if (this.classe.isUpdated()) {
                sql.append(this.classe.getAttribut()).append(" = ?, ");
                values.add(this.classe.getValeur());
            }
            if (this.jour.isUpdated()) {
                sql.append(this.jour.getAttribut()).append(" = ?, ");
                values.add(this.jour.getValeur());
            }
            if (this.cours.isUpdated()) {
                sql.append(this.cours.getAttribut()).append(" = ?, ");
                values.add(this.cours.getValeur());
            }
            if (this.indice.isUpdated()) {
                sql.append(this.indice.getAttribut()).append(" = ?, ");
                values.add(this.indice.getValeur());
            }
            if (this.prof.isUpdated()) {
                sql.append(this.prof.getAttribut()).append(" = ?, ");
                values.add(this.prof.getValeur());
            }
            if (this.session.isUpdated()) {
                sql.append(this.session.getAttribut()).append(" = ?, ");
                values.add(this.session.getValeur());
            }

            if (values.isEmpty()) return; // Rien à mettre à jour

            // Supprime la dernière virgule
            sql.setLength(sql.length() - 2);

            sql.append(" WHERE CLASSE = ? AND JOUR = ? AND INDICE = ?");
            values.add(this.classe.getValeur());
            values.add(this.jour.getValeur());
            values.add(this.indice.getValeur());

            statement = connection.prepareStatement(sql.toString());

            // Remplir les valeurs dans le PreparedStatement
            for (int i = 0; i < values.size(); i++) {
                Object val = values.get(i);
                if (val instanceof Integer) {
                    statement.setInt(i + 1, (Integer) val);
                } else if (val instanceof Date) {
                    statement.setDate(i + 1, (Date) val);
                } else {
                    statement.setObject(i + 1, val);
                }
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

        if (this.type == HoraireExamenData.TYPE_CL)
            query.setWhereClause("WHERE CLASSE = " + this.classe.getValeur()
                    + " AND JOUR = " + "'" + this.jour.getValeur() + "'"
                    + " AND INDICE = " + this.indice.getValeur()
                    + " AND SESSSION = " + this.session.getValeur());

        if (this.type == HoraireExamenData.TYPE_PR)
            query.setWhereClause("WHERE ENSEIGNANT = " + this.prof.getValeur()
                    + " AND JOUR = " + "'" + this.jour.getValeur() + "'"
                    + " AND INDICE = " + this.indice.getValeur()
                    + " AND SESSSION = " + this.session.getValeur());

        QueryBuilderDirector.execute(query);

        ResultSet rs = query.getResultatSet();
        try {
            if (rs.next()) {
                this.selected = true;
                this.classe.setValeur(rs.getInt(this.classe.getAttribut()));
                this.jour.setValeur(rs.getDate(this.jour.getAttribut()));
                this.cours.setValeur(rs.getInt(this.cours.getAttribut()));
                this.indice.setValeur(rs.getInt(this.indice.getAttribut()));
                this.prof.setValeur(rs.getInt(this.prof.getAttribut()));
                this.session.setValeur(rs.getInt(this.session.getAttribut()));
            }
        } catch (SQLException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e);
        }

        this.selected = true;
    }

    @Override
    public void delete() throws DatabaseAccessException, TriggerException {
        Query query = getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.DELETE);
        query.setWhereClause("WHERE CLASSE = " + this.classe.getValeur()
                + " AND JOUR = " + this.jour.getValeur()
                + " AND INDICE = " + this.indice.getValeur());

        QueryBuilderDirector.execute(query);
    }

    @Override
    public void buildQuery() {
        Query query = getQuery();
        query.setTableName("HORAIRE_EXAMEN");
        query.setSelectAll();
    }

    public static void deleteAll() throws DatabaseAccessException, TriggerException {
        Query query = new Query();
        query.setTableName("HORAIRE_EXAMEN");
        query.setQueryType(QueryTypes.DELETE);
        query.setWhereClause("");

        QueryBuilderDirector.execute(query);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;

        if (o == null || this.getClass() != o.getClass())
            return false;

        HoraireExamenData that = (HoraireExamenData) o;

        if (this.ctrCl != null && that.ctrCl != null) {
            return Objects.equals(this.ctrCl.getId(), that.ctrCl.getId());
        }

        if (this.ctrCl == null && that.ctrCl == null) {
            return this.cours.getValeur().equals(that.cours.getValeur());
        }

        return false;
    }

    @Override
    public int hashCode() {
        return Objects.hash(ctrCl != null ? ctrCl.getId() : this.cours.getValeur());
    }

    public int getClasse() {
        return this.classe.getValeur();
    }

    public void setClasse(int classe) {
        this.classe.setValeur(classe);
    }

    public Date getJour() {
        return this.jour.getValeur();
    }

    public void setJour(Date jour) {
        this.jour.setValeur(jour);
    }

    public int getCours() {
        if(this.cours.getValeur() == null)
            return 0;
        return this.cours.getValeur();
    }

    public void setCours(int cours) {
        this.cours.setValeur(cours);
        try {
            this.ctrCl = (ContrainteClasse) FlyWeight.getFlyWeight(FlyWeight.TRONC_COMMUN).get(cours);
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }

    public int getindice() {
        return this.indice.getValeur();
    }

    public void setIndice(int indice) {
        this.indice.setValeur(indice);
    }

    public int getProf() {
        return this.prof.getValeur();
    }

    public void setProf(int prof) {
        this.prof.setValeur(prof);
    }

    public int getSession() {
        return this.session.getValeur();
    }

    public void setSession(int session) {
        this.session.setValeur(session);
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public boolean getSelected() {
        return this.selected;
    }

    public static final int TYPE_CL = 1;
    public static final int TYPE_PR = 2;
}