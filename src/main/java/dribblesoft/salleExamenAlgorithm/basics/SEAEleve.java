package dribblesoft.salleExamenAlgorithm.basics;

import dribblesoft.DataRepresntation.DataModel.Classe.Degre;
import dribblesoft.DataRepresntation.DataModel.Eleve;
import dribblesoft.salleExamenAlgorithm.utility.SEAHachage;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.SimpleBooleanProperty;

public class SEAEleve implements Comparable<SEAEleve>{
    private final int id;
    private final int numOrdre;
    private final int classe;
    private int salle;
    private int option;
    private Degre degre;

    private final ReadOnlyBooleanWrapper hashed;
    private final BooleanProperty placed;

    private SEAHachage hachage;


    public SEAEleve(Eleve eleve) {
        this.id = eleve.getId();
        this.numOrdre = eleve.getNumero();
        this.classe = eleve.getClasse().getValeur();

        this.hashed = new ReadOnlyBooleanWrapper(false);
        this.placed = new SimpleBooleanProperty(false);
    }


    public int getId() {
        return id;
    }


    public int getNumOrdre() {
        return numOrdre;
    }


    public int getClasse() {
        return classe;
    }


    public ReadOnlyBooleanProperty getHashedProperty() {
        return hashed.getReadOnlyProperty();
    }


    public BooleanProperty getPlacedProperty() {
        return placed;
    }


    @Override
    public int compareTo(SEAEleve o) {
        // TODO Auto-generated method stub
        return Integer.compare(numOrdre, o.numOrdre);
    }


    public SEAHachage getHachage() {
        return hachage;
    }


    public void setHachage(SEAHachage hachage) {
        this.hachage = hachage;
        this.hashed.set(true);
    }


    public int getSalle() {
        return salle;
    }


    public void setSalle(int salle) {
        this.salle = salle;
    }


    public int getOption() {
        return option;
    }


    public void setOption(int option) {
        this.option = option;
    }


    public Degre getDegre() {
        return degre;
    }


    public void setDegre(Degre degre) {
        this.degre = degre;
    }
}