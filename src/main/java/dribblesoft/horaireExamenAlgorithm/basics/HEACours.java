package dribblesoft.horaireExamenAlgorithm.basics;


import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DataRepresntation.horaireExamen.ECours;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;

public class HEACours {
    private final ECours eCours;
    private final HEALocation location;
    private boolean placed;

    public HEACours(Cours cours) throws DatabaseAccessException, TriggerException {
        this.eCours = new ECours(cours);
        this.location = new HEALocation();
        this.placed = false;

        this.location.getLocationChangeTracker().addListener((obs, oldVal, newVal) -> {

        });
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || o.getClass() != this.getClass()) {
            return false;
        }
        HEACours comp = (HEACours) o;
        if (this.eCours.isParallele() && !comp.eCours.isParallele()) {
            return false;
        }
        if (!this.eCours.isParallele() && comp.eCours.isParallele()) {
            return false;
        }
        if (this.eCours.isParallele() && comp.eCours.isParallele()) {
            return this.eCours.getIdParallele() == comp.eCours.getIdParallele();
        }
        return this.eCours.getId() == comp.eCours.getId();
    }

    @Override
    public int hashCode() {
        if (this.eCours.isParallele()) {
            return this.eCours.getIdParallele();
        }
        return this.eCours.getId();
    }

    public HEALocation getLocation() {
        return this.location;
    }

    public ECours getECours() {
        return this.eCours;
    }

    public boolean isPlaced() {
        return this.placed;
    }

    public void setPlaced(boolean placed) {
        this.placed = placed;
    }
}