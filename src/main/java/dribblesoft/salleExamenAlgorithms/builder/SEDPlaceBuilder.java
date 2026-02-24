package dribblesoft.salleExamenAlgorithms.builder;

import dribblesoft.salleExamenAlgorithms.model.SEDPlace;
import dribblesoft.salleExamenAlgorithms.model.SEDSalle;
import dribblesoft.salleExamenAlgorithms.state.SEDState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Builder pour enrichir les places d'examen avec leurs relations de voisinage.
 * Cette classe est responsable du calcul des relations de voisinage
 * entre les places selon les différents états.
 */
public class SEDPlaceBuilder {

    /**
     * Calcule et établit les relations de voisinage pour toutes les places d'une salle
     *
     * @param salle La salle dont les places doivent être enrichies avec les relations de voisinage
     */
    public void buildNeighborhood(SEDSalle salle) {
        // Créer une map pour accéder rapidement aux places par leurs coordonnées
        Map<String, SEDPlace> placeMap = new HashMap<>();
        for (SEDPlace place : salle.getPlaces()) {
            String key = getPlaceKey(place);
            placeMap.put(key, place);
        }

        // Calculer les relations de voisinage pour chaque état
        for (SEDState state : SEDState.values()) {
            calculateNeighborhood(salle.getPlaces(), state, placeMap, salle);
        }
    }

    /**
     * Calcule les relations de voisinage pour un état donné
     *
     * @param places La liste des places
     * @param state L'état pour lequel calculer les relations de voisinage
     * @param placeMap La map des places pour accès rapide
     * @param salle La salle contenant les places
     */
    private void calculateNeighborhood(List<SEDPlace> places, SEDState state, Map<String, SEDPlace> placeMap, SEDSalle salle) {
        // Pour chaque place, déterminer ses voisins selon l'état
        for (SEDPlace place : places) {
            List<SEDPlace> neighbors = new ArrayList<>();

            switch (state) {
                case STATE1:
                    findNeighborsState1(place, neighbors, placeMap, salle);
                    break;
                case STATE2:
                    findNeighborsState2(place, neighbors, placeMap, salle);
                    break;
                case STATE3:
                    findNeighborsState3(place, neighbors, placeMap, salle);
                    break;
            }

            // Ajouter la relation de voisinage dans les deux sens
            for (SEDPlace neighbor : neighbors) {
                place.addNeighborPlace(state, neighbor);
            }
        }
    }

    /**
     * Trouve les voisins d'une place selon l'état 1 (voisinage étendu)
     *
     * @param place La place pour laquelle chercher des voisins
     * @param neighbors La liste où ajouter les voisins trouvés
     * @param placeMap La map des places pour accès rapide
     * @param salle La salle contenant les places
     */
    private void findNeighborsState1(SEDPlace place, List<SEDPlace> neighbors, Map<String, SEDPlace> placeMap, SEDSalle salle) {
        int rangee = place.getNumRangee();
        int banc = place.getNumBanc();
        int numPlace = place.getNumPlace();
        int nbrRangee = salle.getNbrRangee();
        int nbrBancParRangee = salle.getNbrBancParRangee();
        int nbrPlacesParBanc = salle.getNbrPlacesParBanc();

        // Même banc - toutes les places sont voisines entre elles
        for (int i = 1; i <= nbrPlacesParBanc; i++) {
            if (i != numPlace) { // Ne pas s'ajouter soi-même comme voisin
                addNeighborIfExists(neighbors, placeMap, rangee, banc, i);
            }
        }

        // Bancs adjacents sur la même rangée - toutes les places des bancs adjacents
        if (banc > 1) {
            // Toutes les places du banc précédent
            for (int i = 1; i <= nbrPlacesParBanc; i++) {
                addNeighborIfExists(neighbors, placeMap, rangee, banc - 1, i);
            }
        }

        if (banc < nbrBancParRangee) {
            // Toutes les places du banc suivant
            for (int i = 1; i <= nbrPlacesParBanc; i++) {
                addNeighborIfExists(neighbors, placeMap, rangee, banc + 1, i);
            }
        }

        // Extrémités des bancs de rangées consécutives avec même numéro de banc
        if (rangee > 1 && numPlace == 1) {
            // Si c'est la première place et qu'il y a une rangée précédente,
            // la dernière place du même banc de la rangée précédente est voisine
            addNeighborIfExists(neighbors, placeMap, rangee - 1, banc, nbrPlacesParBanc);
        }

        if (rangee < nbrRangee && numPlace == nbrPlacesParBanc) {
            // Si c'est la dernière place et qu'il y a une rangée suivante,
            // la première place du même banc de la rangée suivante est voisine
            addNeighborIfExists(neighbors, placeMap, rangee + 1, banc, 1);
        }
    }

