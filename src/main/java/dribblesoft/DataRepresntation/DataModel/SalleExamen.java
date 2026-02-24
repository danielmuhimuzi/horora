package dribblesoft.DataRepresntation.DataModel;

import dribblesoft.DataRepresntation.Utility.Field;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.*;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;

import java.sql.ResultSet;
import java.sql.SQLException;

public class SalleExamen extends BaseDataModel {

    private final Field<String> nom;
    private final Field<String> abrege;
    private final Field<Integer> classe;
    private final Field<Integer> nbrPlacesParBanc;
    private final Field<Integer> nbrBancsParRangee;
    private final Field<Integer> nbrRangees;
    private final Field<Integer> nbrSurveillants;

    public SalleExamen() throws DatabaseAccessException, TriggerException {
        super();
        nom = new Field<>("NOM");
        abrege = new Field<>("ABREVIATION");
        classe = new Field<>("CLASSE", 0);
        nbrPlacesParBanc = new Field<>("NBR_PLACES_PAR_BANC");
        nbrBancsParRangee = new Field<>("NBR_BANCS_PAR_RANGEE");
        nbrRangees = new Field<>("NBR_RANGEES");
        nbrSurveillants = new Field<>("NBR_SURVEILLANTS");
    }

    public SalleExamen(int id) throws DatabaseAccessException, TriggerException {
        super(id);
        nom = new Field<>("NOM");
        abrege = new Field<>("ABREVIATION");
        classe = new Field<>("CLASSE");
        nbrPlacesParBanc = new Field<>("NBR_PLACES_PAR_BANC");
        nbrBancsParRangee = new Field<>("NBR_BANCS_PAR_RANGEE");
        nbrRangees = new Field<>("NBR_RANGEES");
        nbrSurveillants = new Field<>("NBR_SURVEILLANTS");
        select();
    }

    @Override
    public void insert() throws DatabaseAccessException, TriggerException {
        Query query = getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.INSERT);

        if (nom.getValeur() != null)
            query.putData(new Data<>(nom.getAttribut(), nom.getValeur()));
        if (abrege.getValeur() != null)
            query.putData(new Data<>(abrege.getAttribut(), abrege.getValeur()));
        if (classe.getValeur() != null && !classe.getValeur().equals(0))
            query.putData(new Data<>(classe.getAttribut(), classe.getValeur()));
        if (nbrPlacesParBanc.getValeur() != null)
            query.putData(new Data<>(nbrPlacesParBanc.getAttribut(), nbrPlacesParBanc.getValeur()));
        if (nbrBancsParRangee.getValeur() != null)
            query.putData(new Data<>(nbrBancsParRangee.getAttribut(), nbrBancsParRangee.getValeur()));
        if (nbrRangees.getValeur() != null)
            query.putData(new Data<>(nbrRangees.getAttribut(), nbrRangees.getValeur()));
        if (nbrSurveillants.getValeur() != null)
            query.putData(new Data<>(nbrSurveillants.getAttribut(), nbrSurveillants.getValeur()));

        QueryBuilderDirector.execute(query);
    }

    @Override
    public void update() throws DatabaseAccessException, TriggerException {
        Query query = getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.UPDATE);

        if (nom.isUpdated())
            query.putData(new Data<>(nom.getAttribut(), nom.getValeur()));
        if (abrege.isUpdated())
            query.putData(new Data<>(abrege.getAttribut(), abrege.getValeur()));
        if (classe.isUpdated() && !classe.getValeur().equals(0))
            query.putData(new Data<>(classe.getAttribut(), classe.getValeur()));
        if (nbrPlacesParBanc.isUpdated())
            query.putData(new Data<>(nbrPlacesParBanc.getAttribut(), nbrPlacesParBanc.getValeur()));
        if (nbrBancsParRangee.isUpdated())
            query.putData(new Data<>(nbrBancsParRangee.getAttribut(), nbrBancsParRangee.getValeur()));
        if (nbrRangees.isUpdated())
            query.putData(new Data<>(nbrRangees.getAttribut(), nbrRangees.getValeur()));
        if (nbrSurveillants.isUpdated())
            query.putData(new Data<>(nbrSurveillants.getAttribut(), nbrSurveillants.getValeur()));

        query.setWhereClause("WHERE ID = " + getId());
        QueryBuilderDirector.execute(query);
    }

    @Override
    public void select() throws DatabaseAccessException, TriggerException {
        Query query = getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.SELECT);
        query.setWhereClause("WHERE ID = " + getId());

        QueryBuilderDirector.execute(query);

        try (ResultSet rs = query.getResultatSet()) {
            if (rs.next()) {
                nom.setValeur(rs.getString(nom.getAttribut()));
                abrege.setValeur(rs.getString(abrege.getAttribut()));
                classe.setValeur(rs.getInt(classe.getAttribut()));
                nbrPlacesParBanc.setValeur(rs.getInt(nbrPlacesParBanc.getAttribut()));
                nbrBancsParRangee.setValeur(rs.getInt(nbrBancsParRangee.getAttribut()));
                nbrRangees.setValeur(rs.getInt(nbrRangees.getAttribut()));
                nbrSurveillants.setValeur(rs.getInt(nbrSurveillants.getAttribut()));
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
        getQuery().setTableName(DatabaseObjects.SALLE_EXAMEN);
        getQuery().setSelectAll();
    }

    // Getters et setters

    public String getNom() {
        return nom.getValeur();
    }

    public void setNom(String nom) {
        this.nom.setValeur(nom);
    }

    public String getAbrege() {
        return abrege.getValeur();
    }

    public void setAbrege(String abrege) {
        this.abrege.setValeur(abrege);
    }

    public Integer getClasse() {
        return classe.getValeur();
    }

    public void setClasse(Integer classe) {
        this.classe.setValeur(classe);
    }

    public Integer getNbrPlacesParBanc() {
        return nbrPlacesParBanc.getValeur();
    }

    public void setNbrPlacesParBanc(Integer value) {
        this.nbrPlacesParBanc.setValeur(value);
    }

    public Integer getNbrBancsParRangee() {
        return nbrBancsParRangee.getValeur();
    }

    public void setNbrBancsParRangee(Integer value) {
        this.nbrBancsParRangee.setValeur(value);
    }

    public Integer getNbrRangees() {
        return nbrRangees.getValeur();
    }

    public void setNbrRangees(Integer value) {
        this.nbrRangees.setValeur(value);
    }

    public Integer getNbrSurveillants() {
        return nbrSurveillants.getValeur();
    }

    public void setNbrSurveillants(Integer value) {
        this.nbrSurveillants.setValeur(value);
    }
}