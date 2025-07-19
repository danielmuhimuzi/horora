package dribblesoft.horaireExamenAlgorithm.heavyComponents;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.Utility.SessionExamen;
import dribblesoft.DataRepresntation.Utility.StatutExamen;
import dribblesoft.DataRepresntation.horaireExamen.ECours;
import dribblesoft.DataRepresntation.horaireExamen.HoraireExamenClasse;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.flyWeight.FlyWeight;
import dribblesoft.horaireExamenAlgorithm.basics.HEACours;
import dribblesoft.horaireExamenAlgorithm.utility.HEASynchronizer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

public class HEAClassesSet {
    private HashMap<Integer, HEAClasse> classesMap;
    private ArrayList<HEACours> listCours;
    private final int session;
    private final HEASynchronizer synch;
    private final HashSet<HEACours> placedCourses;
    private final HashSet<HEACours> blocusCourses;
    private final HashSet<HEACours> majorCourses;
    private final HashSet<HEACours> minorCourses;

    private static HEAClassesSet s1;
    private static HEAClassesSet s2;

    private HEAClassesSet(int session) throws DatabaseAccessException, TriggerException {
        this.session = session;
        this.synch = HEASynchronizer.getInstance();
        this.placedCourses = new HashSet<>();
        this.blocusCourses = new HashSet<>();
        this.majorCourses = new HashSet<>();
        this.minorCourses = new HashSet<>();

        this.createClasseMap();
        this.createListCours();
        this.synchronize();
    }

    private void createClasseMap() throws DatabaseAccessException, TriggerException {
        this.classesMap = new HashMap<>();
        if (this.session == SessionExamen.PREMIER_SEMESTRE) {
            for (BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.HORAIRE_EX_CL_S1).getValues()) {
                HEAClasse classe = new HEAClasse((HoraireExamenClasse) base);
                this.classesMap.put(classe.getId(), classe);
            }
        } else {
            for (BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.HORAIRE_EX_CL_S2).getValues()) {
                HEAClasse classe = new HEAClasse((HoraireExamenClasse) base);
                this.classesMap.put(classe.getId(), classe);
            }
        }
    }

    private void createListCours() {
        this.listCours = new ArrayList<>();
        for (HEAClasse classe : this.classesMap.values()) {
            this.listCours.addAll(classe.getListCours());
            for (HEACours cours : classe.getListCours()) {
                ECours eCours = cours.getECours();
                if (eCours.isPlaced()) {
                    this.placedCourses.add(cours);
                } else if (eCours.getStatutEx() == StatutExamen.ORDINAIRE) {
                    switch (eCours.getImportance()) {
                        case BLOCUS:
                            this.blocusCourses.add(cours);
                            break;
                        case MAJEUR:
                            this.majorCourses.add(cours);
                            break;
                        case MINEUR:
                            this.minorCourses.add(cours);
                            break;
                    }
                }
            }
        }
    }

    private void synchronize() {
        this.synch.synchronize(this.listCours);
    }

    public HashMap<Integer, HEAClasse> getClassesMap() {
        return this.classesMap;
    }

    public ArrayList<HEACours> getListCours() {
        return this.listCours;
    }

    public HashSet<HEACours> getPlacedCourses() {
        return this.placedCourses;
    }

    public HashSet<HEACours> getBlocusCourses() {
        return this.blocusCourses;
    }

    public HashSet<HEACours> getMajorCourses() {
        return this.majorCourses;
    }

    public HashSet<HEACours> getMinorCourses() {
        return this.minorCourses;
    }

    public static HEAClassesSet getInstance(int session) throws DatabaseAccessException, TriggerException {
        if (session == SessionExamen.PREMIER_SEMESTRE) {
            if (s1 == null) {
                s1 = new HEAClassesSet(1);
            }
            return s1;
        } else {
            if (s2 == null) {
                s2 = new HEAClassesSet(2);
            }
            return s2;
        }
    }
}