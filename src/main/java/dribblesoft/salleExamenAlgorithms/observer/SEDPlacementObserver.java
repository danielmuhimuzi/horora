package dribblesoft.salleExamenAlgorithms.observer;

import dribblesoft.salleExamenAlgorithms.model.SEDEleve;
import dribblesoft.salleExamenAlgorithms.model.SEDPlace;
import dribblesoft.salleExamenAlgorithms.state.SEDState;

/**
 * Observateur pour les placements d'élèves dans les salles d'examen.
 * Cette classe est notifiée lorsqu'un élève est placé et met à jour 
 * les informations de voisinage des places adjacentes.
 */
public class SEDPlacementObserver {
    
    private SEDState currentState;
    
    /**
     * Constructeur pour SEDPlacementObserver
     * 
     * @param initialState L'état initial pour les relations de voisinage
     */
    public SEDPlacementObserver(SEDState initialState) {
        this.currentState = initialState;
    }
    
    /**
     * Change l'état actuel de l'observateur
     * 
     * @param newState Le nouvel état pour les relations de voisinage
     */
    public void setState(SEDState newState) {
        this.currentState = newState;
    }
    
    /**
     * @return L'état actuel de l'observateur
     */
    public SEDState getState() {
        return this.currentState;
    }
    
    /**
     * Notifie l'observateur qu'un élève a été placé à une place
     * 
     * @param place La place où l'élève a été placé
     * @param eleve L'élève qui a été placé
     */
    public void notifyPlacement(SEDPlace place, SEDEleve eleve) {
        if (place == null || eleve == null || !place.isOccupied() || place.getEleve() != eleve) {
            return; // Vérification que le placement est valide
        }
        
        updateNeighborPlaces(place, eleve);
    }
    
    /**
     * Met à jour les informations de voisinage pour les places voisines
     * 
     * @param place La place où l'élève a été placé
     * @param eleve L'élève qui a été placé
     */
    private void updateNeighborPlaces(SEDPlace place, SEDEleve eleve) {
        // Mettre à jour la place elle-même (car une place est dans son propre voisinage)
        place.updateNeighborhood(place, eleve);

        // Pour chaque place voisine de la place occupée
        for(SEDState state : SEDState.values()) {
            for (SEDPlace neighborPlace : place.getNeighborPlaces(currentState)) {
                // Mettre à jour les informations de voisinage de la place voisine
                neighborPlace.updateNeighborhood(place, eleve);
            }
        }
    }

    /**
     * Notifie l'observateur qu'un élève a été retiré d'une place
     * (pour le cas où on implémenterait le retour en arrière)
     * 
     * @param place La place d'où l'élève a été retiré
     * @param eleve L'élève qui a été retiré
     */
    public void notifyRemoval(SEDPlace place, SEDEleve eleve) {
        // Cette méthode pourrait être implémentée pour gérer le retour en arrière
        // Pour l'instant, nous ne l'implémentons pas car nous n'avons pas besoin de retour en arrière
    }
}
