package dribblesoft.salleExamenAlgorithms.algorithm;

import dribblesoft.DataRepresntation.DataModel.SalleExamenData;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.salleExamenAlgorithms.builder.SEDPlaceBuilder;
import dribblesoft.salleExamenAlgorithms.model.SEDCache;
import dribblesoft.salleExamenAlgorithms.model.SEDEleve;
import dribblesoft.salleExamenAlgorithms.model.SEDPlace;
import dribblesoft.salleExamenAlgorithms.model.SEDSalle;
import dribblesoft.salleExamenAlgorithms.observer.SEDPlacementObserver;
import dribblesoft.salleExamenAlgorithms.state.SEDState;
import dribblesoft.salleExamenAlgorithms.utility.SEDConverter;

import java.util.ArrayList;
import java.util.List;

/**
 * Classe centrale qui orchestre l'exécution de l'algorithme de diversité
 * pour l'assignation des places d'examen aux élèves.
 */
public class SEDAlgorithm {

    private final SEDCache cache;
    private final SEDPlaceBuilder placeBuilder;
    private final SEDPlacementObserver observer;
    private final SEDConverter converter;
    private SEDState currentState;
    private boolean isComplete;

    /**
     * Constructeur pour SEDAlgorithm
     */
    public SEDAlgorithm() {
        this.cache = new SEDCache();
        this.placeBuilder = new SEDPlaceBuilder();
        this.currentState = SEDState.STATE1;
        this.observer = new SEDPlacementObserver(currentState);
        this.isComplete = false;
        this.converter = new SEDConverter(cache);
    }

    /**
     * Initialise l'algorithme en chargeant les données et en construisant les relations de voisinage
     *
     * @throws DatabaseAccessException En cas d'erreur d'accès à la base de données
     * @throws TriggerException En cas d'erreur de déclenchement
     */
    public void initialize() throws DatabaseAccessException, TriggerException {
        // Charger les salles et les élèves depuis la base de données
        cache.loadSalles();
        cache.loadEleves();

        // Construire les relations de voisinage pour toutes les salles
        for (SEDSalle salle : cache.getSalles()) {
            placeBuilder.buildNeighborhood(salle);
        }
    }

    /**
     * Exécute l'algorithme d'assignation des places
     *
     * @return true si tous les élèves ont été placés, false sinon
     */
    public boolean execute() {
        // Vérifier qu'il y a assez de places pour tous les élèves
        if (!cache.hasEnoughPlaces()) {
            return false;
        }

        // Essayer de placer tous les élèves en utilisant les différents états
        boolean allPlaced = false;

        // Commencer avec l'état 1 (le plus restrictif)
        this.currentState = SEDState.STATE1;
        this.observer.setState(currentState);

        // Tant qu'il reste des élèves à placer et qu'on n'a pas essayé tous les états
        while (!allPlaced && this.currentState != null) {
            // Mélanger la liste des élèves non placés pour favoriser la diversité
            cache.shuffleElevesNonPlaces();

            // Tenter de placer les élèves non placés
            allPlaced = placeStudentsWithCurrentState();

            // Si tous les élèves ne sont pas placés, passer à l'état suivant
            if (!allPlaced) {
                this.currentState = getNextState(this.currentState);
                if (this.currentState != null) {
                    this.observer.setState(currentState);
                }
            }
        }

        this.isComplete = allPlaced;
        return allPlaced;
    }

    /**
     * Tente de placer les élèves non placés avec l'état actuel
     *
     * @return true si tous les élèves ont été placés, false s'il en reste
     */
    private boolean placeStudentsWithCurrentState() {
        List<SEDEleve> elevesList = new ArrayList<>(cache.getElevesNonPlaces());

        // Pour chaque élève non placé
        for (SEDEleve eleve : elevesList) {
            boolean placed = false;

            // Chercher une place compatible dans chaque salle
            for (SEDSalle salle : cache.getSalles()) {
                if (placed) break;

                for (SEDPlace place : salle.getPlaces()) {
                    // Si la place est libre et compatible avec l'élève
                    if (!place.isOccupied() && place.canPlaceEleve(eleve, currentState)) {
                        // Placer l'élève à cette place
                        place.setEleve(eleve);

                        // Notifier l'observateur
                        observer.notifyPlacement(place, eleve);

                        placed = true;
                        break;
                    }
                }
            }

            // Si un élève n'a pas pu être placé, mettre à jour la liste et retourner false
            if (!placed) {
                cache.updateElevesNonPlaces();
                return false;
            }
        }

        // Tous les élèves ont été placés
        return true;
    }

    /**
     * Obtient l'état suivant dans la séquence des états
     *
     * @param state L'état actuel
     * @return L'état suivant, ou null s'il n'y en a pas
     */
    private SEDState getNextState(SEDState state) {
        if (state == SEDState.STATE1) {
            return SEDState.STATE2;
        } else if (state == SEDState.STATE2) {
            return SEDState.STATE3;
        } else {
            return null; // Pas d'état suivant après STATE3
        }
    }

    /**
     * @return L'état actuel de l'algorithme
     */
    public SEDState getCurrentState() {
        return currentState;
    }

    /**
     * @return Le cache utilisé par l'algorithme
     */
    public SEDCache getCache() {
        return cache;
    }

    /**
     * @return true si l'algorithme a complété avec succès, false sinon
     */
    public boolean isTerminated() {
        return isComplete;
    }

    /**
     * Génère un rapport sur le résultat de l'assignation
     *
     * @return Une chaîne contenant le rapport
     */
    public String generateReport() {
        StringBuilder report = new StringBuilder();
        report.append("=== Rapport d'assignation des places d'examen ===\n\n");

        if (!isComplete) {
            report.append("ÉCHEC: Tous les élèves n'ont pas pu être placés.\n");
            report.append("Élèves non placés: ").append(cache.getEleveNonPlaceCount()).append("/").append(cache.getEleveCount()).append("\n\n");
        } else {
            report.append("SUCCÈS: Tous les élèves ont été placés avec succès.\n");
            report.append("État final utilisé: ").append(currentState).append("\n\n");
        }

        report.append("Statistiques:\n");
        report.append("- Nombre total d'élèves: ").append(cache.getEleveCount()).append("\n");
        report.append("- Nombre de salles utilisées: ").append(cache.getSalleCount()).append("\n");
        report.append("- Nombre total de places: ").append(cache.getTotalPlaceCount()).append("\n");
        report.append("- Places restantes: ").append(cache.getFreePlaceCount()).append("\n\n");

        report.append("Détails par salle:\n");
        for (SEDSalle salle : cache.getSalles()) {
            report.append("Salle ").append(salle.getId()).append(": ");
            report.append(salle.getOccupiedPlaceCount()).append("/").append(salle.getPlaceCount());
            report.append(" places occupées (").append(salle.getFreePlaceCount()).append(" libres)\n");
        }

        return report.toString();
    }

    /**
     * Convertit une place en données pour la persistance
     * @param place la place à convertir
     */
    public void convertPlace(SEDPlace place) throws DatabaseAccessException, TriggerException {
        converter.placeToData(place);
    }

    /**
     * Convertit une salle en assignation de places
     * @param salle la salle à convertir
     */
    public void convertSalle(SEDSalle salle) throws DatabaseAccessException, TriggerException {
        converter.salleToAssSalle(salle);
    }

    /**
     * Convertit toutes les salles en assignations
     */
    public void convertAllSalles() throws DatabaseAccessException, TriggerException {
        converter.convertAllSalles(cache.getSalles());
    }

    public List<SalleExamenData> getConversionOutcome(){
        return cache.getConversionOutcome();
    }
}
