package dribblesoft.horaireCoursAlgorithm.strategy;

import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.flyWeight.FlyWeight;
import dribblesoft.horaireCoursAlgorithm.basicsElements.HCACoursProfView;
import dribblesoft.horaireCoursAlgorithm.heavyComponents.HCADegre;
import dribblesoft.horaireCoursAlgorithm.heavyComponents.HCAProfsSet;
import dribblesoft.horaireCoursAlgorithm.utility.HCAFactoryManager;
import dribblesoft.horaireCoursAlgorithm.utility.HCAPlage;
import javafx.collections.ObservableList;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;

public class HCASchedulerCore {
    private final HCAFactoryManager manager;
    private final HCAProfsSet profSet;
    private boolean terminated;
    private static HCASchedulerCore instance;

    private HCASchedulerCore() throws DatabaseAccessException, TriggerException {
        this.manager = HCAFactoryManager.getInstance();
        this.profSet = this.manager.getProfsSet();
    }

    public void createSchedule() throws DatabaseAccessException, TriggerException {
        System.out.println("Scheduler statted with : ");
        ArrayList<HCACoursProfView> listCours = new ArrayList<>(this.profSet.getCoursQueue());
        Collections.shuffle(listCours);
        long start = System.currentTimeMillis();

        while (!this.profSet.getCoursQueue().isEmpty()) {
            if (System.currentTimeMillis() - start > 600_000L) break;

            HCACoursProfView cours = this.profSet.getCoursQueue().poll();
            assert cours != null;
            int idCl = cours.basicElement().getCours().classeProperty().get();
            Classe.Degre dg = ((Classe) FlyWeight.getFlyWeight(2).get(idCl)).getDegre().getValeur();
            HCADegre degre = this.manager.getDegre(dg);

            HCAPlageExtractor extractor = this.manager.getExtractor();
            HCAPlageBuilder builder = this.manager.getBuilder();
            HCAShift shift = this.manager.getShift();

            this.placeCours(cours, builder, degre, extractor, shift);
        }

        this.terminated = this.profSet.getCoursQueue().isEmpty();
        System.out.println("Scheduler Terminated with : " + terminated);
    }

    private void placeCours(HCACoursProfView cours, HCAPlageBuilder builder, HCADegre degre,
                            HCAPlageExtractor extractor, HCAShift shift)
            throws DatabaseAccessException, TriggerException {
        if (!cours.basicElement().placedProperty().get())
            if(!this.directPlacement(cours, builder, extractor))
                this.shiftPlacement(cours, builder, extractor, shift, degre);
    }

    private boolean directPlacement(HCACoursProfView cours, HCAPlageBuilder builder,
                                    HCAPlageExtractor extractor)
            throws DatabaseAccessException, TriggerException {
        int nbrHeures = cours.basicElement().getCours().nbrHConsProperty().get();
        int prof = cours.basicElement().getCours().profProperty().get();
        ObservableList<Integer> classes = cours.basicElement().getCours().listClasses();

        HCAPlage plage = extractor.getRandomPlageForKey(prof, nbrHeures, classes);
        if (plage == null) return false;

        cours.basicElement().setLocation(plage);
        extractor.removePlages();

        int jour = plage.getJournee();
        builder.resetRequestor();
        builder.setRequestorParametors(jour, classes);

        return true;
    }

    private void shiftPlacement(HCACoursProfView cours, HCAPlageBuilder builder,
                                HCAPlageExtractor extractor, HCAShift shift, HCADegre degre)
            throws DatabaseAccessException, TriggerException {
        HashSet<HCACoursProfView> coursShif = shift.createSpace(cours);
        boolean placed = this.directPlacement(cours, builder, extractor);
        for (HCACoursProfView coursShift : coursShif) {
            this.placeCours(coursShift, builder, degre, extractor, shift);
        }
    }

    public static HCASchedulerCore getInstance() throws DatabaseAccessException, TriggerException {
        if (instance == null) {
            System.out.println("Scheduler core instance construction start");
            instance = new HCASchedulerCore();
            System.out.println("Scheduler core instancec created siuccessfully");
        }
        return instance;
    }

    public boolean isTerminated() {
        return this.terminated;
    }
}