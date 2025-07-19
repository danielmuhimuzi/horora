package dribblesoft.horaireCoursAlgorithm.utility;

import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;

public class HCAPlage implements Comparable<HCAPlage> {
    private int nbrHeures;
    private int journee;
    private int debut;
    private int fin;
    private int prof;
    private final List<Integer> listClasses;
    private final ReadOnlyBooleanWrapper validity;

    public HCAPlage(List<Integer> classes) {
        this.setJournee(0);
        this.setDebut(0);
        this.setNbrHeures(0);
        this.fin = 0;
        this.listClasses = classes;
        this.validity = new ReadOnlyBooleanWrapper(true);
    }

    public HCAPlage(HCAPlage plage) {
        this(plage.getListClasses());
        this.setJournee(plage.getJournee());
        this.setDebut(plage.getDebut());
        this.setNbrHeures(plage.getNbrHeures());
        this.setFin();
        this.setProf(plage.getProf());
    }

    public int getNbrHeures() {
        return nbrHeures;
    }

    public void setNbrHeures(int nbrHeures) {
        this.nbrHeures = nbrHeures;
    }

    public int getJournee() {
        return journee;
    }

    public void setJournee(int journee) {
        this.journee = journee;
    }

    public int getDebut() {
        return debut;
    }

    public void setDebut(int debut) {
        this.debut = debut;
    }

    public void setFin() {
        this.fin = this.debut + this.nbrHeures - 1;
    }

    public int getFin() {
        return fin;
    }

    public int getProf() {
        return prof;
    }

    public void setProf(int prof) {
        this.prof = prof;
    }

    public void setListClasses(List<Integer> classes) {
        this.listClasses.addAll(classes);
    }

    public List<Integer> getListClasses() {
        return listClasses;
    }

    public boolean isValid() {
        return this.validity.get();
    }

    public ReadOnlyBooleanProperty validityProperty() {
        return this.validity.getReadOnlyProperty();
    }

    @Override
    public int compareTo(HCAPlage o) {
        return Integer.compare(this.nbrHeures, o.nbrHeures);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || this.getClass() != o.getClass()) return false;

        HCAPlage comp = (HCAPlage) o;
        return this.prof == comp.prof &&
                this.nbrHeures == comp.nbrHeures &&
                this.journee == comp.journee &&
                this.debut == comp.debut &&
                new HashSet<>(this.listClasses).equals(new HashSet<>(comp.listClasses));
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.prof, this.nbrHeures, this.journee, this.debut, new HashSet<>(this.listClasses));
    }

    @Override
    public String toString() {
        String retour = "nouvelle plage\n";
        retour += "nbr H : " + this.nbrHeures + "\n";
        retour += "jour : " + this.journee + "\n";
        retour += "debut : " + this.debut + "\n";
        retour += "list classes : " + this.listClasses + "\n\n";
        return retour;
    }

    public boolean traverseIndice(int indice) {
        return indice >= debut && indice < debut + nbrHeures;
    }

    public boolean contains(HCAPlage plage) {
        return this.journee == plage.journee &&
                this.debut <= plage.debut &&
                plage.debut + plage.nbrHeures <= this.debut + this.nbrHeures;
    }

    public void bindValidityProperty(List<BooleanProperty> dependencies) {
        if (dependencies.isEmpty()) return;

        BooleanBinding binding = dependencies.get(0).not();
        for (int i = 1; i < dependencies.size(); i++) {
            binding = binding.and(dependencies.get(i).not());
        }
        this.validity.bind(binding);
    }

    public void unbindValidityProperty() {
        this.validity.unbind();
    }
}