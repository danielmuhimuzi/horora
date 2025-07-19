package dribblesoft.DataRepresntation.DataModel;

import dribblesoft.DataRepresntation.Utility.Field;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.Data;
import dribblesoft.DatabaseAccess.RootAccess.DatabaseObjects;
import dribblesoft.DatabaseAccess.RootAccess.Query;
import dribblesoft.DatabaseAccess.RootAccess.QueryBuilderDirector;
import dribblesoft.DatabaseAccess.RootAccess.QueryTypes;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Objects;

public class SalleExamenData extends BaseDataModel {

    private final Field<Integer> eleve;
    private final Field<Integer> salle;
    private final Field<Integer> numRangee;
    private final Field<Integer> numBanc;
    private final Field<Integer> numPlace;

    private int classe;
    private int numero;

    public SalleExamenData() throws DatabaseAccessException, TriggerException {
        super();
        this.eleve = new Field<>("ELEVE", 0);
        this.salle = new Field<>("SALLE", 0);
        this.numRangee = new Field<>("NUMERO_RANGE", 0);
        this.numBanc = new Field<>("NUMERO_BANC", 0);
        this.numPlace = new Field<>("NUMERO_PLACE", 0);
    }

    public SalleExamenData(int eleve) throws DatabaseAccessException, TriggerException {
        super();
        this.eleve = new Field<>("ELEVE", eleve);
        this.salle = new Field<>("SALLE");
        this.numRangee = new Field<>("NUMERO_RANGE");
        this.numBanc = new Field<>("NUMERO_BANC");
        this.numPlace = new Field<>("NUMERO_PLACE");
        this.select();
    }

    @Override
    public void insert() throws DatabaseAccessException, TriggerException {
        Query query = this.getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.INSERT);

        if (eleve.getValeur() != null)
            query.putData(new Data<>(eleve.getAttribut(), eleve.getValeur()));
        if (salle.getValeur() != null)
            query.putData(new Data<>(salle.getAttribut(), salle.getValeur()));
        if (numRangee.getValeur() != null)
            query.putData(new Data<>(numRangee.getAttribut(), numRangee.getValeur()));
        if (numBanc.getValeur() != null)
            query.putData(new Data<>(numBanc.getAttribut(), numBanc.getValeur()));
        if (numPlace.getValeur() != null)
            query.putData(new Data<>(numPlace.getAttribut(), numPlace.getValeur()));

        QueryBuilderDirector.execute(query);
    }

    @Override
    public void update() throws DatabaseAccessException, TriggerException {
        // Pas nécessaire pour cette classe pour l'instant.
    }

    @Override
    public void select() throws DatabaseAccessException, TriggerException {
        Query query = getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.SELECT);
        query.setWhereClause("WHERE ELEVE = " + eleve.getValeur());

        QueryBuilderDirector.execute(query);

        try (ResultSet rs = query.getResultatSet()) {
            if (rs.next()) {
                eleve.setValeur(rs.getInt(eleve.getAttribut()));
                salle.setValeur(rs.getInt(salle.getAttribut()));
                numRangee.setValeur(rs.getInt(numRangee.getAttribut()));
                numBanc.setValeur(rs.getInt(numBanc.getAttribut()));
                numPlace.setValeur(rs.getInt(numPlace.getAttribut()));
            }
        } catch (SQLException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e);
        }
    }

    @Override
    public void delete() throws DatabaseAccessException, TriggerException {
        // Pas nécessaire pour cette classe pour l'instant.
    }

    public static void deleteAll() throws DatabaseAccessException, TriggerException {
        Query query = new Query();
        query.setTableName(DatabaseObjects.ASSIGN_SALLE_EX);
        query.eraseData();
        query.setQueryType(QueryTypes.DELETE);
        query.setWhereClause("");
        QueryBuilderDirector.execute(query);
    }

    @Override
    public void buildQuery() {
        getQuery().setTableName(DatabaseObjects.ASSIGN_SALLE_EX);
        getQuery().setSelectAll();
    }

    // Getters et setters

    public int getEleve() {
        return eleve.getValeur();
    }

    public void setEleve(int eleve) {
        this.eleve.setValeur(eleve);
    }

    public int getSalle() {
        return salle.getValeur();
    }

    public void setSalle(int salle) {
        this.salle.setValeur(salle);
    }

    public int getNumRangee() {
        return numRangee.getValeur();
    }

    public void setNumRangee(int numRangee) {
        this.numRangee.setValeur(numRangee);
    }

    public int getNumBanc() {
        return numBanc.getValeur();
    }

    public void setNumBanc(int numBanc) {
        this.numBanc.setValeur(numBanc);
    }

    public int getNumPlace() {
        return numPlace.getValeur();
    }

    public void setNumPlace(int numPlace) {
        this.numPlace.setValeur(numPlace);
    }

    public int getClasse() {
        return classe;
    }

    public void setClasse(int classe) {
        this.classe = classe;
    }

    public Integer getNumero() {
        return numero;
    }

    public void setNumero(Integer numero) {
        this.numero = numero;
    }

    @Override
    public boolean equals(Object comp) {
        if (this == comp) return true;
        if (comp == null || comp.getClass() != this.getClass()) return false;

        SalleExamenData data = (SalleExamenData) comp;
        return this.eleve.equals(data.eleve)
                && this.salle.equals(data.salle)
                && this.numRangee.equals(data.numRangee)
                && this.numBanc.equals(data.numBanc)
                && this.numPlace.equals(data.numPlace);
    }

    @Override
    public int hashCode() {
        return Objects.hash(eleve, salle, numRangee, numBanc, numPlace);
    }
}