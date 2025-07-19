package dribblesoft.DataRepresntation.DataModel;

import dribblesoft.DataRepresntation.Utility.Field;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.Data;
import dribblesoft.DatabaseAccess.RootAccess.Query;
import dribblesoft.DatabaseAccess.RootAccess.QueryBuilderDirector;
import dribblesoft.DatabaseAccess.RootAccess.QueryTypes;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;

import java.sql.ResultSet;
import java.sql.SQLException;

public class Eleve extends BaseDataModel implements Comparable<Eleve> {

    private final Field<String> nom = new Field<>("NOM");
    private final Field<String> postNom = new Field<>("POST_NOM");
    private final Field<String> prenom = new Field<>("PRENOM");
    private final Field<Integer> classe = new Field<>("CLASSE");
    private final Field<Integer> numero = new Field<>("NUMERO");

    public Eleve() throws TriggerException, DatabaseAccessException {
        this.numero.setValeur(0);
    }

    public Eleve(int id) throws DatabaseAccessException, TriggerException {
        super(id);
        this.numero.setValeur(0);
        this.select();
    }

    @Override
    public void insert() throws DatabaseAccessException, TriggerException {
        Query query = this.getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.INSERT);

        if (nom.getValeur() != null)
            query.putData(new Data<>(nom.getAttribut(), nom.getValeur()));
        if (postNom.getValeur() != null)
            query.putData(new Data<>(postNom.getAttribut(), postNom.getValeur()));
        if (prenom.getValeur() != null)
            query.putData(new Data<>(prenom.getAttribut(), prenom.getValeur()));
        if (classe.getValeur() != null)
            query.putData(new Data<>(classe.getAttribut(), classe.getValeur()));
        if (numero.getValeur() != null)
            query.putData(new Data<>(numero.getAttribut(), numero.getValeur()));

        QueryBuilderDirector.execute(query);
    }

    @Override
    public void update() throws DatabaseAccessException, TriggerException {
        Query query = this.getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.UPDATE);

        if (nom.isUpdated())
            query.putData(new Data<>(nom.getAttribut(), nom.getValeur()));
        if (postNom.isUpdated())
            query.putData(new Data<>(postNom.getAttribut(), postNom.getValeur()));
        if (prenom.isUpdated())
            query.putData(new Data<>(prenom.getAttribut(), prenom.getValeur()));
        if (classe.isUpdated())
            query.putData(new Data<>(classe.getAttribut(), classe.getValeur()));
        if (numero.isUpdated())
            query.putData(new Data<>(numero.getAttribut(), numero.getValeur()));

        query.setWhereClause("WHERE ID = " + this.getId());
        QueryBuilderDirector.execute(query);
    }

    @Override
    public void select() throws DatabaseAccessException, TriggerException {
        Query query = this.getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.SELECT);
        query.setWhereClause("WHERE ID = " + this.getId());
        QueryBuilderDirector.execute(query);

        ResultSet rs = query.getResultatSet();
        try {
            if (rs.next()) {
                nom.setValeur(rs.getString(nom.getAttribut()));
                postNom.setValeur(rs.getString(postNom.getAttribut()));
                prenom.setValeur(rs.getString(prenom.getAttribut()));
                classe.setValeur(rs.getInt(classe.getAttribut()));
                numero.setValeur(rs.getInt(numero.getAttribut()));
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
        query.setWhereClause("WHERE ID = " + this.getId());
        QueryBuilderDirector.execute(query);
    }

    @Override
    public void buildQuery() {
        this.getQuery().setTableName("ELEVE");
        this.getQuery().setSelectAll();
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

    public Field<Integer> getClasse() {
        return classe;
    }

    public void setClasse(int classe) {
        this.classe.setValeur(classe);
    }

    public Integer getNumero() {
        return numero.getValeur();
    }

    public void setNumero(Integer num) {
        this.numero.setValeur(num);
    }

    @Override
    public int compareTo(Eleve o) {
        String eleve1 = nom.getValeur() + postNom.getValeur() + prenom.getValeur();
        String eleve2 = o.nom.getValeur() + o.postNom.getValeur() + o.prenom.getValeur();
        return eleve1.compareTo(eleve2);
    }
}