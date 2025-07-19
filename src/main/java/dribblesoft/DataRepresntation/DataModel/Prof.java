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
import java.util.ArrayList;

public class Prof extends BaseDataModel {

    private final Field<String> nom;
    private final Field<String> postNom;
    private final Field<String> prenom;
    private final Field<String> domaine;

    private ArrayList<Integer> listeCours;

    private static ArrayList<Integer> listeProfs;

    public Prof() throws DatabaseAccessException, TriggerException {
        super();
        nom = new Field<>("NOM");
        postNom = new Field<>("POST_NOM");
        prenom = new Field<>("PRENOM");
        domaine = new Field<>("DOMAINE_PRINCIPAL");
    }

    public Prof(int id) throws DatabaseAccessException, TriggerException {
        super(id);
        nom = new Field<>("NOM");
        postNom = new Field<>("POST_NOM");
        prenom = new Field<>("PRENOM");
        domaine = new Field<>("DOMAINE_PRINCIPAL");

        select();
    }

    @Override
    public void insert() throws DatabaseAccessException, TriggerException {
        Query query = getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.INSERT);

        if (nom.getValeur() != null)
            query.putData(new Data<>(nom.getAttribut(), nom.getValeur()));
        if (postNom.getValeur() != null)
            query.putData(new Data<>(postNom.getAttribut(), postNom.getValeur()));
        if (prenom.getValeur() != null)
            query.putData(new Data<>(prenom.getAttribut(), prenom.getValeur()));
        if (domaine.getValeur() != null)
            query.putData(new Data<>(domaine.getAttribut(), domaine.getValeur()));

        QueryBuilderDirector.execute(query);
    }

    @Override
    public void update() throws DatabaseAccessException, TriggerException {
        Query query = getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.UPDATE);

        if (nom.isUpdated())
            query.putData(new Data<>(nom.getAttribut(), nom.getValeur()));
        if (postNom.isUpdated())
            query.putData(new Data<>(postNom.getAttribut(), postNom.getValeur()));
        if (prenom.isUpdated())
            query.putData(new Data<>(prenom.getAttribut(), prenom.getValeur()));
        if (domaine.isUpdated())
            query.putData(new Data<>(domaine.getAttribut(), domaine.getValeur()));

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
                postNom.setValeur(rs.getString(postNom.getAttribut()));
                prenom.setValeur(rs.getString(prenom.getAttribut()));
                domaine.setValeur(rs.getString(domaine.getAttribut()));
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
        getQuery().setTableName(DatabaseObjects.PROFS);
        getQuery().setSelectAll();
    }

    public Field<String> getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom.setValeur(nom);
    }

    public Field<String> getPostNom() {
        return postNom;
    }

    public void setPostNom(String postNom) {
        this.postNom.setValeur(postNom);
    }

    public Field<String> getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom.setValeur(prenom);
    }

    public Field<String> getDomaine() {
        return domaine;
    }

    public void setDomaine(String domaine) {
        this.domaine.setValeur(domaine);
    }

    public ArrayList<Integer> getListeCours() throws DatabaseAccessException, TriggerException {
        if (listeCours == null)
            selectListeCours();
        return listeCours;
    }

    private void selectListeCours() throws DatabaseAccessException, TriggerException {
        listeCours = new ArrayList<>();
        Query query = new Query();
        query.setTableName(DatabaseObjects.COURS);
        query.setQueryType(QueryTypes.SELECT);
        query.putData(new Data<>("ID"));
        query.setWhereClause("WHERE ENSEIGNANT = " + getId());

        QueryBuilderDirector.execute(query);

        try (ResultSet rs = query.getResultatSet()) {
            while (rs.next())
                listeCours.add(rs.getInt("ID"));
        } catch (SQLException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e);
        }
    }

    public static ArrayList<Integer> getListeProfs() throws DatabaseAccessException, TriggerException {
        if (listeProfs == null)
            selectListeProfs();
        return listeProfs;
    }

    private static void selectListeProfs() throws DatabaseAccessException, TriggerException {
        listeProfs = new ArrayList<>();
        Query query = new Query();
        query.setTableName(DatabaseObjects.PROFS);
        query.setQueryType(QueryTypes.SELECT);
        query.putData(new Data<>("ID"));

        QueryBuilderDirector.execute(query);

        try (ResultSet rs = query.getResultatSet()) {
            while (rs.next())
                listeProfs.add(rs.getInt("ID"));
        } catch (SQLException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e);
        }
    }
}