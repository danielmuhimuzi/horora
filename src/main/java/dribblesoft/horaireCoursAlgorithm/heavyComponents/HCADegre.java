package dribblesoft.horaireCoursAlgorithm.heavyComponents;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Classe.Degre;
import dribblesoft.DataRepresntation.DataModel.ContrainteCours;
import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.flyWeight.FlyWeight;
import dribblesoft.horaireCoursAlgorithm.basicsElements.HCABasicElement;
import dribblesoft.horaireCoursAlgorithm.basicsElements.HCACours;
import dribblesoft.horaireCoursAlgorithm.basicsElements.HCACoursClassView;
import dribblesoft.horaireCoursAlgorithm.utility.HCASynchronizer;
import javafx.beans.Observable;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.ObservableMap;
import javafx.util.Callback;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;
import java.util.stream.Collectors;

public class HCADegre {
    private final Degre degre;
    private ObservableMap<Integer, HCAClasse> listClasses;
    private ObservableList<HCACoursClassView> listCours;
    private PriorityQueue<HCACoursClassView> coursQueue;
    private final HCASynchronizer synchronizer;

    private int nombreJours;

    public HCADegre(Degre degre) throws DatabaseAccessException, TriggerException {
        this.degre = degre;

        this.createListClassesAndCours();
        this.createQueue();
        this.synchronizer = new HCASynchronizer();
        this.synchronizeCourses();
    }

    public ObservableMap<Integer, HCAClasse> getListClasses() {
        return FXCollections.unmodifiableObservableMap(this.listClasses);
    }

    public ObservableList<HCACoursClassView> getListCours() {
        return FXCollections.unmodifiableObservableList(this.listCours);
    }

    public PriorityQueue<HCACoursClassView> getCoursQueue() {
        return this.coursQueue;
    }

    public HCAClasse getClasse(int key) {
        return this.listClasses.get(key);
    }

    public ObservableList<HCAClasse> getClasses(List<Integer> idClasses) {
        ObservableList<HCAClasse> retour = FXCollections.observableArrayList();

        for (int idCl : idClasses)
            retour.add(this.listClasses.get(idCl));

        return FXCollections.unmodifiableObservableList(retour);
    }

    public Degre getDegre() {
        return degre;
    }

    public int getJourneeRandomly() {
        ArrayList<HCAClasse> values = new ArrayList<>(this.listClasses.values());
        Collections.shuffle(values);
        HCAClasse classe = values.get(0);
        return classe.getJourneeRandomly();
    }

    private void createListClassesAndCours() throws DatabaseAccessException, TriggerException {
        this.listClasses = FXCollections.observableHashMap();

        Callback<HCACoursClassView, Observable[]> callback = new Callback<>() {
            @Override
            public Observable[] call(HCACoursClassView elem) {
                return new Observable[] { elem.basicElement().getLocationChangeTracker() };
            }
        };

        this.listCours = FXCollections.observableArrayList(callback);

        for (BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.CLASSE).getValues()) {
            Classe classe = (Classe) base;

            if (classe.getDegre().getValeur().equals(this.degre)) {
                HCAClasse hcaClasse = new HCAClasse(classe);
                this.nombreJours = hcaClasse.getNbrJours();
                this.listClasses.put(classe.getId(), hcaClasse);

                for (BaseDataModel base1 : FlyWeight.getFlyWeight(FlyWeight.COURS).getForEach(classe.getListeCours())) {
                    Cours cours = (Cours) base1;
                    ContrainteCours ctrCours = cours.getContrCours();
                    int nbrCours = ctrCours.getNbrHeures().getValeur() / ctrCours.getNbrHeuresCons().getValeur();

                    for (int i = 1; i <= nbrCours; i++) {
                        HCACours hcac = new HCACours(cours, i);
                        HCABasicElement element = new HCABasicElement(hcac);
                        HCACoursClassView coursCV = new HCACoursClassView(element);
                        this.listClasses.get(classe.getId()).addCours(coursCV);
                        this.listCours.add(coursCV);
                    }
                }
            }
        }
    }

    private void createQueue() {
        this.coursQueue = new PriorityQueue<>((x, y) -> y.basicElement().compareTo(x.basicElement()));
        this.coursQueue.addAll(listCours);
    }

    public int getNombreJours() {
        return this.nombreJours;
    }

    public int getJourneeSize(int indiceJournee, List<Integer> classes) {
        ArrayList<HCAClasse> listCl = classes.stream().map(idCl -> listClasses.get(idCl)).collect(Collectors.toCollection(ArrayList::new));

        List<Integer> sizes = listCl.stream().map(cl -> cl.getSize(indiceJournee)).toList();

        return Collections.min(sizes);
    }

    private void synchronizeCourses() {
        this.synchronizer.synchronize(this.getListCours());
    }

    public HCASynchronizer getSynchronizer() {
        return synchronizer;
    }

    public HCACoursClassView convertToCoursClassView(HCABasicElement element) {
        for (HCACoursClassView coursCl : this.listCours)
            if (element.getCours().equals(coursCl.basicElement().getCours())
                    && element.getCours().classeProperty().get() == coursCl.basicElement().getCours()
                    .classeProperty().get())
                return coursCl;

        return null;
    }

    public void removeFromJournee(int journee, HCABasicElement element) {
        for (int idCl : element.getCours().listClasses())
            this.listClasses.get(idCl).removeFromJournee(journee, element);
    }
}