package dribblesoft.salleExamenAlgorithm.heavyComponents;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Classe.Degre;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.flyWeight.FlyWeight;
import dribblesoft.salleExamenAlgorithm.basics.SEAEleve;
import dribblesoft.salleExamenAlgorithm.utility.SEAHachage;

import java.util.*;

public class SEAClassesSet {
    private final HashMap<Integer, SEAClasse> listClasses;
    private final TreeMap<Degre, HashMap<Integer, ArrayList<SEAClasse>>> classesMap;


    private SEAClassesSet() throws DatabaseAccessException, TriggerException {
        this.listClasses = new HashMap<>();

        this.classesMap = new TreeMap<>();
        for(Degre degre : Degre.values())
            classesMap.put(degre, new HashMap<>());

        for(BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.CLASSE).getValues()) {
            Classe cl = (Classe) base;

            SEAClasse classe = new SEAClasse(cl);
            this.listClasses.put(classe.getId(), classe);
            HashMap<Integer, ArrayList<SEAClasse>> optionMap = classesMap.get(classe.getDegre());
            ArrayList<SEAClasse> classes = optionMap.get(classe.getOption());

            if(classes == null) {
                classes = new ArrayList<>();
                classes.add(classe);
                optionMap.put(classe.getOption(), classes);
            } else classes.add(classe);

            classe.remainingProperty().addListener((oldV, newV, obs) -> {
                classesMap.get(classe.getDegre()).get(classe.getOption()).sort((cl1, cl2) -> Integer.compare(
                        cl2.remainingProperty().get(), cl1.remainingProperty().get()));

                if((int) newV == 0)
                    classesMap.get(classe.getDegre()).get(classe.getOption()).remove(classe);
            });
        }
    }


    public HashMap<Integer, SEAClasse> getListClasses() {
        return listClasses;
    }


    public ArrayList<SEAEleve> getEleves(int nbrEleves, SEAHachage hachage, HashSet<Degre> degres, HashSet<Integer> options) {
        List<Degre> degreValues = new ArrayList<>(Arrays.asList(Degre.values()));
        Collections.shuffle(degreValues);

        ArrayList<SEAEleve> retour = new ArrayList<>();
        int size = nbrEleves;

        for (Degre degre : degreValues) {
            if (!degres.contains(degre)) {
                List<Integer> optionValues = new ArrayList<>(this.classesMap.get(degre).keySet());
                Collections.shuffle(optionValues);

                for (int option : optionValues) {
                    if (!options.contains(option)) {
                        // copie défensive pour éviter ConcurrentModificationException
                        List<SEAClasse> classes = new ArrayList<>(this.classesMap.get(degre).get(option));

                        for (SEAClasse classe : classes) {
                            int remaining = classe.remainingProperty().get();

                            if (remaining <= 0)
                                continue;

                            if (remaining >= size) {
                                classe.hash(size, hachage);
                                size = 0;
                            } else {
                                classe.hash(remaining, hachage);
                                size -= remaining;
                            }

                            if (!classe.getWaitingList().isEmpty()) {
                                degres.add(classe.getDegre());
                                options.add(classe.getOption());
                            }

                            while (!classe.getWaitingList().isEmpty())
                                retour.add(classe.getWaitingList().poll());

                            if (size == 0)
                                break;
                        }

                        if (size == 0)
                            break;
                    }
                }

                if (size == 0)
                    break;
            }
        }

        return retour;
    }


    private static SEAClassesSet instance;


    public static SEAClassesSet getInstance() throws DatabaseAccessException, TriggerException {
        //if(instance == null)
            instance = new SEAClassesSet();
        return instance;
    }
}