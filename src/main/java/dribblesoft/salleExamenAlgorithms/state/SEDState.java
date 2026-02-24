package dribblesoft.salleExamenAlgorithms.state;

/**
 * Enumération représentant les différents états de voisinage
 * pour l'algorithme de diversité dans les salles d'examen.
 */
public enum SEDState {
    /**
     * État 1 (le plus restrictif):
     * - Places: voisinage étendu (même banc, bancs adjacents, extrémités des rangées)
     * - Élèves: même classe + même option + même degré
     */
    STATE1,

    /**
     * État 2 (intermédiaire):
     * - Places: voisinage intermédiaire (même banc, bancs adjacents)
     * - Élèves: même classe + même degré
     */
    STATE2,

    /**
     * État 3 (le moins restrictif):
     * - Places: voisinage restreint (même banc uniquement)
     * - Élèves: même classe uniquement
     */
    STATE3
}
