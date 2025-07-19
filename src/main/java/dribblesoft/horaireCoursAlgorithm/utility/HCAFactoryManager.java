package dribblesoft.horaireCoursAlgorithm.utility;

import dribblesoft.DataRepresntation.DataModel.Classe.Degre;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.horaireCoursAlgorithm.heavyComponents.HCAClasse;
import dribblesoft.horaireCoursAlgorithm.heavyComponents.HCADegre;
import dribblesoft.horaireCoursAlgorithm.heavyComponents.HCAProfsSet;
import dribblesoft.horaireCoursAlgorithm.strategy.HCAPlageBuilder;
import dribblesoft.horaireCoursAlgorithm.strategy.HCAPlageExtractor;
import dribblesoft.horaireCoursAlgorithm.strategy.HCAShift;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

public class HCAFactoryManager {
    private final TreeMap<Degre, HCADegre> degreMap;
    private HCAShift shift;
    private HCAPlageBuilder builder;
    private HCAPlageExtractor extractor;
    private HCAProfsSet profsSet;
    private HCAPlageComparator plageComparator;

    private static HCAFactoryManager instance;

    private HCAFactoryManager() throws DatabaseAccessException, TriggerException {
        this.degreMap = new TreeMap<>();
        this.initialize();
    }

    private void initialize() throws DatabaseAccessException, TriggerException {
        for (Degre dg : Degre.values()) {
            HCADegre degre = HCADegreManager.getInstance().getHCADegre(dg);
            this.degreMap.put(dg, degre);
        }

        HCAProfsSet.setConstructorArg(this.degreMap.values());
        this.profsSet = HCAProfsSet.getInstance();
        this.plageComparator = HCAPlageComparator.getInstance();

        this.extractor = new HCAPlageExtractor();
        this.builder = new HCAPlageBuilder();
        this.builder.setExtractor(this.extractor);
        this.builder.setProfSet(this.profsSet);

        this.shift = new HCAShift();
        this.shift.setBuilder(this.builder);
        this.shift.setProfSet(this.profsSet);
    }

    public HCADegre getDegre(Degre degre) {
        return this.degreMap.get(degre);
    }

    public HCAPlageExtractor getExtractor() {
        return this.extractor;
    }

    public HCAPlageBuilder getBuilder() {
        return this.builder;
    }

    public HCAShift getShift() {
        return this.shift;
    }

    public HCAProfsSet getProfsSet() {
        return this.profsSet;
    }

    public int getNbrJours(List<Integer> classes) {
        for (HCADegre degre : this.degreMap.values()) {
            if (degre.getListClasses().keySet().containsAll(classes)) {
                return degre.getNombreJours();
            }
        }
        return 0;
    }

    public int getJourneeSize(int indiceJournee, List<Integer> classes) {
        for (HCADegre degre : this.degreMap.values()) {
            if (degre.getListClasses().keySet().containsAll(classes)) {
                return degre.getJourneeSize(indiceJournee, classes);
            }
        }
        return 0;
    }

    public HCAClasse getClasse(int id) {
        for (HCADegre degre : this.degreMap.values()) {
            if (degre.getListClasses().containsKey(id)) {
                return degre.getClasse(id);
            }
        }
        return null;
    }

    public HCADegre getDegre(int id) {
        for (HCADegre degre : this.degreMap.values()) {
            if (degre.getListClasses().containsKey(id)) {
                return degre;
            }
        }
        return null;
    }

    public HCADegre getDegre(List<Integer> ids) {
        for (HCADegre degre : this.degreMap.values()) {
            if (degre.getListClasses().keySet().containsAll(ids)) {
                return degre;
            }
        }
        return null;
    }

    public ArrayList<HCAClasse> getClasses(List<Integer> ids) {
        ArrayList<HCAClasse> classes = new ArrayList<>();
        for (HCADegre degre : this.degreMap.values()) {
            if (degre.getListClasses().keySet().containsAll(ids)) {
                for (int id : ids) {
                    classes.add(degre.getClasse(id));
                }
            }
        }
        return classes;
    }

    public HCAPlageComparator getPlageComparator() {
        return this.plageComparator;
    }

    public static HCAFactoryManager getInstance() throws DatabaseAccessException, TriggerException {
        if (instance == null) {
            instance = new HCAFactoryManager();
            instance.extractor.setManager(instance);
            instance.builder.setManager(instance);
            instance.builder.createKeys();
            instance.builder.rechercheExhaustiveDesPlages();
            instance.shift.setManager(instance);
        }
        return instance;
    }
}