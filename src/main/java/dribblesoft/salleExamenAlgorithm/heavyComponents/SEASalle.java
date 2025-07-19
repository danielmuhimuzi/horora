package dribblesoft.salleExamenAlgorithm.heavyComponents;

import dribblesoft.DataRepresntation.DataModel.SalleExamen;
import dribblesoft.salleExamenAlgorithm.basics.SEABanc;
import dribblesoft.salleExamenAlgorithm.basics.SEAPlace;
import dribblesoft.salleExamenAlgorithm.basics.SEARangee;
import dribblesoft.salleExamenAlgorithm.utility.SEAHachage;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.IntegerBinding;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.value.ObservableValue;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map.Entry;
import java.util.TreeMap;

public class SEASalle {
    private final int id;
    private final int nbrPlacesParBanc;
    private final int nbrBancsParRangee;
    private final int nbrRangees;
    private final int nbrPlaces;

    private TreeMap<Integer, SEARangee> rangees;
    private HashMap<SEAHachage, ArrayList<SEAPlace>> hashListPlaces;

    private final ReadOnlyBooleanWrapper full;
    private final ReadOnlyIntegerWrapper remaining;

    public SEASalle(SalleExamen salle) {
        this.id = salle.getId();
        this.nbrPlacesParBanc = salle.getNbrPlacesParBanc();
        this.nbrBancsParRangee = salle.getNbrBancsParRangee();
        this.nbrRangees = salle.getNbrRangees();
        this.nbrPlaces = this.nbrPlacesParBanc * this.nbrBancsParRangee * this.nbrRangees;
        this.full = new ReadOnlyBooleanWrapper();
        this.remaining = new ReadOnlyIntegerWrapper(this.nbrPlaces);
        this.full.bind(this.remaining.isEqualTo(0));

        this.createRangees();
        this.createHashListPlaces();
    }


    private void createRangees() {
        // TODO Auto-generated method stub
        this.rangees = new TreeMap<>();

        for(int i = 1; i <= this.nbrRangees; i++) {
            SEARangee rangee = new SEARangee(i, this.nbrBancsParRangee, this.nbrPlacesParBanc, this.id);
            this.rangees.put(i, rangee);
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

        Collection<SEARangee> rangeesCollection = this.rangees.values();

        IntegerBinding remainingBinding = Bindings.createIntegerBinding(() ->
                        rangeesCollection.stream().mapToInt(rangee -> rangee.getRemainingProperty().get()).sum(),
                rangeesCollection.stream().map(SEARangee::getRemainingProperty).toArray(ObservableValue[]::new));

        this.remaining.bind(remainingBinding);

        for(SEARangee rangee : this.rangees.values())
            for(SEABanc banc : rangee.getBancs().values())
                for(Entry<SEAHachage, SEAPlace> entry : banc.getPlaces().entrySet())
                    this.hashListPlaces.get(entry.getKey()).add(entry.getValue());
    }


    public int getId() {
        return id;
    }


    public int getNbrPlacesParBanc() {
        return nbrPlacesParBanc;
    }


    public int getNbrBancsParRangee() {
        return nbrBancsParRangee;
    }


    public int getNbrRangees() {
        return nbrRangees;
    }


    public TreeMap<Integer, SEARangee> getRangees() {
        return rangees;
    }


    public HashMap<SEAHachage, ArrayList<SEAPlace>> getHashListPlaces() {
        return hashListPlaces;
    }


    public int getNbrPlaces() {
        return nbrPlaces;
    }


    public ReadOnlyBooleanProperty getFullProperty() {
        return full.getReadOnlyProperty();
    }


    public ReadOnlyIntegerProperty getRemainingProperty() {
        return remaining.getReadOnlyProperty();
    }
}