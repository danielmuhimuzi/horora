package dribblesoft.horaireCoursAlgorithm.strategy;

import dribblesoft.DataRepresntation.Utility.Paire;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.horaireCoursAlgorithm.basicsElements.HCACoursProfView;
import dribblesoft.horaireCoursAlgorithm.heavyComponents.HCAClasse;
import dribblesoft.horaireCoursAlgorithm.heavyComponents.HCAProf;
import dribblesoft.horaireCoursAlgorithm.heavyComponents.HCAProfsSet;
import dribblesoft.horaireCoursAlgorithm.utility.HCAFactoryManager;
import dribblesoft.horaireCoursAlgorithm.utility.HCAPlage;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.ObservableList;

import java.util.ArrayList;
import java.util.List;

public class HCAPlageBuilder {
    private HCAFactoryManager manager;
    private HCAProfsSet profSet;
    private HCAPlageExtractor extractorClass;
    private final VisitRequestor visitRequestor;


    public HCAPlageBuilder() {
        this.visitRequestor = new VisitRequestor();

        this.visitRequestor.getRequestedProperty().addListener((obs, oldV, newV) -> {
            if(newV) {
                System.out.println("requestor property listener");
                try {
                    rechercheLocaliseeDesPlages();
                }
                catch (DatabaseAccessException e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.UPDATE, e.getSource());
                }
                catch (TriggerException e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
                }
            }
        });
    }


    public void setRequestorParametors(int journee, List<Integer> classes) {
        this.visitRequestor.setJournee(journee);
        this.visitRequestor.setClasses(classes);
    }

    public void resetRequestor() {
        this.visitRequestor.reset();
    }

    public void setManager(HCAFactoryManager manager) {
        this.manager = manager;
    }

    public void setProfSet(HCAProfsSet profSet) {
        this.profSet = profSet;
    }

    public void setExtractor(HCAPlageExtractor extractor) {
        this.extractorClass = extractor;
    }

    public void createKeys() throws DatabaseAccessException, TriggerException {
        for (HCACoursProfView cours : this.profSet.getListCours()) {
            ObservableList<Integer> classes;
            int nbrHeures = cours.getBasicElement().getCours().nbrHConsProperty().get();
            int prof = cours.getBasicElement().getCours().profProperty().get();
            if (this.extractorClass.checkIfKeyExists(prof, nbrHeures, (List<Integer>)(classes = cours.getBasicElement().getCours().listClasses()))) continue;
            this.extractorClass.addKey(prof, nbrHeures, (List<Integer>)classes);
        }
    }

    private ArrayList<HCAPlage> createPlagesForDay(int profId, int nbrHeures, List<Integer> classes, int indiceJournee) throws DatabaseAccessException, TriggerException {
        ArrayList<HCAPlage> retour = new ArrayList<HCAPlage>();
        ArrayList<HCAClasse> listClasses = new ArrayList<HCAClasse>();
        HCAProf prof = this.profSet.getProf(profId);
        ArrayList<BooleanProperty> plageDependencies = new ArrayList<BooleanProperty>();
        for (int idCl : classes) {
            listClasses.add(this.manager.getClasse(idCl));
        }
        int size = this.manager.getJourneeSize(indiceJournee, classes);
        boolean flag = true;
        int j = 1;
        while (j <= size) {
            if (j + nbrHeures - 1 > size) break;
            HCAPlage plage = new HCAPlage(classes);
            plageDependencies.clear();
            flag = true;
            int i = j;
            while (i < j + nbrHeures) {
                Paire<Boolean, Boolean> cellStatus = prof.getJournee(indiceJournee).checkCellStatus(i);
                if (!cellStatus.getFirst() || cellStatus.getLast()) {
                    flag = false;
                    break;
                }
                plageDependencies.add(prof.getJournee(indiceJournee).occupiedProperty(i));
                ++i;
            }
            if (flag) {
                for (HCAClasse classe : listClasses) {
                    int k = j;
                    while (k < j + nbrHeures) {
                        Paire<Boolean, Boolean> cellStatus = classe.getJournee(indiceJournee).checkCellStatus(k);
                        if (!cellStatus.getFirst() || cellStatus.getLast()) {
                            flag = false;
                            break;
                        }
                        plageDependencies.add(classe.getJournee(indiceJournee).occupiedProperty(k));
                        ++k;
                    }
                    if (!flag) break;
                }
            }
            if (flag) {
                plage.setJournee(indiceJournee);
                plage.setDebut(j);
                plage.setNbrHeures(nbrHeures);
                plage.setFin();
                plage.setProf(profId);
                plage.bindValidityProperty(plageDependencies);
                retour.add(plage);
            } else {
                plage.unbindValidityProperty();
            }
            ++j;
        }
        return retour;
    }

    private ArrayList<HCAPlage> createPlages(int prof, int nbrHeures, List<Integer> classes) throws DatabaseAccessException, TriggerException {
        ArrayList<HCAPlage> retour = new ArrayList<HCAPlage>();
        int nbrJournees = this.manager.getNbrJours(classes);
        int i = 1;
        while (i <= nbrJournees) {
            retour.addAll(this.createPlagesForDay(prof, nbrHeures, classes, i));
            ++i;
        }
        return retour;
    }

    public void rechercheExhaustiveDesPlages() throws DatabaseAccessException, TriggerException {
        for (HCACoursProfView cours : this.profSet.getListCours()) {
            if (cours.getBasicElement().getPlaced()) continue;
            int nbrHeures = cours.getBasicElement().getCours().nbrHConsProperty().get();
            int prof = cours.getBasicElement().getCours().profProperty().get();
            ObservableList<Integer> classes = cours.getBasicElement().getCours().listClasses();
            ArrayList<HCAPlage> plages = this.createPlages(prof, nbrHeures, (List<Integer>)classes);
            for (HCAPlage plage : plages) {
                this.extractorClass.addPlage(plage);
            }
        }
    }

    private void rechercheLocaliseeDesPlages() throws DatabaseAccessException, TriggerException {
        System.out.println("recherche localisée des plages");
        int journee = this.visitRequestor.getJournee();
        for (HCACoursProfView cours : this.profSet.getListCours()) {
            int nbrHeures = cours.getBasicElement().getCours().nbrHConsProperty().get();
            int prof = cours.getBasicElement().getCours().profProperty().get();
            ObservableList<Integer> classesBis = cours.getBasicElement().getCours().listClasses();
            ArrayList<HCAPlage> plages = this.createPlagesForDay(prof, nbrHeures, (List<Integer>)classesBis, journee);
            for (HCAPlage plage : plages) {
                this.extractorClass.addPlage(plage);
            }
        }
    }

    private static class VisitRequestor {
        private int journee;
        private final ArrayList<Integer> classes = new ArrayList<>();
        private final BooleanProperty journeeProperty = new SimpleBooleanProperty(false);
        private final BooleanProperty classesProperty = new SimpleBooleanProperty(false);
        private final ReadOnlyBooleanWrapper requestedProperty = new ReadOnlyBooleanWrapper();

        public VisitRequestor() {
            this.requestedProperty.bind(classesProperty.and(journeeProperty));
        }

        public int getJournee() {
            return journee;
        }

        public void setJournee(int journee) {
            this.journee = journee;
            this.journeeProperty.set(true);
        }

        public ArrayList<Integer> getClasses() {
            return classes;
        }

        public void setClasses(List<Integer> classes) {
            this.classes.addAll(classes);
            this.classesProperty.set(true);
        }

        public ReadOnlyBooleanProperty getRequestedProperty() {
            return this.requestedProperty.getReadOnlyProperty();
        }

        public void reset() {
            this.journee = 0;
            this.classes.clear();
            this.journeeProperty.set(false);
            this.classesProperty.set(false);
        }
    }
}