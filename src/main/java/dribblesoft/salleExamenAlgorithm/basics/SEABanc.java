package dribblesoft.salleExamenAlgorithm.basics;

import dribblesoft.DataRepresntation.DataModel.Classe.Degre;
import dribblesoft.salleExamenAlgorithm.utility.SEAHachage;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;

import java.util.HashSet;
import java.util.TreeMap;

public class SEABanc {
    private final int num;
    private final int nbrPlaces;
    private final int rangee;
    private final int salle;
    private TreeMap<SEAHachage, SEAPlace> places;
    private final ReadOnlyBooleanWrapper full;
    private final ReadOnlyIntegerWrapper remaining;
    private final HashSet<Degre> degres;
    private final HashSet<Integer> options;


    public SEABanc(int num, int nbrPlaces, int rangee, int salle) {
        this.num = num;
        this.nbrPlaces = nbrPlaces;
        this.rangee = rangee;
        this.salle = salle;
        this.full = new ReadOnlyBooleanWrapper();
        this.remaining = new ReadOnlyIntegerWrapper(this.nbrPlaces);
        this.full.bind(this.remaining.isEqualTo(0));
        this.degres = new HashSet<Degre>();
        this.options = new HashSet<Integer>();

        this.createPlaces();
        this.createHashListPlaces();
    }


    private void createPlaces() {
        // TODO Auto-generated method stub
        this.places = new TreeMap<>();
        SEAHachage [] hashArray = SEAHachage.values();

        for(int i = 1; i <= this.nbrPlaces; i++) {
            if(this.num%2 == 1) {
                SEAPlace place = new SEAPlace(i, this.num, this.rangee, this.salle);
                place.setHachage(hashArray[i -1]);
                this.places.put(hashArray[i - 1], place);
            } else {
                SEAPlace place = new SEAPlace(i, this.num, this.rangee, this.salle);
                place.setHachage(hashArray[i + this.nbrPlaces - 1]);
                this.places.put(hashArray[i + this.nbrPlaces - 1], place);
            }
        }
    }


    private void createHashListPlaces() {
        for(SEAPlace place : places.values()) {
            place.getEleveProperty().addListener((obs, oldV, newV) -> {
                remaining.set(remaining.get() - 1);

                degres.add(place.getEleve().getDegre());
                options.add(place.getEleve().getOption());
            });
        }
    }


    public int getNum() {
        return num;
    }


    public int getNbrPlaces() {
        return nbrPlaces;
    }


    public int getRangee() {
        return rangee;
    }


    public int getSalle() {
        return salle;
    }


    public TreeMap<SEAHachage, SEAPlace> getPlaces() {
        return places;
    }


    public ReadOnlyBooleanProperty getFullProperty() {
        return full.getReadOnlyProperty();
    }


    public ReadOnlyIntegerProperty getRemainingProperty() {
        return remaining.getReadOnlyProperty();
    }


    public HashSet<Degre> getDegres() {
        return degres;
    }


    public HashSet<Integer> getOptions() {
        return options;
    }
}
