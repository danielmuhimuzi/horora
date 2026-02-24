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
import java.util.*;

public class ContrainteClasse extends BaseDataModel {

    private Field<TypeContrCl> typeContrCl;
    private final ArrayList<Cours_Classe> chaineContr;
    private ArrayList<Integer> lCl;
    private final Map<Integer, Integer> coursClasseMap;

    public ContrainteClasse(TypeContrCl typeContrCl) throws DatabaseAccessException, TriggerException {
        this.typeContrCl = new Field<>("TYPE_CONTRAINTE", typeContrCl);
        this.chaineContr = new ArrayList<>();
        this.coursClasseMap = new HashMap<>();
        this.lCl = new ArrayList<>();
    }

    @Override
    public void insert() throws DatabaseAccessException, TriggerException {
        this.createId();
        Query query = this.getQuery();
        query.setQueryType(QueryTypes.INSERT);
        for (Cours_Classe cc : this.chaineContr) {
            query.eraseData();
            query.putData(new Data<>("ID", this.getId()));
            query.putData(new Data<>(this.typeContrCl.getAttribut(), this.typeContrCl.getValeur().toString()));
            query.putData(new Data<>(cc.getCours().getAttribut(), cc.getCours().getValeur()));
            query.putData(new Data<>(cc.getClasse().getAttribut(), cc.getClasse().getValeur()));
            QueryBuilderDirector.execute(query);
        }
    }

    @Override
    public void update() {
        // Laisser vide selon la logique actuelle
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
            while (rs.next()) {
                this.setId(rs.getInt("ID"));
                this.chaineContr.add(new Cours_Classe(rs.getInt("cours"), rs.getInt("classe")));
                this.lCl.add(rs.getInt("classe"));
            }

            for(Cours_Classe cc : this.chaineContr){
                this.coursClasseMap.put(cc.getClasse().getValeur(), cc.getCours().getValeur());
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
        this.getQuery().setTableName("CONTRAINTE_CLASSE");
        this.getQuery().setSelectAll();
    }

    private void createId() throws DatabaseAccessException, TriggerException {
        Query query = new Query();
        query.setTableName("CONTRAINTE_CLASSE");
        query.setQueryType(QueryTypes.SELECT);
        query.putData(new Data<>("ID"));
        QueryBuilderDirector.execute(query);
        ResultSet rs = query.getResultatSet();
        ArrayList<Integer> idList = new ArrayList<>();
        try {
            while (rs.next()) {
                idList.add(rs.getInt("ID"));
            }
        } catch (SQLException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
        }
        this.setId(idList.isEmpty() ? 1 : Collections.max(idList) + 1);
    }

    public void addCours_Classe(int cours, int classe) {
        this.chaineContr.add(new Cours_Classe(cours, classe));
    }

    public ArrayList<Integer> getListCours() {
        ArrayList<Integer> listeCours = new ArrayList<>();
        for (Cours_Classe cc : this.chaineContr) {
            listeCours.add(cc.getCours().getValeur());
        }
        return listeCours;
    }

    public ArrayList<Integer> getListClasse() {
        if (this.lCl != null) return this.lCl;

        ArrayList<Integer> listeClasse = new ArrayList<>();
        for (Cours_Classe cc : this.chaineContr) {
            listeClasse.add(cc.getClasse().getValeur());
        }
        return listeClasse;
    }

    public void setlCl(ArrayList<Integer> lCl) {
        this.lCl = lCl;
    }

    public Field<TypeContrCl> getTypeContrCl() {
        return this.typeContrCl;
    }

    public void setTypeContrCl(TypeContrCl typeContrCl) {
        this.typeContrCl = new Field<>("TYPE_CONTRAINTE", typeContrCl);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof ContrainteClasse other)) return false;
        return this.getId() == other.getId();
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.getListClasse());
    }

    public static ContrainteClasse selectContr(Cours cours, TypeContrCl type) throws DatabaseAccessException, TriggerException {
        ContrainteClasse contr = new ContrainteClasse(type);
        Query query = new Query();
        query.setTableName("CONTRAINTE_CLASSE");
        query.setQueryType(QueryTypes.SELECT);
        query.setSelectAll();
        query.setWhereClause("WHERE cours = " + cours.getId() + " AND TYPE_CONTRAINTE = '" + type + "'");
        QueryBuilderDirector.execute(query);
        ResultSet rs = query.getResultatSet();
        try {
            if (rs.next()) {
                contr.setId(rs.getInt("ID"));
                contr.select();
                return contr;
            }
        } catch (SQLException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
        }
        return null;
    }

    public Map<Integer, Integer> getCoursClasseMap() {
        return coursClasseMap;
    }

    private static class Cours_Classe {
        private final Field<Integer> cours;
        private final Field<Integer> classe;

        public Cours_Classe(int cours, int classe) {
            this.cours = new Field<>("COURS", cours);
            this.classe = new Field<>("CLASSE", classe);
        }

        public Field<Integer> getCours() {
            return cours;
        }

        public Field<Integer> getClasse() {
            return classe;
        }
    }

    public enum TypeContrCl {
        PARALLELE,
        TRONC_COMMUN
    }
}