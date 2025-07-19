/*
 * Decompiled with CFR 0.152.
 */
package dribblesoft.DataRepresntation.Horaire_Cours;


import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.Utility.Field;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.DatabaseObjects;
import dribblesoft.DatabaseAccess.RootAccess.Query;
import dribblesoft.DatabaseAccess.RootAccess.QueryBuilderDirector;
import dribblesoft.DatabaseAccess.RootAccess.QueryTypes;
import dribblesoft.DatabaseAccess.RootAccess.Data;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;

import java.sql.ResultSet;
import java.sql.SQLException;

public class StructHoraireCours extends BaseDataModel {

    public StructHoraireCours() throws DatabaseAccessException, TriggerException {
        super();
        // TODO Auto-generated constructor stub
        nbrHAvp = new Field<Integer>("NBR_H_AVP", 0);
        nbrHApp = new Field<Integer>("NBR_H_APP", 0);
        nbrHSupp = new Field<Integer>("NBR_H_SUPP", 0);
        lundi = new Field<Integer>("LUNDI", 0);
        mardi = new Field<Integer>("MARDI", 0);
        mercredi = new Field<Integer>("MERCREDI", 0);
        jeudi = new Field<Integer>("JEUDI", 0);
        vendredi = new Field<Integer>("VENDREDI", 0);
        samedi = new Field<Integer>("SAMEDI", 0);
        prof = new Field<Boolean>("PROF", false);

        this.selected = false;
    }

    public StructHoraireCours(int id) throws DatabaseAccessException, TriggerException {
        super(id);
        // TODO Auto-generated constructor stub
        nbrHAvp = new Field<Integer>("NBR_H_AVP", 0);
        nbrHApp = new Field<Integer>("NBR_H_APP", 0);
        nbrHSupp = new Field<Integer>("NBR_H_SUPP", 0);
        lundi = new Field<Integer>("LUNDI", 0);
        mardi = new Field<Integer>("MARDI", 0);
        mercredi = new Field<Integer>("MERCREDI", 0);
        jeudi = new Field<Integer>("JEUDI", 0);
        vendredi = new Field<Integer>("VENDREDI", 0);
        samedi = new Field<Integer>("SAMEDI", 0);
        prof = new Field<Boolean>("PROF", null);

        select();
        this.selected = true;
    }

    @Override
    public void insert() throws DatabaseAccessException, TriggerException {
        // TODO Auto-generated method stub
        Query query = getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.INSERT);

        query.putData(new Data<Integer>(nbrHAvp.getAttribut(), nbrHAvp.getValeur()));
        query.putData(new Data<Integer>(nbrHApp.getAttribut(), nbrHApp.getValeur()));
        query.putData(new Data<Integer>(nbrHSupp.getAttribut(), nbrHSupp.getValeur()));
        query.putData(new Data<Integer>(lundi.getAttribut(), lundi.getValeur()));
        query.putData(new Data<Integer>(mardi.getAttribut(), mardi.getValeur()));
        query.putData(new Data<Integer>(mercredi.getAttribut(), mercredi.getValeur()));
        query.putData(new Data<Integer>(jeudi.getAttribut(), jeudi.getValeur()));
        query.putData(new Data<Integer>(vendredi.getAttribut(), vendredi.getValeur()));
        query.putData(new Data<Integer>(samedi.getAttribut(), samedi.getValeur()));
        query.putData(new Data<Boolean>(prof.getAttribut(), prof.getValeur()));