    /**
     * Trouve les voisins d'une place selon l'état 2 (voisinage intermédiaire)
     *
     * @param place La place pour laquelle chercher des voisins
     * @param neighbors La liste où ajouter les voisins trouvés
     * @param placeMap La map des places pour accès rapide
     * @param salle La salle contenant les places
     */
    private void findNeighborsState2(SEDPlace place, List<SEDPlace> neighbors, Map<String, SEDPlace> placeMap, SEDSalle salle) {
        int rangee = place.getNumRangee();
        int banc = place.getNumBanc();
        int numPlace = place.getNumPlace();
        int nbrBancParRangee = salle.getNbrBancParRangee();
        int nbrPlacesParBanc = salle.getNbrPlacesParBanc();

        // Même banc - toutes les places sont voisines entre elles
        for (int i = 1; i <= nbrPlacesParBanc; i++) {
            if (i != numPlace) { // Ne pas s'ajouter soi-même comme voisin
                addNeighborIfExists(neighbors, placeMap, rangee, banc, i);
            }
        }

        // Bancs adjacents sur la même rangée - toutes les places des bancs adjacents
        if (banc > 1) {
            // Toutes les places du banc précédent
            for (int i = 1; i <= nbrPlacesParBanc; i++) {
                addNeighborIfExists(neighbors, placeMap, rangee, banc - 1, i);
            }
        }

        if (banc < nbrBancParRangee) {
            // Toutes les places du banc suivant
            for (int i = 1; i <= nbrPlacesParBanc; i++) {
                addNeighborIfExists(neighbors, placeMap, rangee, banc + 1, i);
            }
        }
    }

    /**
     * Trouve les voisins d'une place selon l'état 3 (voisinage restreint)
     *
     * @param place La place pour laquelle chercher des voisins
     * @param neighbors La liste où ajouter les voisins trouvés
     * @param placeMap La map des places pour accès rapide
     * @param salle La salle contenant les places
     */
    private void findNeighborsState3(SEDPlace place, List<SEDPlace> neighbors, Map<String, SEDPlace> placeMap, SEDSalle salle) {
        int rangee = place.getNumRangee();
        int banc = place.getNumBanc();
        int numPlace = place.getNumPlace();
        int nbrPlacesParBanc = salle.getNbrPlacesParBanc();

        // Même banc - toutes les places sont voisines entre elles
        for (int i = 1; i <= nbrPlacesParBanc; i++) {
            if (i != numPlace) { // Ne pas s'ajouter soi-même comme voisin
                addNeighborIfExists(neighbors, placeMap, rangee, banc, i);
            }
        }
    }

    /**
     * Ajoute un voisin à la liste des voisins s'il existe
     *
     * @param neighbors La liste des voisins à laquelle ajouter
     * @param placeMap La map des places pour accès rapide
     * @param rangee Le numéro de rangée du voisin potentiel
     * @param banc Le numéro de banc du voisin potentiel
     * @param numPlace Le numéro de place du voisin potentiel
     */
    private void addNeighborIfExists(List<SEDPlace> neighbors, Map<String, SEDPlace> placeMap,
                                   int rangee, int banc, int numPlace) {
        String key = getPlaceKey(rangee, banc, numPlace);
        SEDPlace neighbor = placeMap.get(key);
        if (neighbor != null) {
            neighbors.add(neighbor);
        }
    }

    /**
     * Génère une clé unique pour une place à partir de ses coordonnées
     *
     * @param place La place pour laquelle générer une clé
     * @return La clé générée
     */
    private String getPlaceKey(SEDPlace place) {
        return getPlaceKey(place.getNumRangee(), place.getNumBanc(), place.getNumPlace());
    }

    /**
     * Génère une clé unique à partir des coordonnées d'une place
     *
     * @param rangee Le numéro de rangée
     * @param banc Le numéro de banc
     * @param numPlace Le numéro de place
     * @return La clé générée
     */
    private String getPlaceKey(int rangee, int banc, int numPlace) {
        return rangee + "_" + banc + "_" + numPlace;
    }
}
