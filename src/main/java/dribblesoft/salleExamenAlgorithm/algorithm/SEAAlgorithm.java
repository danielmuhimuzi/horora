package dribblesoft.salleExamenAlgorithm.algorithm;

import dribblesoft.DataRepresntation.DataModel.Classe.Degre;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.salleExamenAlgorithm.basics.SEABanc;
import dribblesoft.salleExamenAlgorithm.basics.SEAEleve;
import dribblesoft.salleExamenAlgorithm.basics.SEAPlace;
import dribblesoft.salleExamenAlgorithm.basics.SEARangee;
import dribblesoft.salleExamenAlgorithm.heavyComponents.SEAClasse;
import dribblesoft.salleExamenAlgorithm.heavyComponents.SEAClassesSet;
import dribblesoft.salleExamenAlgorithm.heavyComponents.SEASalle;
import dribblesoft.salleExamenAlgorithm.heavyComponents.SEASallesSet;
import dribblesoft.salleExamenAlgorithm.utility.SEAHachage;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map.Entry;

public class SEAAlgorithm {
    private SEAClassesSet classesSet;
    private SEASallesSet sallesSet;
    private List<SEASalle> orderedListSalles;

    private SEAAlgorithm() throws DatabaseAccessException, TriggerException {

    }

    private void refresh() throws TriggerException, DatabaseAccessException {
        this.classesSet = SEAClassesSet.getInstance();
        this.sallesSet = SEASallesSet.getInstance();

        this.orderedListSalles = new ArrayList<>();

        this.orderedListSalles.addAll(this.sallesSet.getListSalles().values());

        this.orderedListSalles.sort((salle1, salle2) -> Integer.compare(salle2.getRemainingProperty().get(), salle1.getRemainingProperty().get()));
    }

    public void proceed() {
        try {
            refresh();
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }

        for(SEASalle salle : this.orderedListSalles) {
            System.out.println("proceed for Salle : " + salle.getId());
            HashSet<Degre> degres = new HashSet<Degre>();
            HashSet<Integer> options = new HashSet<Integer>();

            for(Entry<SEAHachage, ArrayList<SEAPlace>> entry : salle.getHashListPlaces().entrySet()) {
                System.out.println("proceed for hachage : " + entry.getKey().toString());
                SEAHachage hachage = entry.getKey();
                int size = entry.getValue().size();
                int indice = 0;

                ArrayList<SEAEleve> eleves = this.classesSet.getEleves(size, hachage, degres, options);
                System.out.println("hachage size : " + size + " eleves size : " + eleves.size() + " indice : " + indice);

                for(SEAEleve eleve : eleves) {
                    System.out.println("placing eleve : " + eleve.getId());
                    entry.getValue().get(indice).setEleve(eleve);
                    indice++;
                }
            }
        }

        this.firstReview();
        this.lastReview();
    }


    private void firstReview() {
        for(SEASalle salle : sallesSet.getRemainingList()) {
            for(SEARangee rangee : salle.getRangees().values()) {

                if(!rangee.getFullProperty().get()) {
                    HashSet<Degre> degres = rangee.getDegres();
                    HashSet<Integer> options = rangee.getOptions();
                    HashSet<SEAHachage> hachageSet = new HashSet<>(rangee.getHashListPlaces().keySet());

                    for(SEAHachage hachage : hachageSet) {
                        int size = rangee.getHashListPlaces().get(hachage).size();

                        ArrayList<SEAEleve> eleves = this.classesSet.getEleves(size, hachage, degres, options);

                        for(SEAEleve eleve : eleves)
                            rangee.getHashListPlaces().get(hachage).get(0).setEleve(eleve);
                    }
                }
            }
        }
    }


    private void lastReview() {
        for(SEASalle salle : sallesSet.getRemainingList())
            for(SEARangee rangee : salle.getRangees().values())
                if(!rangee.getFullProperty().get())
                    for(SEABanc banc : rangee.getBancs().values())
                        if(!banc.getFullProperty().get())
                            for(Entry<SEAHachage, SEAPlace> entry : banc.getPlaces().entrySet())
                                if(entry.getValue().getEleve() == null) {
                                    HashSet<Degre> degres = banc.getDegres();
                                    HashSet<Integer> options = banc.getOptions();

                                    ArrayList<SEAEleve> eleves = this.classesSet.getEleves(1, entry.getKey(), degres, options);

                                    if(!eleves.isEmpty())
                                        entry.getValue().setEleve(eleves.get(0));
                                }
    }

    public boolean isTerminated() {
        for (SEAClasse classe : this.classesSet.getListClasses().values()) {
            for (SEAEleve eleve : classe.getListEleves()) {
                if (!eleve.getPlacedProperty().get()) {
                    return false;
                }
            }
        }
        return true;
    }

    public SEAClassesSet getClassesSet(){
        return this.classesSet;
    }

    public SEASallesSet getSallesSet(){
        return this.sallesSet;
    }

    private static SEAAlgorithm instance;

    public static SEAAlgorithm getInstance() throws DatabaseAccessException, TriggerException {
        if (instance == null)
            instance = new SEAAlgorithm();

        return instance;
    }
}