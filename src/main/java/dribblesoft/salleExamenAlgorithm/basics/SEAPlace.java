package dribblesoft.salleExamenAlgorithm.basics;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import dribblesoft.salleExamenAlgorithm.utility.SEAHachage;

public class SEAPlace {
    private final int num;
    private final ObjectProperty<SEAEleve> eleve;
    private SEAHachage hachage;
    private final int banc;
    private final int rangee;
    private final int salle;


    public SEAPlace(int num, int banc, int rangee, int salle) {
        this.num = num;
        this.banc = banc;
        this.rangee = rangee;
        this.salle = salle;
        this.eleve = new SimpleObjectProperty<>();
    }


    public int getNum() {
        return num;
    }


    public SEAEleve getEleve() {
        return eleve.get();
    }


    public void setEleve(SEAEleve eleve) {
        eleve.setSalle(salle);
        eleve.getPlacedProperty().set(true);
        this.eleve.set(eleve);
    }


    public ObjectProperty<SEAEleve> getEleveProperty(){
        return eleve;
    }


    public SEAHachage getHachage() {
        return hachage;
    }


    public void setHachage(SEAHachage hachage) {
        this.hachage = hachage;
    }


    public int getBanc() {
        return banc;
    }


    public int getRangee() {
        return rangee;
    }


    public int getSalle() {
        return salle;
    }
}