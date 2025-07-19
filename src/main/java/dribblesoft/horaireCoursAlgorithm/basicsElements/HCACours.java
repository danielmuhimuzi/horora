package dribblesoft.horaireCoursAlgorithm.basicsElements;

import dribblesoft.DataRepresntation.DataModel.ContrainteClasse;
import dribblesoft.DataRepresntation.DataModel.ContrainteCours;
import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DataRepresntation.Utility.Paire;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.flyWeight.FlyWeight;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.value.ObservableNumberValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.Objects;

public class HCACours {
    private final ReadOnlyIntegerWrapper idCours = new ReadOnlyIntegerWrapper(0);
    private final ReadOnlyIntegerWrapper prof = new ReadOnlyIntegerWrapper(0);
    private final ReadOnlyIntegerWrapper classe = new ReadOnlyIntegerWrapper(0);
    private final ReadOnlyIntegerWrapper serialId = new ReadOnlyIntegerWrapper(0);
    private final ReadOnlyIntegerWrapper idTroncCommun = new ReadOnlyIntegerWrapper(0);
    private final ReadOnlyIntegerWrapper nbrHCons = new ReadOnlyIntegerWrapper(0);

    private final ObservableList<Integer> classes = FXCollections.observableArrayList();
    private boolean synchronizable;
    private Paire<Integer, Integer> syncKey;
    private String string;

    public HCACours(Cours cours, int serialId) throws DatabaseAccessException, TriggerException {
        this.idCours.set(cours.getId());
        this.prof.set(cours.getProf().getValeur());
        this.classe.set(cours.getClasse().getValeur());
        this.serialId.set(serialId);
        this.createTroncCommun(cours);
        this.createContrainteCours(cours);
        this.string = cours.getNom().getValeur();
        this.string = this.string + " prof : " + cours.getProf().getValeur();
        this.string = this.string + " classe : " + cours.getClasse().getValeur();
    }

    private void createTroncCommun(Cours cours) throws DatabaseAccessException, TriggerException {
        ContrainteClasse troncCommun = (ContrainteClasse) FlyWeight.getFlyWeight(FlyWeight.TRONC_COMMUN).get(cours.getId());
        if (troncCommun == null) {
            this.classes.add(cours.getClasse().getValeur());
            this.synchronizable = false;
        } else {
            this.idTroncCommun.set(troncCommun.getId());
            this.synchronizable = true;
            this.syncKey = new Paire<>(this.serialId.get(), this.idTroncCommun.get());
            this.classes.addAll(troncCommun.getListClasse());
        }
    }

    private void createContrainteCours(Cours cours) throws DatabaseAccessException, TriggerException {
        ContrainteCours contrainteCours = cours.getContrCours();
        this.nbrHCons.set(contrainteCours.getNbrHeuresCons().getValeur());
    }

    public ReadOnlyIntegerProperty idCoursProperty() {
        return this.idCours.getReadOnlyProperty();
    }

    public ReadOnlyIntegerProperty profProperty() {
        return this.prof.getReadOnlyProperty();
    }

    public ReadOnlyIntegerProperty classeProperty() {
        return this.classe.getReadOnlyProperty();
    }

    public ReadOnlyIntegerProperty serialIdProperty() {
        return this.serialId.getReadOnlyProperty();
    }

    public ReadOnlyIntegerProperty idTroncCommunProperty() {
        return this.idTroncCommun.getReadOnlyProperty();
    }

    public ReadOnlyIntegerProperty nbrHConsProperty() {
        return this.nbrHCons.getReadOnlyProperty();
    }

    public ObservableList<Integer> listClasses() {
        return FXCollections.unmodifiableObservableList(this.classes);
    }

    public boolean isSynchronizable() {
        return this.synchronizable;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || this.getClass() != o.getClass()) return false;
        HCACours comp = (HCACours) o;
        return this.idCours.isEqualTo((ObservableNumberValue) comp.idCours).get()
                && this.serialId.isEqualTo((ObservableNumberValue) comp.serialId).get();
    }

    public boolean equalsInRegardToProf(HCACours comp) {
        if (this == comp) return true;
        if (comp == null || comp.getClass() != this.getClass()) return false;
        if (this.synchronizable && comp.synchronizable) {
            return Objects.equals(this.syncKey, comp.syncKey);
        }
        return this.equals(comp);
    }

    public Paire<Integer, Integer> getSyncKey() {
        return this.syncKey;
    }

    @Override
    public int hashCode() {
        if (this.isSynchronizable()) {
            return Objects.hash(this.syncKey);
        }
        return Objects.hash(this.idCours.get(), this.serialId.get());
    }

    @Override
    public String toString() {
        return this.string;
    }
}