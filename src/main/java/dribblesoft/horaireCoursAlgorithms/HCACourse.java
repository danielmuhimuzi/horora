package dribblesoft.horaireCoursAlgorithms;

import dribblesoft.DataRepresntation.DataModel.*;
import dribblesoft.DataRepresntation.Utility.Paire;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.flyWeight.FlyWeight;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HCACourse implements  Comparable<HCACourse> {
    private final int id;
    private final int classe;
    private final int teacher;
    private final int commonCoreId;
    private  HCASlot properSlot;
    private final List<HCASlot> suitableSlots;
    private final int nbrHours;
    private final int nbrHoursCons;
    private int weight = 0; // Weight for the course, used in the algorithm
    private final List<Integer> listClasses;
    private final Map<Integer, Integer> courseClasseMap;
    private Paire<Integer, Integer> key;
    private boolean placementDone = false;
    private String string;

    public HCACourse(Cours cours, int No) throws TriggerException, DatabaseAccessException {
        this.id = cours.getId();
        this.classe = cours.getClasse().getValeur();
        this.teacher = cours.getProf().getValeur();
        this.listClasses = new ArrayList<>();
        this.courseClasseMap = new HashMap<>();

        ContrainteClasse ctrCl = (ContrainteClasse) FlyWeight.getFlyWeight(FlyWeight.TRONC_COMMUN).get(id);

        if (ctrCl != null) {
            this.commonCoreId = ctrCl.getId();
            this.listClasses.addAll(ctrCl.getListClasse());

            this.courseClasseMap.putAll(ctrCl.getCoursClasseMap());
        } else {
            this.commonCoreId = 0; // No common core
            this.listClasses.add(this.classe);
            this.courseClasseMap.put(this.classe, this.id);
        }

        this.suitableSlots = new ArrayList<>();

        this.nbrHours = cours.getContrCours().getNbrHeures().getValeur();
        this.nbrHoursCons = cours.getContrCours().getNbrHeuresCons().getValeur();

        this.weight = this.nbrHoursCons*this.listClasses.size();

        this.createKey(ctrCl, No);
        this.createString(cours);
    }

    private void createKey(ContrainteClasse ctrCl, int No){
        if(ctrCl != null){
            this.key = new Paire<>(ctrCl.getId(), No);
        } else {
            this.key = new Paire<>(this.id, No);
        }
    }

    private  void createString(Cours cours){
        try {
            StringBuilder stringBuilder = new StringBuilder();

            stringBuilder.append("Id : ").append(cours.getId()).append(", ");
            stringBuilder.append("{Nom : ").append(cours.getNom().getValeur()).append(", ");
            stringBuilder.append("Heures : [").append(cours.getContrCours().getNbrHeures().getValeur());
            stringBuilder.append(", ").append(cours.getContrCours().getNbrHeuresCons().getValeur());
            stringBuilder.append("], ");

            Prof prof = (Prof)FlyWeight.getFlyWeight(FlyWeight.PROF).get(cours.getProf().getValeur());
            stringBuilder.append("Prof : ").append(prof.getNom().getValeur()).append(" ").append(prof.getPrenom().getValeur()).append(", ");

            Classe classe = (Classe) FlyWeight.getFlyWeight(FlyWeight.CLASSE).get(cours.getClasse().getValeur());
            Option option = (Option) FlyWeight.getFlyWeight(FlyWeight.OPTION).get(classe.getOption().getValeur());
            stringBuilder.append("Classe : ").append(classe.getDegre().getValeur().chiffre()).append(option.getAbreviation().getValeur()).append("/").append(classe.getOrdre().getValeur());

            this.string = stringBuilder.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public int getId() {
        return id;
    }

    public int getClasse() {
        return classe;
    }

    public int getNbrHours() {
        return nbrHours;
    }

    public int getNbrHoursCons() {
        return nbrHoursCons;
    }

    public int getCommonCoreId() {
        return commonCoreId;
    }

    public int getTeacher() {
        return teacher;
    }

    public HCASlot getProperSlot() {
        return properSlot;
    }

    public List<HCASlot> getSuitableSlots() {
        return suitableSlots;
    }

    public boolean isPlacementDone() {
        return this.placementDone;
    }

    public int getWeight() {
        return weight;
    }

    public void place(HCASlot slot) {
        if(slot != null){
            this.placementDone = true;
            slot.setOccupied(true);

            for(HCASlot linkedSlot : slot.getLinkedSlots()){
                linkedSlot.incrementWeight(this.weight);
            }
        } else {
            this.properSlot.setOccupied(false);
            this.placementDone = false;

            for(HCASlot linkedSlot : this.properSlot.getLinkedSlots()){
                linkedSlot.decrementWeight(this.weight);
            }
        }

        this.properSlot = slot;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof HCACourse comp)) return false;

        // Deux cours de tronc commun sont égaux s'ils partagent le même commonCoreId
        if (this.commonCoreId != 0 && comp.commonCoreId != 0) {
            return this.key.equals(comp.key);
        }

        // Deux cours normaux (non tronc commun) sont égaux s'ils partagent le même id
        if (this.commonCoreId == 0 && comp.commonCoreId == 0) {
            return this.key.equals(comp.key);
        }

        // Cas mélange CC / non-CC -> jamais égaux
        return false;
    }

    @Override
    public int hashCode() {
        // Les tronc commun sont identifiés uniquement par commonCoreId
        if (this.commonCoreId != 0) {
            return Integer.hashCode(this.commonCoreId);
        }
        // Les autres par leur id unique
        return Integer.hashCode(this.id);
    }

    public List<Integer> getListClasses() {
        return listClasses;
    }

    public Map<Integer, Integer> getCourseClasseMap() {
        return courseClasseMap;
    }

    @Override
    public int compareTo(HCACourse o) {
        return Integer.compare(this.weight, o.weight);
    }

    @Override
    public String toString(){
        return this.string;
    }
}