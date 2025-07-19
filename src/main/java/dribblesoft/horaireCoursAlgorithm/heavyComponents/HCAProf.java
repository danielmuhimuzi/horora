package dribblesoft.horaireCoursAlgorithm.heavyComponents;

import dribblesoft.DataRepresntation.Horaire_Cours.Day;
import dribblesoft.DataRepresntation.Horaire_Cours.HoraireProf;
import dribblesoft.DataRepresntation.Horaire_Cours.Hour;
import dribblesoft.DataRepresntation.Horaire_Cours.StructHoraireCours;
import dribblesoft.DataRepresntation.Utility.Paire;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.flyWeight.FlyWeight;
import dribblesoft.horaireCoursAlgorithm.basicsElements.HCABasicElement;
import dribblesoft.horaireCoursAlgorithm.basicsElements.HCACoursProfView;
import dribblesoft.horaireCoursAlgorithm.basicsElements.HCAJournee;
import javafx.beans.Observable;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.ObservableMap;
import javafx.util.Callback;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.TreeMap;

public class HCAProf {
    private final int id;
    private final ObservableMap<Integer, HCAJournee> listJournee;
    private final ObservableList<HCACoursProfView> listCours;

    public HCAProf(int prof) throws DatabaseAccessException, TriggerException {
        this.id = prof;
        this.listJournee = FXCollections.observableMap(new TreeMap<>());

        Callback<HCACoursProfView, Observable[]> callback = new Callback<>() {
            @Override
            public Observable[] call(HCACoursProfView elem) {
                return new Observable[]{elem.basicElement().getLocationChangeTracker()};
            }
        };

        this.listCours = FXCollections.observableArrayList(callback);

        this.listCours.addListener(new ListChangeListener<>() {
            @Override
            public void onChanged(Change<? extends HCACoursProfView> change) {
                while (change.next()) {
                    if (!change.wasUpdated()) continue;
                    int i = change.getFrom();
                    int j = change.getTo();
                    for (int k = i; k < j; k++) {
                        HCACoursProfView cours = change.getList().get(k);
                        int indiceJournee = cours.basicElement().getLocation().getJournee();
                        if (indiceJournee != 0) {
                            listJournee.get(indiceJournee).getChildren().add(cours.basicElement());
                            cours.basicElement().setPlaced(true);
                        } else {
                            cours.basicElement().setPlaced(false);
                        }
                    }
                }
            }
        });

        this.buildListJournees();
    }

    public int getId() {
        return this.id;
    }

    public ObservableMap<Integer, HCAJournee> getListJournee() {
        return FXCollections.unmodifiableObservableMap(this.listJournee);
    }

    public ObservableList<HCACoursProfView> getListCours() {
        return FXCollections.unmodifiableObservableList(this.listCours);
    }

    public void addCours(HCACoursProfView... cours) {
        this.listCours.addAll(Arrays.asList(cours));
    }

    public boolean isDisponible(int indiceJournee) {
        return this.listJournee.get(indiceJournee).isDisponible();
    }

    public int getSize(int journee) {
        HCAJournee j = this.listJournee.get(journee);
        if (j == null) {
            return 0;
        }
        return j.getSize();
    }

    public int getFreeSize(int indiceJournee) {
        return this.listJournee.get(indiceJournee).getFreeSize();
    }

    public int getNbrJours() {
        return this.listJournee.size();
    }

    public int getJourneeRandomly() {
        ArrayList<Integer> journees = new ArrayList<>(this.listJournee.keySet());
        Collections.shuffle(journees);
        return journees.get(0);
    }

    public ReadOnlyIntegerProperty getFreeSizeProperty(int indiceJournee) {
        return this.listJournee.get(indiceJournee).freeSizeProperty();
    }

    public Paire<Boolean, Boolean> getCellStatus(int indiceJournee, int cell) {
        return this.listJournee.get(indiceJournee).checkCellStatus(cell);
    }

    public HCABasicElement getCoursIfTraverseCell(int indiceCell, int indiceJournee) {
        return this.listJournee.get(indiceJournee).traverseCell(indiceCell);
    }

    public ObservableList<HCABasicElement> getChildren(int indiceJournee) {
        return FXCollections.unmodifiableObservableList(this.listJournee.get(indiceJournee).getChildren());
    }

    public HCAJournee getJournee(int indice) {
        return this.listJournee.get(indice);
    }

    private void buildListJournees() throws DatabaseAccessException, TriggerException {
        HoraireProf hp = (HoraireProf) FlyWeight.getFlyWeight(FlyWeight.HORAIRE_PROF).get(this.id);
        StructHoraireCours struct = hp.getStruct();

        int lundi = struct.getLundi().getValeur();
        HCAJournee jLundi = new HCAJournee(1, lundi);
        jLundi.setClasse(this.id);
        this.listJournee.put(1, jLundi);

        int mardi = struct.getMardi().getValeur();
        HCAJournee jMardi = new HCAJournee(2, mardi);
        jMardi.setClasse(this.id);
        this.listJournee.put(2, jMardi);

        int mercredi = struct.getMercredi().getValeur();
        HCAJournee jMercredi = new HCAJournee(3, mercredi);
        jMercredi.setClasse(this.id);
        this.listJournee.put(3, jMercredi);

        int jeudi = struct.getJeudi().getValeur();
        HCAJournee jJeudi = new HCAJournee(4, jeudi);
        jJeudi.setClasse(this.id);
        this.listJournee.put(4, jJeudi);

        int vendredi = struct.getVendredi().getValeur();
        HCAJournee jVendredi = new HCAJournee(5, vendredi);
        jVendredi.setClasse(this.id);
        this.listJournee.put(5, jVendredi);

        int samedi = struct.getSamedi().getValeur();
        if (samedi != 0) {
            HCAJournee jSamedi = new HCAJournee(6, samedi);
            jSamedi.setClasse(this.id);
            this.listJournee.put(6, jSamedi);
        }

        for (Day day : hp.getKernel().getChildren()) {
            HCAJournee journee = this.listJournee.get(day.getIndice() + 1);
            journee.setDisponible(day.isDisponible());
            for (Hour hour : day.getChildren()) {
                int indice = hour.getIndice() + 1;
                journee.putCell(indice, hour.isDisponible());
            }
        }
    }

    public void removeFromJournee(int journee, HCABasicElement element) {
        for (HCACoursProfView cours : this.listCours) {
            if (element.getCours().equalsInRegardToProf(cours.basicElement().getCours())) {
                this.listJournee.get(journee).deleteFromJournee(cours.basicElement());
                return;
            }
        }
    }
}