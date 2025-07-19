package dribblesoft.DataRepresntation.DataModel;


import dribblesoft.DataRepresntation.Utility.Field;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.*;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class StructHorExAssigner extends BaseDataModel {
    private final Field<Integer> classe;
    private final Field<Integer> struct;
    private final Field<Integer> session;
    private boolean inserted;
    private static ArrayList<StructHorExAssigner> assignerList1;
    private static ArrayList<StructHorExAssigner> assignerList2;

    public StructHorExAssigner() throws DatabaseAccessException, TriggerException {
        this.classe = new Field<>("CLASSE");
        this.struct = new Field<>("OSSATURE");
        this.session = new Field<>("SESSSION");
    }

    public StructHorExAssigner(int cl, int session) throws DatabaseAccessException, TriggerException {
        this.classe = new Field<>("CLASSE", cl);
        this.struct = new Field<>("OSSATURE");
        this.session = new Field<>("SESSSION", session);

        Query query = this.getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.SELECT);
        query.setWhereClause("WHERE CLASSE = " + this.classe.getValeur() + " AND SESSSION = " + session);

        QueryBuilderDirector.execute(query);

        ResultSet rs = query.getResultatSet();
        try {
            if (rs.next()) {
                this.struct.setValeur(rs.getInt(this.struct.getAttribut()));
            }
        } catch (SQLException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e);
        }
    }

    @Override
    public void insert() throws DatabaseAccessException, TriggerException {
        Query query = this.getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.INSERT);

        if (this.classe.getValeur() != null) {
            query.putData(new Data<>(this.classe.getAttribut(), this.classe.getValeur()));
        }
        if (this.struct.getValeur() != null) {
            query.putData(new Data<>(this.struct.getAttribut(), this.struct.getValeur()));
        }
        if (this.session.getValeur() != null) {
            query.putData(new Data<>(this.session.getAttribut(), this.session.getValeur()));
        }

        QueryBuilderDirector.execute(query);
        this.inserted = true;
    }

    @Override
    public void update() throws DatabaseAccessException, TriggerException {
        // Méthode vide conservée comme dans la version décompilée.
    }

    @Override
    public void select() throws DatabaseAccessException, TriggerException {
        Query query = this.getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.SELECT);
        query.setWhereClause("WHERE CLASSE = " + this.classe.getValeur() + " AND SESSSION = " + this.session.getValeur());

        QueryBuilderDirector.execute(query);
        ResultSet rs = query.getResultatSet();
        try {
            if (rs.next()) {
                this.struct.setValeur(rs.getInt(this.struct.getAttribut()));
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
        query.setWhereClause("WHERE sesssion = " + this.session.getValeur());

        QueryBuilderDirector.execute(query);
    }

    @Override
    public void buildQuery() {
        this.getQuery().setTableName(DatabaseObjects.ASSIGN_OSS_HOR_EX);
        this.getQuery().setSelectAll();
    }

    public Integer getClasse() {
        return this.classe.getValeur();
    }

    public void setClasse(Integer classe) {
        this.classe.setValeur(classe);
    }

    public Integer getStruct() {
        return this.struct.getValeur();
    }

    public void setStruct(Integer struct) {
        this.struct.setValeur(struct);
    }

    public Integer getSession() {
        return this.session.getValeur();
    }

    public void setSession(Integer session) {
        this.session.setValeur(session);
    }

    public boolean isInserted() {
        return this.inserted;
    }

    public static ArrayList<StructHorExAssigner> getAssignerList(int session) {
        if (session == 1) {
            if (assignerList1 == null) {
                assignerList1 = new ArrayList<>();
            }
            return assignerList1;
        } else {
            if (assignerList2 == null) {
                assignerList2 = new ArrayList<>();
            }
            return assignerList2;
        }
    }

    public static void deleteAll(int session) throws DatabaseAccessException, TriggerException {
        Query query = new Query();
        query.setTableName(DatabaseObjects.ASSIGN_OSS_HOR_EX);
        query.eraseData();
        query.setQueryType(QueryTypes.DELETE);
        query.setWhereClause("WHERE sesssion = " + session);

        QueryBuilderDirector.execute(query);
    }
}