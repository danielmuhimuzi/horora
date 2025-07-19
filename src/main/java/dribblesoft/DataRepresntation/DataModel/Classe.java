package dribblesoft.DataRepresntation.DataModel;

import dribblesoft.DataRepresntation.Utility.Field;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.*;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.TreeSet;

public class Classe extends BaseDataModel {

    private final Field<Integer> option;
    private final Field<String> ordre;
    private final Field<Degre> degre;
    private final Field<Integer> struct_horaire;
    private ArrayList<Integer> eleves;
    private ArrayList<Integer> cours;

    public Classe() throws DatabaseAccessException, TriggerException {
        super();
        option = new Field<>("SECTION");
        ordre = new Field<>("ORDRE");
        degre = new Field<>("DEGRE");
        struct_horaire = new Field<>("STRUCT_HORAIRE_COURS");
    }

    public Classe(int ID) throws DatabaseAccessException, TriggerException {
        super(ID);
        option = new Field<>("SECTION");
        ordre = new Field<>("ORDRE");
        degre = new Field<>("DEGRE");
        struct_horaire = new Field<>("STRUCT_HORAIRE_COURS");
        select();
    }

    @Override
    public void insert() throws DatabaseAccessException, TriggerException {
        Query query = getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.INSERT);

        if (option.getValeur() != null) {
            query.putData(new Data<>(option.getAttribut(), option.getValeur()));
        }
        if (ordre.getValeur() != null)
            query.putData(new Data<>(ordre.getAttribut(), ordre.getValeur()));
        if (degre.getValeur() != null)
            query.putData(new Data<>(degre.getAttribut(), degre.getValeur().chiffre()));

        QueryBuilderDirector.execute(query);
    }

    @Override
    public void update() throws DatabaseAccessException, TriggerException {
        Query query = getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.UPDATE);
        query.setWhereClause("WHERE ID = " + getId());

        if (struct_horaire.isUpdated()) {
            query.putData(new Data<>(struct_horaire.getAttribut(), struct_horaire.getValeur()));
            QueryBuilderDirector.execute(query);
        }
    }

    @Override
    public void select() throws DatabaseAccessException, TriggerException {
        Query query = getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.SELECT);
        query.setWhereClause("WHERE ID = " + getId());

        QueryBuilderDirector.execute(query);

        ResultSet rs = query.getResultatSet();
        try {
            if (rs.next()) {
                option.setValeur(rs.getInt("SECTION"));
                ordre.setValeur(rs.getString("ORDRE"));
                degre.setValeur(Degre.create(rs.getInt("DEGRE")));
                struct_horaire.setValeur(rs.getInt(struct_horaire.getAttribut()));
            }
        } catch (SQLException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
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
        Query query = getQuery();
        query.setTableName(DatabaseObjects.CLASSE);
        query.setSelectAll();
    }

    public Field<Integer> getOption() { return option; }
    public void setOption(int option) {
        this.option.setValeur(option);
    }

    public Field<String> getOrdre() { return ordre; }
    public void setOrdre(String ordre) { this.ordre.setValeur(ordre); }

    public Field<Degre> getDegre() { return degre; }
    public void setDegre(int degre) { this.degre.setValeur(Degre.create(degre)); }

    public Field<Integer> getStruct_horaire() { return struct_horaire; }
    public void setStruct_horaire(Integer struct_horaire) { this.struct_horaire.setValeur(struct_horaire); }

    public ArrayList<Integer> getListeEleves() throws DatabaseAccessException, TriggerException {
        if (eleves == null) {
            eleves = new ArrayList<>();
            selectEleves();
        }
        return eleves;
    }

    private void selectEleves() throws DatabaseAccessException, TriggerException {
        Query query = new Query();
        query.setTableName(DatabaseObjects.ELEVE);
        query.setQueryType(QueryTypes.SELECT);
        query.putData(new Data<>("ID"));
        query.setWhereClause("WHERE classe = " + getId());
        QueryBuilderDirector.execute(query);

        ResultSet rs = query.getResultatSet();
        try {
            while (rs.next()) {
                eleves.add(rs.getInt("ID"));
            }
        } catch (Exception e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
        }
    }

    public ArrayList<Integer> getListeCours() throws DatabaseAccessException, TriggerException {
        if (cours == null) {
            cours = new ArrayList<>();
            selectCours();
        }
        return cours;
    }

    private void selectCours() throws DatabaseAccessException, TriggerException {
        Query query = new Query();
        query.setTableName(DatabaseObjects.COURS);
        query.setQueryType(QueryTypes.SELECT);
        query.putData(new Data<>("ID"));
        query.setWhereClause("WHERE classe = " + getId());
        QueryBuilderDirector.execute(query);

        ResultSet rs = query.getResultatSet();
        try {
            while (rs.next()) {
                cours.add(rs.getInt("ID"));
            }
        } catch (Exception e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
        }
    }

    public void assignNumEleves() throws DatabaseAccessException, TriggerException {
        TreeSet<Eleve> sortedListEleves = new TreeSet<>(Comparator.comparing(eleve ->
                eleve.getNom().getValeur() + eleve.getPostNom().getValeur() + eleve.getPrenom().getValeur()
        ));

        for (BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.ELEVE).getForEach(this.getListeEleves())) {
            Eleve eleve = (Eleve) base;
            sortedListEleves.add(eleve);
        }

        int num = 0;
        for (Eleve eleve : sortedListEleves) {
            eleve.setNumero(++num);
            eleve.update();
        }
    }

    public enum Degre {
        SEPTIEME(7), HUITIEME(8), PREMIERE(1), DEUXIEME(2), TROISIEME(3), QUATRIEME(4);

        private final int num;

        Degre(int num) {
            this.num = num;
        }

        public int chiffre() { return num; }

        public String lettres() { return this.toString(); }

        public static Degre create(int i) {
            return switch (i) {
                case 7 -> SEPTIEME;
                case 8 -> HUITIEME;
                case 1 -> PREMIERE;
                case 2 -> DEUXIEME;
                case 3 -> TROISIEME;
                case 4 -> QUATRIEME;
                default -> null;
            };
        }
    }
}
