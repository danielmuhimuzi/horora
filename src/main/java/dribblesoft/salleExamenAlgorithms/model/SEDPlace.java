package dribblesoft.salleExamenAlgorithms.model;

import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Classe.Degre;
import dribblesoft.salleExamenAlgorithms.state.SEDState;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

import java.util.*;

/**
 * Représente une place d'examen enrichie pour l'algorithme de diversité.
 * Cette classe contient toutes les informations nécessaires pour déterminer
 * les relations de voisinage et les contraintes d'assignation.
 */
public class SEDPlace {

    private final int idSalle;
    private final int numPlace;
    private final int numBanc;
    private final int numRangee;
    private SEDEleve eleve;
    private final BooleanProperty occupied;

    // Collections pour stocker les places voisines selon chaque état
    private final EnumMap<SEDState, List<SEDPlace>> neighborPlaces;

    // Collections pour stocker les informations des élèves voisins
    private final EnumMap<SEDState, Set<Integer>> neighborClasses;
    private final EnumMap<SEDState, Set<Integer>> neighborOptions;
    private final EnumMap<SEDState, Set<Degre>> neighborDegres;

    /**
     * Constructeur pour SEDPlace
     *
     * @param idSalle L'identifiant de la salle
     * @param numPlace Le numéro de la place
     * @param numBanc Le numéro du banc
     * @param numRangee Le numéro de la rangée
     */
    public SEDPlace(int idSalle, int numPlace, int numBanc, int numRangee) {
        this.idSalle = idSalle;
        this.numPlace = numPlace;
        this.numBanc = numBanc;
        this.numRangee = numRangee;
        this.occupied = new SimpleBooleanProperty(false);
        this.eleve = null;

        // Initialisation des collections
        this.neighborPlaces = new EnumMap<>(SEDState.class);
        this.neighborClasses = new EnumMap<>(SEDState.class);
        this.neighborOptions = new EnumMap<>(SEDState.class);
        this.neighborDegres = new EnumMap<>(SEDState.class);

        // Initialisation pour chaque état
        for (SEDState state : SEDState.values()) {
            this.neighborPlaces.put(state, new ArrayList<>());
            this.neighborClasses.put(state, new HashSet<>());
            this.neighborOptions.put(state, new HashSet<>());
            this.neighborDegres.put(state, EnumSet.noneOf(Classe.Degre.class));
        }
    }

    /**
     * @return L'identifiant de la salle
     */
    public int getIdSalle() {
        return idSalle;
    }

    /**
     * @return Le numéro de la place
     */
    public int getNumPlace() {
        return numPlace;
    }

    /**
     * @return Le numéro du banc
     */
    public int getNumBanc() {
        return numBanc;
    }

    /**
     * @return Le numéro de la rangée
     */
    public int getNumRangee() {
        return numRangee;
    }

    /**
     * @return L'élève assigné à cette place, ou null si la place est libre
     */
    public SEDEleve getEleve() {
        return eleve;
    }

    /**
     * Assigne un élève à cette place
     *
     * @param eleve L'élève à assigner
     */
    public void setEleve(SEDEleve eleve) {
        this.eleve = eleve;
        if (eleve != null) {
            eleve.setPlaced(true);
            this.occupied.set(true);
        } else {
            this.occupied.set(false);
        }
    }

    /**
     * @return La propriété qui indique si la place est occupée
     */
    public BooleanProperty occupiedProperty() {
        return occupied;
    }

    /**
     * @return Vrai si la place est occupée, faux sinon
     */
    public boolean isOccupied() {
        return occupied.get();
    }

    /**
     * Ajoute une place voisine pour un état spécifique
     *
     * @param state L'état pour lequel ajouter la place voisine
     * @param place La place voisine à ajouter
     */
    public void addNeighborPlace(SEDState state, SEDPlace place) {
        List<SEDPlace> places = this.neighborPlaces.get(state);
        if (!places.contains(place)) {
            places.add(place);
        }
    }

    /**
     * @param state L'état pour lequel obtenir les places voisines
     * @return La liste des places voisines pour l'état spécifié
     */
    public List<SEDPlace> getNeighborPlaces(SEDState state) {
        return Collections.unmodifiableList(this.neighborPlaces.get(state));
    }

