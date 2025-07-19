package dribblesoft.salleExamenAlgorithm.basics;

import dribblesoft.DataRepresntation.DataModel.Classe.Degre;
import dribblesoft.salleExamenAlgorithm.utility.SEAHachage;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;

import java.util.*;

public class SEARangee {
    private final int num;
    private final int nbrBancs;
    private final int nbrPlacesParBanc;
    private final int salle;
    private final ReadOnlyBooleanWrapper full;
    private final ReadOnlyIntegerWrapper remaining;

    private TreeMap<Integer, SEABanc> bancs;
    private HashMap<SEAHachage, ArrayList<SEAPlace>> hashListPlaces;

    private final HashSet<Degre> degres;
    private final HashSet<Integer> options;


    public SEARangee(int num, int nbrBancs, int nbrPlacesParbanc, int salle) {
        this.num = num;
        this.nbrBancs = nbrBancs;
        this.nbrPlacesParBanc = nbrPlacesParbanc;
        this.salle = salle;
        this.full = new ReadOnlyBooleanWrapper();
        this.remaining = new ReadOnlyIntegerWrapper(this.nbrBancs * this.nbrPlacesParBanc);
        this.full.bind(this.remaining.isEqualTo(0));
        this.degres = new HashSet<Degre>();
        this.options = new HashSet<Integer>();

        this.createBancs();
        this.createHashListPlaces();
    }


    private void createBancs() {
        // TODO Auto-generated method stub
        this.bancs = new TreeMap<>();

        for(int i = 1; i <= this.nbrBancs; i++) {
            SEABanc banc = new SEABanc(i, this.nbrPlacesParBanc, this.num, this.salle);
            this.bancs.put(i, banc);
        }
    }


    private void createHashListPlaces() {
        this.hashListPlaces = new HashMap<>();
        int i = 0;

        for(SEAHachage hachage : SEAHachage.values()) {
            i++;

            if(i <= this.nbrPlacesParBanc * 2)
                this.hashListPlaces.put(hachage, new ArrayList<>());

            else break;
        }

        for(SEABanc banc : bancs.values())
            for(Map.Entry<SEAHachage, SEAPlace> entry : banc.getPlaces().entrySet()) {
                SEAHachage hachage = entry.getKey();
                SEAPlace place = entry.getValue();
                this.hashListPlaces.get(hachage).add(place);

                place.getEleveProperty().addListener((obs, oldV, newV) -> {
                    hashListPlaces.get(hachage).remove(place);

                    if(hashListPlaces.get(hachage).isEmpty())
                        hashListPlaces.remove(hachage);

                    remaining.set(remaining.get() - 1);

                    degres.add(place.getEleve().getDegre());
                    options.add(place.getEleve().getOption());
                });
            }
    }


    public int getNum() {
        return num;
    }


    public int getNbrBancs() {
        return nbrBancs;
    }


    public int getSalle() {
        return salle;
    }


    public TreeMap<Integer, SEABanc> getBancs() {
        return bancs;
    }


    public ReadOnlyBooleanProperty getFullProperty() {
        return full.getReadOnlyProperty();
    }


    public ReadOnlyIntegerProperty getRemainingProperty() {
        return remaining.getReadOnlyProperty();
    }


    public HashMap<SEAHachage, ArrayList<SEAPlace>> getHashListPlaces() {
        return hashListPlaces;
    }


    public HashSet<Degre> getDegres() {
        return degres;
    }


    public HashSet<Integer> getOptions() {
        return options;
    }
}