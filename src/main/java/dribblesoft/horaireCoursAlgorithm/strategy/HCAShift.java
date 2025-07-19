package dribblesoft.horaireCoursAlgorithm.strategy;

import dribblesoft.DataRepresntation.Utility.Paire;
import dribblesoft.horaireCoursAlgorithm.basicsElements.HCABasicElement;
import dribblesoft.horaireCoursAlgorithm.basicsElements.HCACoursProfView;
import dribblesoft.horaireCoursAlgorithm.basicsElements.HCAJournee;
import dribblesoft.horaireCoursAlgorithm.heavyComponents.HCAClasse;
import dribblesoft.horaireCoursAlgorithm.heavyComponents.HCADegre;
import dribblesoft.horaireCoursAlgorithm.heavyComponents.HCAProf;
import dribblesoft.horaireCoursAlgorithm.heavyComponents.HCAProfsSet;
import dribblesoft.horaireCoursAlgorithm.utility.HCAFactoryManager;
import dribblesoft.horaireCoursAlgorithm.utility.HCAPlage;
import javafx.collections.ObservableList;

import java.util.*;

public class HCAShift {
    private HCAProfsSet profSet;
    private HCAPlageBuilder builder;
    private HCAFactoryManager manager;

    public HashSet<HCACoursProfView> createSpace(HCACoursProfView cours) {
        HCABasicElement coursToShift;
        ShiftPlageCreater shiftPlageCreator = new ShiftPlageCreater(cours, this.manager);
        PlageForShift plage = shiftPlageCreator.getPlage();
        int journee = plage.getJournee();
        int heuresCherchees = cours.basicElement().getCours().nbrHConsProperty().get();
        ObservableList<Integer> listClasses = cours.basicElement().getCours().listClasses();
        ArrayList<HCAClasse> classes = this.manager.getClasses(listClasses);
        HCAProf prof = this.profSet.getProf(plage.getProf());

        int heuresDispo = 0;
        int indice = plage.getDebut();
        while (heuresDispo < heuresCherchees) {
            if (indice > prof.getSize(journee)) break;
            coursToShift = prof.getCoursIfTraverseCell(indice, journee);
            if (coursToShift == null) {
                ++heuresDispo;
                ++indice;
            } else {
                heuresDispo += coursToShift.getCours().nbrHConsProperty().get();
                indice = coursToShift.getLocation().finProperty().get() + 1;
                this.manager.getDegre(coursToShift.getCours().listClasses()).removeFromJournee(journee, coursToShift);
                this.profSet.removeFromJournee(journee, coursToShift);
                coursToShift.setLocation(new HCAPlage(new ArrayList<>()));
            }
        }

        if (heuresDispo < heuresCherchees) {
            indice = plage.getDebut() - 1;
            while (heuresDispo < heuresCherchees) {
                coursToShift = prof.getCoursIfTraverseCell(indice, journee);
                if (coursToShift == null) {
                    ++heuresDispo;
                    --indice;
                } else {
                    heuresDispo += coursToShift.getCours().nbrHConsProperty().get();
                    indice = coursToShift.getLocation().debutProperty().get() - 1;
                    this.manager.getDegre(coursToShift.getCours().listClasses()).removeFromJournee(journee, coursToShift);
                    this.profSet.removeFromJournee(journee, coursToShift);
                    coursToShift.setLocation(new HCAPlage(new ArrayList<>()));
                }
            }
        }

        for (HCAClasse classe : classes) {
            HCABasicElement coursToShift2;
            heuresDispo = 0;
            int indice2 = plage.getDebut();
            while (heuresDispo < heuresCherchees) {
                if (indice2 > classe.getSize(journee)) break;
                coursToShift2 = classe.getCoursIfTraverseCell(indice2, journee);
                if (coursToShift2 == null) {
                    ++heuresDispo;
                    ++indice2;
                } else {
                    heuresDispo += coursToShift2.getCours().nbrHConsProperty().get();
                    indice2 = coursToShift2.getLocation().finProperty().get() + 1;
                    this.manager.getDegre(coursToShift2.getCours().listClasses()).removeFromJournee(journee, coursToShift2);
                    this.profSet.removeFromJournee(journee, coursToShift2);
                    coursToShift2.setLocation(new HCAPlage(new ArrayList<>()));
                }
            }

            if (heuresDispo < heuresCherchees) {
                indice2 = plage.getDebut() - 1;
                while (heuresDispo < heuresCherchees) {
                    coursToShift2 = classe.getCoursIfTraverseCell(indice2, journee);
                    if (coursToShift2 == null) {
                        ++heuresDispo;
                        --indice2;
                    } else {
                        heuresDispo += coursToShift2.getCours().nbrHConsProperty().get();
                        indice2 = coursToShift2.getLocation().debutProperty().get() - 1;
                        this.manager.getDegre(coursToShift2.getCours().listClasses()).removeFromJournee(journee, coursToShift2);
                        this.profSet.removeFromJournee(journee, coursToShift2);
                        coursToShift2.setLocation(new HCAPlage(new ArrayList<>()));
                    }
                }
            }
        }

        this.builder.resetRequestor();
        this.builder.setRequestorParametors(journee, listClasses);
        return plage.listCours;
    }

