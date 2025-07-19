package dribblesoft.horaireExamenAlgorithm.heavyComponents;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DataRepresntation.Utility.Paire;
import dribblesoft.DataRepresntation.Utility.StatutExamen;
import dribblesoft.DataRepresntation.horaireExamen.*;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.flyWeight.FlyWeight;
import dribblesoft.horaireExamenAlgorithm.basics.HEACours;
import dribblesoft.horaireExamenAlgorithm.basics.HEAJournee;
import javafx.beans.Observable;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.ObservableMap;
import javafx.util.Callback;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.TreeMap;

public class HEAClasse {
    private final int id;
    private ObservableList<HEACours> listCours;
    private ObservableMap<DayEx, HEAJournee> listJournees;
    private ArrayList<HEAJournee> journees;
    private HashMap<ECours, Paire<DayEx, Integer>> selected;
    private final HoraireExamenClasse horaire;

    public HEAClasse(HoraireExamenClasse horaire) throws DatabaseAccessException, TriggerException {
        this.horaire = horaire;
        this.id = horaire.getId();
        this.createListeJournees();
        this.createSelectedMap();
        this.createListCours();
        this.processSelectedMap();
    }

    private void createSelectedMap() {
        this.selected = new HashMap<>();
        for (HEComponent comp : this.horaire.getKernel().getChildren().values()) {
            DayEx day = (DayEx) comp;
            if (!day.isDisponibility() || day.isBlocus()) continue;
            for (HEComponent comp2 : day.getChildren().values()) {
                CellEx cell = (CellEx) comp2;
                ECours eCours = cell.getCours();
                Paire<DayEx, Integer> paire = new Paire<>(day, cell.getIndice());
                if (eCours == null) continue;
                this.selected.put(eCours, paire);
            }
        }
    }

    private void createListCours() throws DatabaseAccessException, TriggerException {
        Callback<HEACours, Observable[]> callback = arg -> new Observable[]{arg.getLocation().getLocationChangeTracker()};
        this.listCours = FXCollections.observableArrayList(callback);

        this.listCours.addListener((ListChangeListener<? super HEACours>) change -> {
            while (change.next()) {
                if (!change.wasUpdated()) continue;
                int i = change.getFrom();
                int j = change.getTo();
                for (int k = i; k < j; k++) {
                    HEACours cours = this.listCours.get(k);
                    DayEx day = cours.getLocation().getDayEx();
                    if (day != null && this.listJournees.containsKey(day)) {
                        this.listJournees.get(day).getListCours().add(cours);
                    }
                }
            }
        });

        Classe classe = (Classe) FlyWeight.getFlyWeight(FlyWeight.CLASSE).get(this.id);
        for (BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.COURS).getForEach(classe.getListeCours())) {
            Cours cours = (Cours) base;
            HEACours exCours = new HEACours(cours);
            if (exCours.getECours().getStatutEx() != StatutExamen.ORDINAIRE) continue;
            if (this.selected.containsKey(exCours.getECours())) {
                exCours.getECours().setPlaced(true);
            }
            this.listCours.add(exCours);
        }
    }

    private void createListeJournees() {
        this.listJournees = FXCollections.observableMap(new TreeMap<>());
        this.journees = new ArrayList<>();
        for (HEComponent component : this.horaire.getKernel().getChildren().values()) {
            DayEx day = (DayEx) component;
            HEAJournee journee = new HEAJournee(day);
            this.listJournees.put(day, journee);
            this.journees.add(journee);
        }
    }

    private void processSelectedMap() {
        for (HEACours cours : this.listCours) {
            if (!this.selected.containsKey(cours.getECours())) continue;
            Paire<DayEx, Integer> paire = this.selected.get(cours.getECours());
            cours.getLocation().setLocation(paire.getFirst(), paire.getLast());
        }
    }

    public int getId() {
        return this.id;
    }

    public HoraireExamenClasse getHoraire() {
        return this.horaire;
    }

    public ObservableList<HEACours> getListCours() {
        return FXCollections.unmodifiableObservableList(this.listCours);
    }

    public ObservableMap<DayEx, HEAJournee> getListJournees() {
        return FXCollections.unmodifiableObservableMap(this.listJournees);
    }

    public ArrayList<HEAJournee> getJournees() {
        return this.journees;
    }
}