    /**
     * Ajoute une classe au voisinage pour un état spécifique
     *
     * @param state L'état pour lequel ajouter la classe
     * @param classeId L'identifiant de la classe
     */
    public void addNeighborClass(SEDState state, int classeId) {
        this.neighborClasses.get(state).add(classeId);
    }

    /**
     * @param state L'état pour lequel obtenir les classes voisines
     * @return L'ensemble des classes voisines pour l'état spécifié
     */
    public Set<Integer> getNeighborClasses(SEDState state) {
        return Collections.unmodifiableSet(this.neighborClasses.get(state));
    }

    /**
     * Ajoute une option au voisinage pour un état spécifique
     *
     * @param state L'état pour lequel ajouter l'option
     * @param option L'identifiant de l'option
     */
    public void addNeighborOption(SEDState state, int option) {
        this.neighborOptions.get(state).add(option);
    }

    /**
     * @param state L'état pour lequel obtenir les options voisines
     * @return L'ensemble des options voisines pour l'état spécifié
     */
    public Set<Integer> getNeighborOptions(SEDState state) {
        return Collections.unmodifiableSet(this.neighborOptions.get(state));
    }

    /**
     * Ajoute un degré au voisinage pour un état spécifique
     *
     * @param state L'état pour lequel ajouter le degré
     * @param degre Le degré à ajouter
     */
    public void addNeighborDegre(SEDState state, Degre degre) {
        this.neighborDegres.get(state).add(degre);
    }

    /**
     * @param state L'état pour lequel obtenir les degrés voisins
     * @return L'ensemble des degrés voisins pour l'état spécifié
     */
    public Set<Degre> getNeighborDegres(SEDState state) {
        return Collections.unmodifiableSet(this.neighborDegres.get(state));
    }

    /**
     * Vérifie si un élève peut être placé sur cette place sans violer les contraintes
     * de voisinage pour un état donné
     *
     * @param eleve L'élève à placer
     * @param state L'état actuel pour les contraintes de voisinage
     * @return Vrai si l'élève peut être placé, faux sinon
     */
    public boolean canPlaceEleve(SEDEleve eleve, SEDState state) {
        if (isOccupied()) {
            return false;
        }

        // Vérifier si la classe de l'élève est déjà présente dans le voisinage
        if (this.neighborClasses.get(state).contains(eleve.getClasse())) {
            return false;
        }

        if (this.neighborOptions.get(state).contains(eleve.getOption())) {
            return false;
        }

        return !this.neighborDegres.get(state).contains(eleve.getDegre());
    }

    /**
     * Met à jour les collections de voisinage après qu'un élève soit placé
     * sur une place voisine
     *
     * @param place la place qui vient de récevoir un élève
     * @param eleve L'élève qui a été placé
     */
    public void updateNeighborhood(SEDPlace place, SEDEleve eleve) {
        if(place.getNumRangee() != this.numRangee){
            this.addNeighborClass(SEDState.STATE1, eleve.getClasse());
            this.addNeighborOption(SEDState.STATE1, eleve.getOption());
            this.addNeighborDegre(SEDState.STATE1, eleve.getDegre());
        } else if(place.numBanc != this.numBanc){
            int i = 0;

            for(SEDState state : SEDState.values()){
                this.addNeighborClass(state, eleve.getClasse());
                this.addNeighborOption(state, eleve.getOption());
                this.addNeighborDegre(state, eleve.getDegre());

                i++;
                if(i == 2) break; // On ne met à jour que les deux premiers états
            }
        } else {
            for(SEDState state : SEDState.values()){
                this.addNeighborClass(state, eleve.getClasse());
                this.addNeighborOption(state, eleve.getOption());
                this.addNeighborDegre(state, eleve.getDegre());
            }
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SEDPlace sedPlace = (SEDPlace) o;
        return idSalle == sedPlace.idSalle &&
               numPlace == sedPlace.numPlace &&
               numBanc == sedPlace.numBanc &&
               numRangee == sedPlace.numRangee;
    }

    @Override
    public int hashCode() {
        return Objects.hash(idSalle, numPlace, numBanc, numRangee);
    }

    @Override
    public String toString() {
        return "SEDPlace{" +
               "salle=" + idSalle +
               ", place=" + numPlace +
               ", banc=" + numBanc +
               ", rangée=" + numRangee +
               ", occupée=" + occupied.get() +
               '}';
    }
}
