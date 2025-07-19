package dribblesoft.horaireCoursAlgorithm.basicsElements;

import dribblesoft.horaireCoursAlgorithm.utility.HCAPlage;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.value.ObservableBooleanValue;
import javafx.beans.value.ObservableNumberValue;

import java.util.ArrayList;

public class HCALocation {
    private final IntegerProperty journee;
    private final IntegerProperty debut;
    private final IntegerProperty fin;

    public HCALocation() {
        this.journee = new SimpleIntegerProperty(0);
        this.debut = new SimpleIntegerProperty(0);
        this.fin = new SimpleIntegerProperty(0);
    }

    public IntegerProperty journeeProperty() {
        return this.journee;
    }

    public IntegerProperty debutProperty() {
        return this.debut;
    }

    public IntegerProperty finProperty() {
        return this.fin;
    }

    public int getJournee() {
        return this.journee.get();
    }

    public void setJournee(int journee) {
        this.journee.set(journee);
    }

    public int getDebut() {
        return this.debut.get();
    }

    public void setDebut(int debut) {
        this.debut.set(debut);
    }

    public int getFin() {
        return this.fin.get();
    }

    public void setFin(int fin) {
        this.fin.set(fin);
    }

    public HCAPlage getPlage() {
        HCAPlage plage = new HCAPlage(new ArrayList<>());
        plage.setDebut(this.debut.get());
        plage.setNbrHeures(this.fin.get() - this.debut.get() + 1);
        plage.setFin();
        plage.setJournee(this.journee.get());
        return plage;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || this.getClass() != o.getClass()) return false;
        HCALocation comp = (HCALocation) o;
        return this.journee.get() == comp.journee.get()
                && this.debut.get() == comp.debut.get();
    }

    @Override
    public int hashCode() {
        return this.journee.get();
    }

    @Override
    public String toString() {
        String retour = "";
        retour += "Journee : " + this.getJournee() + " ";
        retour += "debut : " + this.getDebut() + " ";
        retour += "fin : " + this.getFin();
        return retour;
    }

    public boolean contains(HCALocation location) {
        BooleanBinding retour = this.debut.lessThanOrEqualTo((ObservableNumberValue) location.debut)
                .and((ObservableBooleanValue) this.fin.greaterThanOrEqualTo((ObservableNumberValue) location.fin));
        return retour.get();
    }
}