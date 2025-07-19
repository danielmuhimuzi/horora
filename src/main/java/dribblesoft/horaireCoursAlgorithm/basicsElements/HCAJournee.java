package dribblesoft.horaireCoursAlgorithm.basicsElements;

import dribblesoft.DataRepresntation.Utility.Paire;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.ObservableMap;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class HCAJournee {
    private final int id;
    private final int size;
    private int classe;
    private int prof;
    private boolean disponible;
    private final ReadOnlyIntegerWrapper freeSize;
    private final ObservableList<HCABasicElement> children;
    private final ObservableMap<Integer, Paire<ReadOnlyBooleanWrapper, BooleanProperty>> cellsStatus;
    private final ObservableMap<Integer, BooleanProperty> profShiftStatus;

    public HCAJournee(int id, int size) {
        this.id = id;
        this.size = size;
        this.freeSize = new ReadOnlyIntegerWrapper(size);
        this.children = FXCollections.observableArrayList();
        this.cellsStatus = FXCollections.observableMap(new TreeMap<>());
        this.profShiftStatus = FXCollections.observableMap(new TreeMap<>());
        this.createChildrenListener();
    }

    public int getId() {
        return this.id;
    }

    public int getSize() {
        return this.size;
    }

    public int getClasse() {
        return this.classe;
    }

    public void setClasse(int classe) {
        this.classe = classe;
    }

    public int getProf() {
        return this.prof;
    }

    public void setProf(int prof) {
        this.prof = prof;
    }

    public boolean isDisponible() {
        return this.disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    public int getFreeSize() {
        return this.freeSize.get();
    }

    public ReadOnlyIntegerProperty freeSizeProperty() {
        return this.freeSize.getReadOnlyProperty();
    }

    public void putCell(int indice, boolean disponible) {
        ReadOnlyBooleanWrapper isDispo = new ReadOnlyBooleanWrapper(disponible);
        SimpleBooleanProperty isOccupied = new SimpleBooleanProperty(false);
        this.cellsStatus.put(indice, new Paire<>(isDispo, isOccupied));
        isOccupied.addListener((obs, oldV, newV) -> {
            int fs = this.freeSize.get();
            if (!newV) {
                this.freeSize.set(fs + 1);
            } else {
                this.freeSize.set(fs - 1);
            }
        });
    }

    public Paire<Boolean, Boolean> checkCellStatus(int indice) {
        boolean first = this.cellsStatus.get(indice).getFirst().get();
        boolean last = this.cellsStatus.get(indice).getLast().get();
        return new Paire<>(first, last);
    }

    public ObservableList<HCABasicElement> getChildren() {
        return this.children;
    }

    public HCABasicElement traverseCell(int indiceCell) {
        for (HCABasicElement element : this.children) {
            if (element.traverseCell(indiceCell)) {
                return element;
            }
        }
        return null;
    }

    public BooleanProperty occupiedProperty(int indice) {
        return this.cellsStatus.get(indice).getLast();
    }

    public void setProfShiftStatus(int indice, boolean status) {
        this.profShiftStatus.put(indice, new SimpleBooleanProperty(status));
    }

    public boolean getProfShiftStatus(int indice) {
        return this.profShiftStatus.get(indice).get();
    }

    private void createChildrenListener() {
        this.children.addListener(new ListChangeListener<HCABasicElement>() {
            @Override
            public void onChanged(Change<? extends HCABasicElement> change) {
                while (change.next()) {
                    if (change.wasAdded()) {
                        List<? extends HCABasicElement> added = change.getAddedSubList();
                        for (HCABasicElement element : added) {
                            int debut = element.getLocation().getDebut();
                            int fin = element.getLocation().getFin();
                            if (debut == 0 || fin == 0) continue;
                            int i = debut;
                            while (i <= fin) {
                                cellsStatus.get(i).getLast().set(true);
                                i++;
                            }
                        }
                    }
                    if (change.wasRemoved()) {
                        List<? extends HCABasicElement> removed = change.getRemoved();
                        for (HCABasicElement element : removed) {
                            int debut = element.getLocation().getDebut();
                            int fin = element.getLocation().getFin();
                            if (debut != 0 && fin != 0) {
                                int i = debut;
                                while (i <= fin) {
                                    cellsStatus.get(i).getLast().set(false);
                                    i++;
                                }
                            }
                        }
                    }
                }
            }
        });
    }

    public void deleteFromJournee(HCABasicElement element) {
        this.children.remove(element);
    }

    @Override
    public String toString() {
        StringBuilder retour = new StringBuilder();
        for (Map.Entry<Integer, Paire<ReadOnlyBooleanWrapper, BooleanProperty>> entry : this.cellsStatus.entrySet()) {
            retour.append(entry.getKey()).append(" : occupé : ").append(entry.getValue().getLast().get()).append("\t");
        }
        return retour.toString();
    }
}