    public void setBuilder(HCAPlageBuilder builder) {
        this.builder = builder;
    }

    public void setProfSet(HCAProfsSet profSet) {
        this.profSet = profSet;
    }

    public void setManager(HCAFactoryManager manager) {
        this.manager = manager;
    }

    private static class PlageForShift extends HCAPlage {
        private final HashSet<HCACoursProfView> listCours = new HashSet<>();
        private int cost = 0;
        private boolean isPeakable = true;

        public PlageForShift(List<Integer> classes) {
            super(classes);
        }

        public void computeCost() {
            for (HCACoursProfView cours : this.listCours) {
                this.cost += cours.basicElement().getRowPrioority();
            }
        }

        public HashSet<HCACoursProfView> getListCours() {
            return this.listCours;
        }

        @Override
        public int compareTo(HCAPlage o) {
            return Integer.compare(this.cost, ((PlageForShift) o).cost);
        }

        public boolean isPeakable() {
            return this.isPeakable;
        }

        public void setPeakable(boolean isPeakable) {
            this.isPeakable = isPeakable;
        }
    }

    private static class ShiftPlageCreater {
        private final TreeSet<PlageForShift> plages = new TreeSet<>();
        private final HCACoursProfView cours;
        private final HCAProfsSet profSet;
        private final HCADegre degre;

        public ShiftPlageCreater(HCACoursProfView cours, HCAFactoryManager manager) {
            this.cours = cours;
            this.profSet = manager.getProfsSet();
            this.degre = manager.getDegre(cours.basicElement().getCours().listClasses());
            this.createPlages();
        }

        private void createPlages() {
            HCAProf prof = this.profSet.getProf(cours.basicElement().getCours().profProperty().get());

            for (Map.Entry<Integer, HCAJournee> entry : prof.getListJournee().entrySet()) {
                HCAJournee journee = entry.getValue();
                int nbrHCons = cours.basicElement().getCours().nbrHConsProperty().get();

                if (!journee.isDisponible()) continue;

                for (int debut = 1; debut <= journee.getSize() - nbrHCons + 1; debut++) {
                    PlageForShift plage = new PlageForShift(cours.basicElement().getCours().listClasses());
                    plage.setDebut(debut);
                    plage.setNbrHeures(nbrHCons);
                    plage.setFin();
                    plage.setProf(prof.getId());
                    plage.setJournee(entry.getKey());

                    boolean peakable = true;

                    for (int i = debut; i <= plage.getFin(); i++) {
                        Paire<Boolean, Boolean> cellStatus = journee.checkCellStatus(i);
                        if (!cellStatus.getFirst()) {
                            peakable = false;
                            break;
                        }
                        if (cellStatus.getLast()) {
                            HCABasicElement basic = journee.traverseCell(i);
                            if (basic != null)
                                plage.listCours.add(this.profSet.convertToCoursProfView(basic));
                        }
                    }

                    for (int idCl : cours.basicElement().getCours().listClasses()) {
                        if (!peakable) break;
                        HCAClasse classe = this.degre.getClasse(idCl);
                        HCAJournee journeeCl = classe.getJournee(entry.getKey());

                        if (!journeeCl.isDisponible()) {
                            peakable = false;
                            break;
                        }

                        for (int i = debut; i <= plage.getFin(); i++) {
                            if (i > journeeCl.getSize()) {
                                peakable = false;
                                break;
                            }
                            Paire<Boolean, Boolean> cellStatus = journeeCl.checkCellStatus(i);
                            if (!cellStatus.getFirst()) {
                                peakable = false;
                                break;
                            }
                            if (cellStatus.getLast()) {
                                HCABasicElement basic = journeeCl.traverseCell(i);
                                if (basic != null)
                                    plage.listCours.add(this.profSet.convertToCoursProfView(basic));
                            }
                        }
                    }

                    if (peakable) {
                        plage.setPeakable(true);
                        plage.computeCost();
                        this.plages.add(plage);
                    }
                }
            }
        }

        public PlageForShift getPlage() {
            return this.plages.first();
        }
    }
}