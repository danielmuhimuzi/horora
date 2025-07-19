package dribblesoft.horaireCoursAlgorithm.heavyComponents;

import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.flyWeight.FlyWeight;
import dribblesoft.horaireCoursAlgorithm.basicsElements.HCABasicElement;
import dribblesoft.horaireCoursAlgorithm.basicsElements.HCACoursClassView;
import dribblesoft.horaireCoursAlgorithm.basicsElements.HCACoursProfView;
import javafx.collections.FXCollections;
import javafx.collections.ObservableMap;

import java.util.*;

public class HCAProfsSet {
    private final ObservableMap<Integer, HCAProf> listProfs = FXCollections.observableMap(new TreeMap<>());
    private final HashSet<HCACoursProfView> listCours = new HashSet<>();
    private final PriorityQueue<HCACoursProfView> coursQueue;
    private int nbrJours = 0;

    private static HCAProfsSet instance;

    private HCAProfsSet(Collection<HCADegre> degres) throws DatabaseAccessException, TriggerException {
        this.createListProfs();
        this.createListCours(degres);
        this.coursQueue = new PriorityQueue<>((x, y) -> y.basicElement().compareTo(x.basicElement()));
        this.coursQueue.addAll(this.listCours);
    }

    private void createListProfs() throws DatabaseAccessException, TriggerException {
        for (int idProf : FlyWeight.getFlyWeight(FlyWeight.PROF).getKeys()) {
            HCAProf prof = new HCAProf(idProf);
            this.listProfs.put(idProf, prof);
            if (this.nbrJours == 0) {
                this.nbrJours = prof.getNbrJours();
            }
        }
    }

    private void createListCours(Collection<HCADegre> degres) {
        for (HCADegre degre : degres) {
            for (HCACoursClassView cours : degre.getListCours()) {
                int idPr = cours.basicElement().getCours().profProperty().get();
                HCACoursProfView cPr = new HCACoursProfView(cours.basicElement());

                if (this.listCours.add(cPr)) {
                    this.listProfs.get(idPr).addCours(cPr);

                    cPr.basicElement().placedProperty().addListener((obs, oldV, newV) -> {
                        if (oldV) {
                            this.coursQueue.add(cPr);
                        }
                    });
                }
            }
        }
    }

    public static void setConstructorArg(Collection<HCADegre> collection) throws DatabaseAccessException, TriggerException {
        if (instance == null) {
            instance = new HCAProfsSet(collection);
        }
    }

    public static HCAProfsSet getInstance() {
        return instance;
    }

    public int getNbrJours() {
        return this.nbrJours;
    }

    public HCAProf getProf(int idPr) {
        return this.listProfs.get(idPr);
    }

    public ArrayList<HCACoursProfView> getListCours() {
        return new ArrayList<>(this.listCours);
    }

    public PriorityQueue<HCACoursProfView> getCoursQueue() {
        return this.coursQueue;
    }

    public ObservableMap<Integer, HCAProf> getListProf() {
        return this.listProfs;
    }

    public HCACoursProfView convertToCoursProfView(HCABasicElement element) {
        for (HCACoursProfView coursPr : this.listCours) {
            if (element.getCours().equalsInRegardToProf(coursPr.basicElement().getCours())) {
                return coursPr;
            }
        }
        return null;
    }

    public void removeFromJournee(int journee, HCABasicElement element) {
        int idPr = element.getCours().profProperty().get();
        this.listProfs.get(idPr).removeFromJournee(journee, element);
    }
}