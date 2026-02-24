package dribblesoft.salleExamenAlgorithms.model;

import dribblesoft.DataRepresntation.DataModel.SalleExamen;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

import java.util.*;

/**
 * Représente une salle d'examen pour l'algorithme de diversité.
 * Cette classe gère une collection de places et leur état d'occupation.
 */
public class SEDSalle {

    private final int id;
    private final List<SEDPlace> places;
    private final BooleanProperty full;
    private final int nbrRangee;
    private final int nbrBancParRangee;
    private final int nbrPlacesParBanc;

    /**
     * Constructeur pour SEDSalle
     *
     * @param salleExamen La salle d'examen à partir de laquelle créer cette instance
     */
    public SEDSalle(SalleExamen salleExamen) {
        this.id = salleExamen.getId();
        this.places = new ArrayList<>();
        this.full = new SimpleBooleanProperty(false);
        this.nbrRangee = salleExamen.getNbrRangees();
        this.nbrBancParRangee = salleExamen.getNbrBancsParRangee();
        this.nbrPlacesParBanc = salleExamen.getNbrPlacesParBanc();

        this.createPlaces();
    }

    /**
     * @return L'identifiant de la salle
     */
    public int getId() {
        return id;
    }

    /**
     * Ajoute une place à la salle
     *
     * @param place La place à ajouter
     */
    public void addPlace(SEDPlace place) {
        // Vérifier que la place appartient bien à cette salle
        if (place.getIdSalle() == this.id) {
            this.places.add(place);

            // Écouter les changements d'occupation de la place
            place.occupiedProperty().addListener((observable, oldValue, newValue) -> {
                updateFullProperty();
            });
        }
    }

    /**
     * @return La liste de toutes les places de la salle
     */
    public List<SEDPlace> getPlaces() {
        return Collections.unmodifiableList(this.places);
    }

    /**
     * @return Le nombre de places dans cette salle
     */
    public int getPlaceCount() {
        return this.places.size();
    }

    /**
     * @return Le nombre de places occupées dans cette salle
     */
    public int getOccupiedPlaceCount() {
        return (int) this.places.stream()
                .filter(SEDPlace::isOccupied)
                .count();
    }

    /**
     * @return Le nombre de places libres dans cette salle
     */
    public int getFreePlaceCount() {
        return getPlaceCount() - getOccupiedPlaceCount();
    }

    /**
     * @return La propriété indiquant si la salle est pleine
     */
    public BooleanProperty fullProperty() {
        return full;
    }

    /**
     * @return Vrai si la salle est pleine, faux sinon
     */
    public boolean isFull() {
        return full.get();
    }

    /**
     * Met à jour la propriété indiquant si la salle est pleine
     */
    private void updateFullProperty() {
        full.set(getFreePlaceCount() == 0);
    }

    /**
     * @return Le nombre de rangées dans cette salle
     */
    public int getNbrRangee() {
        return nbrRangee;
    }

    /**
     * @return Le nombre de bancs par rangée
     */
    public int getNbrBancParRangee() {
        return nbrBancParRangee;
    }

    /**
     * @return Le nombre de places par banc
     */
    public int getNbrPlacesParBanc() {
        return nbrPlacesParBanc;
    }

    @Override
    public String toString() {
        return "SEDSalle{" +
                "id=" + id +
                ", rangées=" + nbrRangee +
                ", bancs/rangée=" + nbrBancParRangee +
                ", places/banc=" + nbrPlacesParBanc +
                ", places=" + getPlaceCount() +
                ", occupées=" + getOccupiedPlaceCount() +
                ", pleine=" + full.get() +
                '}';
    }

    private void createPlaces() {
        for (int r = 1; r <= nbrRangee; r++) {
            for (int b = 1; b <= nbrBancParRangee; b++) {
                for (int p = 1; p <= nbrPlacesParBanc; p++) {
                    SEDPlace place = new SEDPlace(id, p, b, r);
                    addPlace(place);
                }
            }
        }
    }
}
