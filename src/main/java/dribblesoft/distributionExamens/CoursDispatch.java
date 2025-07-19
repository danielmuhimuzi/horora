package dribblesoft.distributionExamens;

import dribblesoft.DataRepresntation.DataModel.ContrainteClasse;
import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.flyWeight.FlyWeight;

import java.util.ArrayList;
import java.util.Objects;

public class CoursDispatch {
    private final int id;
    private final int session;
    private int nbrEleves;
    private final int classe;
    private int salle;
    private final int prof;
    private final ArrayList<Integer> listClasses;
    private final ContrainteClasse contrCl;

    public CoursDispatch(Cours cours, int session) throws DatabaseAccessException, TriggerException {
        this.id = cours.getId();
        this.session = session;
        this.classe = cours.getClasse().getValeur();
        this.prof = cours.getProf().getValeur();
        this.contrCl = (ContrainteClasse) FlyWeight.getFlyWeight(FlyWeight.PARALLELE).get(this.id);
        this.listClasses = new ArrayList<>();
        if (this.contrCl == null) {
            this.listClasses.add(this.classe);
        } else {
            this.listClasses.addAll(this.contrCl.getListClasse());
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof CoursDispatch other)) return false;
        if (this.contrCl != null && other.contrCl != null) {
            return this.contrCl.getId() == other.contrCl.getId();
        }
        return this.contrCl == null && other.contrCl == null && this.id == other.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.contrCl != null ? this.contrCl.getId() : this.id);
    }

    public int getId() {
        return this.id;
    }

    public int getNbrEleves() {
        return this.nbrEleves;
    }

    public void setNbrEleves(int nbrEleves) {
        this.nbrEleves = nbrEleves;
    }

    public int getClasse() {
        return this.classe;
    }

    public int getProf() {
        return this.prof;
    }

    public int getSession() {
        return this.session;
    }

    public ArrayList<Integer> getListClasse() {
        return this.listClasses;
    }

    public int getSalle() {
        return this.salle;
    }

    public void setSalle(int salle) {
        this.salle = salle;
    }
}