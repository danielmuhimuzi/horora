package dribblesoft.DataRepresntation.horaireExamen;

import dribblesoft.DataRepresntation.DataModel.ContrainteClasse;
import dribblesoft.DataRepresntation.DataModel.ContrainteExamen;
import dribblesoft.DataRepresntation.DataModel.ContrainteExamen.Importance;
import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.flyWeight.FlyWeight;

import java.util.ArrayList;

public class ECours {
    private final int classe;
    private final int prof;
    private final int statutEx;
    private final Importance importance;
    private final boolean parallele;
    private boolean placed;
    private final ArrayList<Integer> listClasses;
    private final int id;
    private int idParallele;

    public ECours(Cours cours) throws DatabaseAccessException, TriggerException {
        this.classe = cours.getClasse().getValeur();
        this.prof = cours.getProf().getValeur();

        ContrainteExamen ctrEx = cours.getContrEx();
        ctrEx.select();
        this.importance = ctrEx.getImportance().getValeur();
        this.statutEx = ctrEx.getStatutEx().getValeur();

        ContrainteClasse ctrCl = (ContrainteClasse) FlyWeight.getFlyWeight(FlyWeight.PARALLELE).get(cours.getId());
        if (ctrCl != null) {
            this.parallele = true;
            this.listClasses = ctrCl.getListClasse();
            this.idParallele = ctrCl.getId();
        } else {
            this.parallele = false;
            this.listClasses = new ArrayList<>();
            this.listClasses.add(this.classe);
        }

        this.id = cours.getId();
    }

    public int getClasse() {
        return this.classe;
    }

    public int getProf() {
        return this.prof;
    }

    public int getStatutEx() {
        return this.statutEx;
    }

    public Importance getImportance() {
        return this.importance;
    }

    public boolean isParallele() {
        return this.parallele;
    }

    public ArrayList<Integer> getListClasses() {
        return this.listClasses;
    }

    public int getId() {
        return this.id;
    }

    public int getIdParallele() {
        return this.idParallele;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || this.getClass() != o.getClass()) return false;

        ECours that = (ECours) o;
        if (this.isParallele() != that.isParallele()) return false;

        return this.isParallele() ? this.idParallele == that.idParallele : this.id == that.id;
    }

    @Override
    public int hashCode() {
        return this.isParallele() ? this.idParallele : this.id;
    }

    public boolean isPlaced() {
        return this.placed;
    }

    public void setPlaced(boolean placed) {
        this.placed = placed;
    }
}