        QueryBuilderDirector.execute(query);
    }

    @Override
    public void update() throws DatabaseAccessException, TriggerException {
        // TODO Auto-generated method stub
        Query query = getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.UPDATE);
        query.setWhereClause("WHERE ID = " + getId());

        if(nbrHAvp.isUpdated())
            query.putData(new Data<Integer>(nbrHAvp.getAttribut(), nbrHAvp.getValeur()));
        if(nbrHApp.isUpdated())
            query.putData(new Data<Integer>(nbrHApp.getAttribut(), nbrHApp.getValeur()));
        if(nbrHSupp.isUpdated())
            query.putData(new Data<Integer>(nbrHSupp.getAttribut(), nbrHSupp.getValeur()));
        if(lundi.isUpdated())
            query.putData(new Data<Integer>(lundi.getAttribut(), lundi.getValeur()));
        if(mardi.isUpdated())
            query.putData(new Data<Integer>(mardi.getAttribut(), mardi.getValeur()));
        if(mercredi.isUpdated())
            query.putData(new Data<Integer>(mercredi.getAttribut(), mercredi.getValeur()));
        if(jeudi.isUpdated())
            query.putData(new Data<Integer>(jeudi.getAttribut(), jeudi.getValeur()));
        if(vendredi.isUpdated())
            query.putData(new Data<Integer>(vendredi.getAttribut(), vendredi.getValeur()));
        if(samedi.isUpdated())
            query.putData(new Data<Integer>(samedi.getAttribut(), samedi.getValeur()));
        if(prof.isUpdated())
            query.putData(new Data<Boolean>(prof.getAttribut(), prof.getValeur()));

        QueryBuilderDirector.execute(query);
    }

    @Override
    public void select() throws DatabaseAccessException, TriggerException {
        // TODO Auto-generated method stub
        Query query = getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.SELECT);
        query.setWhereClause("WHERE ID = " + getId());

        QueryBuilderDirector.execute(query);

        ResultSet rs = query.getResultatSet();

        try {
            if(rs.next()) {
                nbrHAvp.setValeur(rs.getInt(nbrHAvp.getAttribut()));
                nbrHApp.setValeur(rs.getInt(nbrHApp.getAttribut()));
                nbrHSupp.setValeur(rs.getInt(nbrHSupp.getAttribut()));
                lundi.setValeur(rs.getInt(lundi.getAttribut()));
                mardi.setValeur(rs.getInt(mardi.getAttribut()));
                mercredi.setValeur(rs.getInt(mercredi.getAttribut()));
                jeudi.setValeur(rs.getInt(jeudi.getAttribut()));
                vendredi.setValeur(rs.getInt(vendredi.getAttribut()));
                samedi.setValeur(rs.getInt(samedi.getAttribut()));
                prof.setValeur(rs.getBoolean(prof.getAttribut()));
            }
        } catch (SQLException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e);
        }
    }

    @Override
    public void delete() throws DatabaseAccessException, TriggerException {
        // TODO Auto-generated method stub
        Query query = getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.DELETE);
        query.setWhereClause("WHERE ID = " + getId());

        QueryBuilderDirector.execute(query);
    }

    @Override
    public void buildQuery() {
        // TODO Auto-generated method stub
        getQuery().setTableName(DatabaseObjects.STRUCT_HOR_COURS);
        getQuery().setSelectAll();
    }

    public Field<Integer> getNbrHAvp() {
        return nbrHAvp;
    }

    public void setNbrHAvp(Integer nbrHAvp) {
        this.nbrHAvp.setValeur(nbrHAvp);
    }

    public Field<Integer> getNbrHApp() {
        return nbrHApp;
    }

    public void setNbrHApp(Integer nbrHApp) {
        this.nbrHApp.setValeur(nbrHApp);
    }

    public Field<Integer> getNbrHSupp() {
        return nbrHSupp;
    }

    public void setNbrHSupp(Integer nbrHSupp) {
        this.nbrHSupp.setValeur(nbrHSupp);
    }

    public Field<Integer> getLundi() {
        return lundi;
    }

    public void setLundi(Integer lundi) {
        this.lundi.setValeur(lundi);
    }

    public Field<Integer> getMardi() {
        return mardi;
    }

    public void setMardi(Integer mardi) {
        this.mardi.setValeur(mardi);
    }

    public Field<Integer> getMercredi() {
        return mercredi;
    }

    public void setMercredi(Integer mercredi) {
        this.mercredi.setValeur(mercredi);
    }

    public Field<Integer> getJeudi() {
        return jeudi;
    }

    public void setJeudi(Integer jeudi) {
        this.jeudi.setValeur(jeudi);
    }

    public Field<Integer> getVendredi() {
        return vendredi;
    }

    public void setVendredi(Integer vendredi) {
        this.vendredi.setValeur(vendredi);
    }

    public Field<Integer> getSamedi() {
        return samedi;
    }

    public void setSamedi(Integer samedi) {
        this.samedi.setValeur(samedi);
    }

    public Field<Boolean> getProf() {
        return prof;
    }

    public void setProf(boolean prof) {
        this.prof.setValeur(prof);
    }

    public void setSamedi(boolean prof) {
        this.prof.setValeur(prof);
    }

    public boolean isSamediDisponible() {
        return this.samedi.getValeur() != null && this.samedi.getValeur() > 0;
    }

    public boolean isSelected() {
        return selected;
    }

    private final Field<Integer> nbrHAvp;
    private final Field<Integer> nbrHApp;
    private final Field<Integer> nbrHSupp;
    private final Field<Integer> lundi;
    private final Field<Integer> mardi;
    private final Field<Integer> mercredi;
    private final Field<Integer> jeudi;
    private final Field<Integer> vendredi;
    private final Field<Integer> samedi;
    private final Field<Boolean> prof;
    private final boolean selected;
}