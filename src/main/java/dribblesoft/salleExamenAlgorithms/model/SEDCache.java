package dribblesoft.salleExamenAlgorithms.model;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Eleve;
import dribblesoft.DataRepresntation.DataModel.SalleExamen;
import dribblesoft.DataRepresntation.DataModel.SalleExamenData;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.flyWeight.FlyWeight;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Classe cache pour l'algorithme de diversité.
 * Gère les collections de salles et d'élèves.
 */
public class SEDCache {

    private final List<SEDSalle> salles;
    private final List<SEDEleve> eleves;
    private final List<SEDEleve> elevesNonPlaces;
    private final List<SalleExamenData> conversionOutcome;

    /**
     * Constructeur pour SEDCache
     * Initialise les collections vides
     */
    public SEDCache() {
        this.salles = new ArrayList<>();
        this.eleves = new ArrayList<>();
        this.elevesNonPlaces = new ArrayList<>();
        this.conversionOutcome = new ArrayList<>();
    }

    /**
     * Charge les données des salles d'examen depuis le FlyWeight
     *
     * @throws DatabaseAccessException En cas d'erreur d'accès à la base de données
     * @throws TriggerException En cas d'erreur de déclenchement
     */
    public void loadSalles() throws DatabaseAccessException, TriggerException {
        for (BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.SALLE_EX).getValues()) {
            SalleExamen salleExamen = (SalleExamen) base;
            SEDSalle salle = new SEDSalle(salleExamen);
            this.salles.add(salle);
        }
    }

    /**
     * Charge les données des élèves depuis le FlyWeight
     *
     * @throws DatabaseAccessException En cas d'erreur d'accès à la base de données
     * @throws TriggerException En cas d'erreur de déclenchement
     */
    public void loadEleves() throws DatabaseAccessException, TriggerException {
        for (BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.ELEVE).getValues()) {
            Eleve eleve = (Eleve) base;
            SEDEleve sedEleve = new SEDEleve(eleve);
            this.eleves.add(sedEleve);
            this.elevesNonPlaces.add(sedEleve);
        }
    }

    /**
     * @return La liste des salles
     */
    public List<SEDSalle> getSalles() {
        return Collections.unmodifiableList(this.salles);
    }

    /**
     * @return La liste de tous les élèves
     */
    public List<SEDEleve> getEleves() {
        return Collections.unmodifiableList(this.eleves);
    }

    /**
     * @return La liste des élèves non placés
     */
    public List<SEDEleve> getElevesNonPlaces() {
        return Collections.unmodifiableList(this.elevesNonPlaces);
    }

    /**
     * Met à jour la liste des élèves non placés
     */
    public void updateElevesNonPlaces() {
        this.elevesNonPlaces.clear();

        for (SEDEleve eleve : this.eleves) {
            if (!eleve.isPlaced()) {
                this.elevesNonPlaces.add(eleve);
            }
        }
    }

    /**
     * Mélange la liste des élèves non placés pour diversifier les placements
     */
    public void shuffleElevesNonPlaces() {
        Collections.shuffle(this.elevesNonPlaces);
    }

    /**
     * @return Le nombre total d'élèves
     */
    public int getEleveCount() {
        return this.eleves.size();
    }

    /**
     * @return Le nombre d'élèves non placés
     */
    public int getEleveNonPlaceCount() {
        return this.elevesNonPlaces.size();
    }

    /**
     * @return Le nombre de salles
     */
    public int getSalleCount() {
        return this.salles.size();
    }

    /**
     * @return Le nombre total de places disponibles dans toutes les salles
     */
    public int getTotalPlaceCount() {
        int total = 0;
        for (SEDSalle salle : this.salles) {
            total += salle.getPlaceCount();
        }
        return total;
    }

    /**
     * @return Le nombre de places libres dans toutes les salles
     */
    public int getFreePlaceCount() {
        int total = 0;
        for (SEDSalle salle : this.salles) {
            total += salle.getFreePlaceCount();
        }
        return total;
    }

    /**
     * Vérifie s'il y a suffisamment de places pour tous les élèves
     *
     * @return true si le nombre total de places est suffisant, false sinon
     */
    public boolean hasEnoughPlaces() {
        return getTotalPlaceCount() >= getEleveCount();
    }

    public List<SalleExamenData> getConversionOutcome() {
        return conversionOutcome;
    }
}
