package dribblesoft.horaireCoursAlgorithm.strategy;

import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.horaireCoursAlgorithm.utility.HCAFactoryManager;
import dribblesoft.horaireCoursAlgorithm.utility.HCAPlage;

import java.util.*;

public class HCAPlageExtractor {

    private HCAFactoryManager manager;
    private final ArrayList<HCAPlage> plagesToBeRemoved;
    private final HashMap<ExtractorKey, TreeMap<Integer, HashSet<HCAPlage>>> availablePlages;
    private HCAPlageSeparatedExtractor sExtractor;

    public HCAPlageExtractor() {
        this.plagesToBeRemoved = new ArrayList<>();
        this.availablePlages = new HashMap<>();
    }

    public void setManager(HCAFactoryManager manager) {
        this.manager = manager;
        this.sExtractor = new HCAPlageSeparatedExtractor(manager);
    }

    public boolean checkIfKeyExists(int prof, int nbrHeures, List<Integer> classes) {
        ExtractorKey key = new ExtractorKey(prof, nbrHeures, classes);
        return this.availablePlages.containsKey(key);
    }

    public void addKey(int prof, int nbrHeures, List<Integer> classes) throws DatabaseAccessException, TriggerException {
        System.out.println("method addKey() called");
        ExtractorKey key = new ExtractorKey(prof, nbrHeures, classes);
        TreeMap<Integer, HashSet<HCAPlage>> value = new TreeMap<>();
        int nbrJournees = this.manager.getNbrJours(classes);
        for (int i = 1; i <= nbrJournees; i++) {
            value.put(i, new HashSet<>());
        }
        this.availablePlages.put(key, value);
    }

    public void addPlage(HCAPlage plage) {
        int prof = plage.getProf();
        int nbrHeures = plage.getNbrHeures();
        List<Integer> classes = plage.getListClasses();
        int journee = plage.getJournee();
        ExtractorKey key = new ExtractorKey(prof, nbrHeures, classes);

       if (this.availablePlages.get(key).get(journee).add(plage)) {
            this.plagesToBeRemoved.add(plage);
        } else {
            plage.unbindValidityProperty();
        }
    }

    private void removePlage(HCAPlage plage) {
        int prof = plage.getProf();
        int nbrHeures = plage.getNbrHeures();
        List<Integer> classes = plage.getListClasses();
        int journee = plage.getJournee();
        ExtractorKey key = new ExtractorKey(prof, nbrHeures, classes);
        this.availablePlages.get(key).get(journee).remove(plage);
    }

    public HCAPlage getPlage(int prof, int nbrHeures, List<Integer> classes) {
        ExtractorKey key = new ExtractorKey(prof, nbrHeures, classes);
        TreeSet<HCAPlage> plages = new TreeSet<>(this.manager.getPlageComparator());
        TreeMap<Integer, HashSet<HCAPlage>> values = this.availablePlages.get(key);
        for (HashSet<HCAPlage> value : values.values()) {
            plages.addAll(value);
        }
        if (plages.isEmpty()) {
            return null;
        }
        return plages.first();
    }

    public HCAPlage getRandomPlageForKey(int prof, int nbrHeures, List<Integer> classes) throws DatabaseAccessException, TriggerException {
        HCAPlage retour = null;
        ExtractorKey key = new ExtractorKey(prof, nbrHeures, classes);
        TreeMap<Integer, HashSet<HCAPlage>> value = this.availablePlages.get(key);
        if (value == null) return null;

        ArrayList<Integer> journees = new ArrayList<>(value.keySet());
        Collections.shuffle(journees);
        int nbrJournees = this.manager.getNbrJours(classes);

        for (int i = 0; i < nbrJournees; i++) {
            int journee = journees.get(i);
            ArrayList<HCAPlage> plages = new ArrayList<>(value.get(journee));
            if (!plages.isEmpty()) {
                Collections.shuffle(plages);
                retour = plages.get(0);
                break;
            }
        }
        return retour;
    }

    public HCAPlage getPlageForShift(int prof, int nbrHeures, List<Integer> classes) throws DatabaseAccessException, TriggerException {
        int size = classes.size();
        ArrayList<Integer> list = new ArrayList<>(classes);

        while (nbrHeures > 0) {
            for (int i = size; i > 0; i--) {
                ArrayList<ArrayList<Integer>> subSets = this.getSubsetsOfSizeP(list, i);
                for (ArrayList<Integer> subSet : subSets) {
                    if (this.checkIfKeyExists(prof, nbrHeures, subSet)) continue;
                    HCAPlage plage = this.getRandomPlageForKey(prof, nbrHeures, subSet);
                    if (plage != null) return plage;
                }
            }
            nbrHeures--;
        }
        return null;
    }

    private ArrayList<ArrayList<Integer>> getSubsetsOfSizeP(ArrayList<Integer> list, int p) {
        ArrayList<ArrayList<Integer>> subsets = new ArrayList<>();
        ArrayList<Integer> currentSubset = new ArrayList<>();
        this.generateSubsets(list, p, 0, currentSubset, subsets);
        return subsets;
    }

    private void generateSubsets(ArrayList<Integer> list, int p, int index, ArrayList<Integer> currentSubset, ArrayList<ArrayList<Integer>> subsets) {
        if (currentSubset.size() == p) {
            subsets.add(new ArrayList<>(currentSubset));
            return;
        }
        if (index == list.size()) {
            return;
        }
        currentSubset.add(list.get(index));
        this.generateSubsets(list, p, index + 1, currentSubset, subsets);
        currentSubset.remove(currentSubset.size() - 1);
        this.generateSubsets(list, p, index + 1, currentSubset, subsets);
    }

    public HCAPlage getRandomPlageForShift(int prof, int nbrHeures, List<Integer> classes) {
        if (nbrHeures == 1 && classes.size() == 1) {
            int idCl = classes.get(0);
            return this.sExtractor.extractFor(prof, idCl);
        }
        return null;
    }

    public void removePlages() {
        int size = this.plagesToBeRemoved.size();
        ArrayList<HCAPlage> removeList = new ArrayList<>();
        for (HCAPlage plage : this.plagesToBeRemoved) {
            if (!plage.isValid()) {
                this.removePlage(plage);
                removeList.add(plage);
                plage.unbindValidityProperty();
            }
        }
        this.plagesToBeRemoved.removeAll(removeList);
    }
}
