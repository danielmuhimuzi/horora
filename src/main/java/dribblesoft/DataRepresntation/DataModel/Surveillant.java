package dribblesoft.DataRepresntation.DataModel;

import dribblesoft.DataRepresntation.Utility.Field;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.*;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;

import java.sql.ResultSet;
import java.sql.SQLException;

public class Surveillant extends BaseDataModel {
    private final Field<String> nom;
    private final Field<String> postNom;
    private final Field<String> prenom;
    private final Field<Integer> prof;

    public Surveillant() throws DatabaseAccessException, TriggerException {
        this.nom = new Field<>("NOM");
        this.postNom = new Field<>("POST_NOM");
        this.prenom = new Field<>("PRENOM");
        this.prof = new Field<>("ENSEIGNANT");
    }

    public Surveillant(int id) throws DatabaseAccessException, TriggerException {
        super(id);
        this.nom = new Field<>("NOM");
        this.postNom = new Field<>("POST_NOM");
        this.prenom = new Field<>("PRENOM");
        this.prof = new Field<>("ENSEIGNANT");
        this.select();
    }

    public Surveillant(Prof prof) throws DatabaseAccessException, TriggerException {
        this.nom = new Field<>("NOM", prof.getNom().getValeur());
        this.postNom = new Field<>("POST_NOM", prof.getPostNom().getValeur());
        this.prenom = new Field<>("PRENOM", prof.getPrenom().getValeur());
        this.prof = new Field<>("ENSEIGNANT", prof.getId());
    }

    @Override
    public void insert() throws DatabaseAccessException, TriggerException {
        Query query = this.getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.INSERT);

        if (this.nom.getValeur() != null) {
            query.putData(new Data<>(this.nom.getAttribut(), this.nom.getValeur()));
        }
        if (this.postNom.getValeur() != null) {
            query.putData(new Data<>(this.postNom.getAttribut(), this.postNom.getValeur()));
        }
        if (this.prenom.getValeur() != null) {
            query.putData(new Data<>(this.prenom.getAttribut(), this.prenom.getValeur()));
        }
        if (this.prof.getValeur() != null && this.prof.getValeur() != 0) {
            query.putData(new Data<>(this.prof.getAttribut(), this.prof.getValeur()));
        }

        QueryBuilderDirector.execute(query);
    }

    @Override
    public void update() throws DatabaseAccessException, TriggerException {
        Query query = this.getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.UPDATE);

        if (this.nom.isUpdated()) {
            query.putData(new Data<>(this.nom.getAttribut(), this.nom.getValeur()));
        }
        if (this.postNom.isUpdated()) {
            query.putData(new Data<>(this.postNom.getAttribut(), this.postNom.getValeur()));
        }
        if (this.prenom.isUpdated()) {
            query.putData(new Data<>(this.prenom.getAttribut(), this.prenom.getValeur()));
        }
        if (this.prof.getValeur() != null && this.prof.getValeur() != 0) {
            query.putData(new Data<>(this.prof.getAttribut(), this.prof.getValeur()));
        }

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
                this.nom.setValeur(rs.getString(this.nom.getAttribut()));
                this.postNom.setValeur(rs.getString(this.postNom.getAttribut()));
                this.prenom.setValeur(rs.getString(this.prenom.getAttribut()));
            }
        } catch (SQLException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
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
        this.getQuery().setTableName(DatabaseObjects.SURVEILLANTS);
        this.getQuery().setSelectAll();
    }

    public String getNom() {
        return this.nom.getValeur();
    }

    public void setNom(String nom) {
        this.nom.setValeur(nom);
    }

    public String getPostNom() {
        return this.postNom.getValeur();
    }

    public void setPostNom(String postNom) {
        this.postNom.setValeur(postNom);
    }

    public String getPrenom() {
        return this.prenom.getValeur();
    }

    public void setPrenom(String prenom) {
        this.prenom.setValeur(prenom);
    }
}
