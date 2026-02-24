package dribblesoft.DataRepresntation.DataModel;

import dribblesoft.DataRepresntation.Utility.Field;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.Data;
import dribblesoft.DatabaseAccess.RootAccess.Query;
import dribblesoft.DatabaseAccess.RootAccess.QueryBuilderDirector;
import dribblesoft.flyWeight.FlyWeight;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.TreeSet;

public class Classe
extends BaseDataModel {
    private final Field<Integer> option = new Field<>("SECTION");
    private final Field<String> ordre = new Field<>("ORDRE");
    private final Field<Degre> degre = new Field<>("DEGRE");
    private final Field<Integer> struct_horaire = new Field<>("STRUCT_HORAIRE_COURS");
    private ArrayList<Integer> eleves;
    private ArrayList<Integer> cours;

    public Classe() throws DatabaseAccessException, TriggerException {
    }

    public Classe(int ID) throws DatabaseAccessException, TriggerException {
        super(ID);
        this.select();
    }

    @Override
    public void insert() throws DatabaseAccessException, TriggerException {
        Query query = this.getQuery();
        query.eraseData();
        query.setQueryType(2);
        if (this.option.getValeur() != null) {
            query.putData(new Data<Integer>(this.option.getAttribut(), this.option.getValeur()));
        }
        if (this.ordre.getValeur() != null) {
            query.putData(new Data<String>(this.ordre.getAttribut(), this.ordre.getValeur()));
        }
        if (this.degre.getValeur() != null) {
            query.putData(new Data<Integer>(this.degre.getAttribut(), this.degre.getValeur().chiffre()));
        }
        QueryBuilderDirector.execute(query);
    }

    @Override
    public void update() throws DatabaseAccessException, TriggerException {
        Query query = this.getQuery();
        query.eraseData();
        query.setQueryType(3);
        query.setWhereClause("WHERE ID = " + this.getId());

        if (this.option.getValeur() != null) {
            query.putData(new Data<Integer>(this.option.getAttribut(), this.option.getValeur()));
        }
        if (this.ordre.getValeur() != null) {
            query.putData(new Data<String>(this.ordre.getAttribut(), this.ordre.getValeur()));
        }
        if (this.degre.getValeur() != null) {
            query.putData(new Data<Integer>(this.degre.getAttribut(), this.degre.getValeur().chiffre()));
        }

        if(this.struct_horaire.getValeur() != null && this.struct_horaire.getValeur() != 0) {
            // Assurez-vous que la valeur de struct_horaire n'est pas nulle ou zéro avant de l'ajouter
            // pour éviter les erreurs de base de données.
            query.putData(new Data<Integer>(this.struct_horaire.getAttribut(), this.struct_horaire.getValeur()));
        }

        QueryBuilderDirector.execute(query);
    }

    @Override
    public void select() throws DatabaseAccessException, TriggerException {
        Query query = this.getQuery();
        query.eraseData();
        query.setQueryType(1);
        query.setWhereClause("WHERE ID = " + this.getId());
        QueryBuilderDirector.execute(query);
        ResultSet rs = query.getResultatSet();
        try {
            if (rs.next()) {
                this.option.setValeur(rs.getInt("SECTION"));
                this.ordre.setValeur(rs.getString("ORDRE"));
                this.degre.setValeur(Degre.create(rs.getInt("DEGRE")));
                this.struct_horaire.setValeur(rs.getInt(this.struct_horaire.getAttribut()));
            }
        }
        catch (SQLException e) {
            System.exit(0);
        }
    }

    @Override
    public void delete() throws DatabaseAccessException, TriggerException {
        Query query = this.getQuery();
        query.eraseData();
        query.setQueryType(4);
        query.setWhereClause("WHERE ID = " + this.getId());
        QueryBuilderDirector.execute(query);
    }

    @Override
    public void buildQuery() {
        Query query = this.getQuery();
        query.setTableName("CLASSE");
        query.setSelectAll();
    }

    public Field<Integer> getOption() {
        return this.option;
    }

    public void setOption(int option) {
        this.option.setValeur(option);
    }

    public Field<String> getOrdre() {
        return this.ordre;
    }

    public void setOrdre(String ordre) {
        this.ordre.setValeur(ordre);
    }

    public Field<Degre> getDegre() {
        return this.degre;
    }

    public void setDegre(int degre) {
        this.degre.setValeur(Degre.create(degre));
    }

    public Field<Integer> getStruct_horaire() {
        return this.struct_horaire;
    }

    public void setStruct_horaire(Integer struct_horaire) {
        this.struct_horaire.setValeur(struct_horaire);
    }

    public ArrayList<Integer> getListeEleves() throws DatabaseAccessException, TriggerException {
        if (this.eleves == null) {
            this.eleves = new ArrayList<>();
            this.selectEleves();
        }
        return this.eleves;
    }

    private void selectEleves() throws DatabaseAccessException, TriggerException {
        Query query = new Query();
        query.setTableName("ELEVE");
        query.setQueryType(1);
        query.putData(new Data<>("ID"));
        query.setWhereClause("WHERE classe = " + this.getId());
        QueryBuilderDirector.execute(query);
        ResultSet rs = query.getResultatSet();
        try {
            while (rs.next()) {
                this.eleves.add(rs.getInt("ID"));
            }
        }
        catch (SQLException e) {
            System.exit(0);
        }
    }

    public ArrayList<Integer> getListeCours() throws DatabaseAccessException, TriggerException {
        if (this.cours == null) {
            this.cours = new ArrayList<>();
            this.selectCours();
        }
        return this.cours;
    }

    private void selectCours() throws DatabaseAccessException, TriggerException {
        Query query = new Query();
        query.setTableName("COURS");
        query.setQueryType(1);
        query.putData(new Data<>("ID"));
        query.setWhereClause("WHERE classe = " + this.getId());
        QueryBuilderDirector.execute(query);
        ResultSet rs = query.getResultatSet();
        try {
            while (rs.next()) {
                this.cours.add(rs.getInt("ID"));
            }
        }
        catch (SQLException e) {
            System.exit(0);
        }
    }

    public void assignNumEleves() throws DatabaseAccessException, TriggerException {
        TreeSet<Eleve> sortedListEleves = new TreeSet<Eleve>(new Comparator<Eleve>(){

            @Override
            public int compare(Eleve eleve1, Eleve eleve2) {
                String el1 = String.valueOf(eleve1.getNom().getValeur()) + eleve1.getPostNom().getValeur() + eleve1.getPrenom().getValeur();
                String el2 = String.valueOf(eleve2.getNom().getValeur()) + eleve2.getPostNom().getValeur() + eleve2.getPrenom().getValeur();
                return el1.compareTo(el2);
            }
        });
        for (BaseDataModel base : FlyWeight.getFlyWeight(17).getForEach(this.getListeEleves())) {
            Eleve eleve = (Eleve)base;
            sortedListEleves.add(eleve);
        }
        int num = 0;
        for (Eleve eleve : sortedListEleves) {
            eleve.setNumero(++num);
            eleve.update();
        }
    }

    public static enum Degre {
        SEPTIEME(7),
        HUITIEME(8),
        PREMIERE(1),
        DEUXIEME(2),
        TROISIEME(3),
        QUATRIEME(4);

        private final int num;

        private Degre(int num) {
            this.num = num;
        }

        public int chiffre() {
            return this.num;
        }

        public String lettres() {
            return this.toString();
        }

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
