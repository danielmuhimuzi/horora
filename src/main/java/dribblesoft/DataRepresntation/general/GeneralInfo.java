package dribblesoft.DataRepresntation.general;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.Utility.Field;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.*;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class GeneralInfo extends BaseDataModel {
    private final Field<String> nom = new Field<>("NOM");
    private final Field<String> anneeScolaire = new Field<>("ANNEE SCOLAIRE");
    private final Field<String> agreement = new Field<>("AGREEMENT");
    private final Field<String> province = new Field<>("PROVINCE");
    private final Field<String> ville = new Field<>("VILLE");
    private final Field<String> adresse = new Field<>("ADRESSE PHYSIQUE");
    private final Field<String> e_mail = new Field<>("E_MAIL");
    private final Field<String> webSite = new Field<>("SITE WEB");
    private final Field<String> tele = new Field<>("TELE");

    private static GeneralInfo uniqueInstance;

    private GeneralInfo() throws DatabaseAccessException, TriggerException {
        this.select();
    }

    public static GeneralInfo get() throws DatabaseAccessException, TriggerException {
        if (uniqueInstance == null) {
            uniqueInstance = new GeneralInfo();
        }
        return uniqueInstance;
    }

    @Override
    public void insert() throws DatabaseAccessException, TriggerException {
        // Méthode vide (décompilation)
    }

    @Override
    public void update() throws DatabaseAccessException, TriggerException {
        Query query = this.getQuery();
        ArrayList<Field<String>> updateData = new ArrayList<>();

        if (nom.isUpdated()) updateData.add(nom);
        if (anneeScolaire.isUpdated()) updateData.add(anneeScolaire);
        if (agreement.isUpdated()) updateData.add(agreement);
        if (province.isUpdated()) updateData.add(province);
        if (ville.isUpdated()) updateData.add(ville);
        if (adresse.isUpdated()) updateData.add(adresse);
        if (e_mail.isUpdated()) updateData.add(e_mail);
        if (webSite.isUpdated()) updateData.add(webSite);
        if (tele.isUpdated()) updateData.add(tele);

        for (Field<String> field : updateData) {
            query.eraseData();
            query.setQueryType(QueryTypes.UPDATE);

            Data<String> data = new Data<>("valeur");
            data.setValeur(field.getValeur());
            data.setUpdated();
            query.putData(data);

            query.setWhereClause("WHERE attribut = '" + field.getAttribut() + "'");
            QueryBuilderDirector.execute(query);
        }
    }

    @Override
    public void select() throws DatabaseAccessException, TriggerException {
        this.getQuery().setQueryType(QueryTypes.SELECT);
        QueryBuilderDirector.execute(this.getQuery());
        ResultSet rs = this.getQuery().getResultatSet();

        try {
            while (rs.next()) {
                String attribut = rs.getString("attribut");
                String valeur = rs.getString("valeur");

                if (attribut.equals(nom.getAttribut())) nom.setValeur(valeur);
                else if (attribut.equals(anneeScolaire.getAttribut())) anneeScolaire.setValeur(valeur);
                else if (attribut.equals(agreement.getAttribut())) agreement.setValeur(valeur);
                else if (attribut.equals(province.getAttribut())) province.setValeur(valeur);
                else if (attribut.equals(ville.getAttribut())) ville.setValeur(valeur);
                else if (attribut.equals(adresse.getAttribut())) adresse.setValeur(valeur);
                else if (attribut.equals(e_mail.getAttribut())) e_mail.setValeur(valeur);
                else if (attribut.equals(webSite.getAttribut())) webSite.setValeur(valeur);
                else if (attribut.equals(tele.getAttribut())) tele.setValeur(valeur);
            }
        } catch (SQLException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
        }
    }

    @Override
    public void delete() throws DatabaseAccessException, TriggerException {
        // Méthode vide (décompilation)
    }

    @Override
    public void buildQuery() {
        Query query = this.getQuery();
        query.setTableName(DatabaseObjects.INFOS_GEN);
        query.setSelectAll();
    }

    public Field<String> getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom.setValeur(nom);
    }

    public Field<String> getAnneeScolaire() {
        return anneeScolaire;
    }

    public void setAnneeScolaire(String anneeScolaire) {
        this.anneeScolaire.setValeur(anneeScolaire);
    }

    public Field<String> getAgreement() {
        return agreement;
    }

    public void setAgreement(String agreement) {
        this.agreement.setValeur(agreement);
    }

    public Field<String> getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province.setValeur(province);
    }

    public Field<String> getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville.setValeur(ville);
    }

    public Field<String> getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse.setValeur(adresse);
    }

    public Field<String> getE_mail() {
        return e_mail;
    }

    public void setE_mail(String e_mail) {
        this.e_mail.setValeur(e_mail);
    }

    public Field<String> getWebSite() {
        return webSite;
    }

    public void setWebSite(String webSite) {
        this.webSite.setValeur(webSite);
    }

    public Field<String> getTele() {
        return tele;
    }

    public void setTele(String tele) {
        this.tele.setValeur(tele);
    }
}
