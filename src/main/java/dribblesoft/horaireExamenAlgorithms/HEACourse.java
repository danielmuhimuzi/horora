package dribblesoft.horaireExamenAlgorithms;

import dribblesoft.DataRepresntation.DataModel.ContrainteClasse;
import dribblesoft.DataRepresntation.DataModel.ContrainteExamen;
import dribblesoft.DataRepresntation.horaireExamen.ECours;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.flyWeight.FlyWeight;

import java.util.ArrayList;
import java.util.List;

public class HEACourse implements Comparable<HEACourse> {
    private final int id;
    private final int classe;
    private final int teacher;
    private final int parallelId;
    private HEASlot slot;
    private final List<HEASlot> suitableSlots;
    private final int status;
    private final ContrainteExamen.Importance importance;
    private boolean placed;

    public HEACourse(ECours cours) throws TriggerException, DatabaseAccessException {
        this.id = cours.getId();
        this.classe = cours.getClasse();
        this.teacher = cours.getProf();

        if(cours.isParallele()) {
            this.parallelId = cours.getIdParallele();
        } else {
            this.parallelId = 0; // No parallel
        }

        this.suitableSlots = new ArrayList<>();

        this.status = cours.getStatutEx();
        this.importance = cours.getImportance();

        this.placed = false;
    }

    public HEASlot getSlot() {
        return slot;
    }

    public void setSlot(HEASlot slot) {
        this.slot = slot;
        this.placed = slot != null;
    }

    public int getClasse() {
        return classe;
    }

    public int getTeacher() {
        return teacher;
    }

    public int getParallelId() {
        return parallelId;
    }

    public List<HEASlot> getSuitableSlots() {
        return suitableSlots;
    }

    public int getStatus() {
        return status;
    }

    public ContrainteExamen.Importance getImportance() {
        return importance;
    }

    public boolean isPlaced() {
        return placed;
    }

    public int getId() {
        return id;
    }

    @Override
    public int compareTo(HEACourse o) {
        // First compare importance: BLOCUS < MAJOR < MINOR (ascending order)
        // Since the enum is defined in an awkward order, we need to manually define the comparison
        if (this.importance != o.importance) {
            if (this.importance == ContrainteExamen.Importance.BLOCUS) {
                return -1; // BLOCUS comes first
            } else if (o.importance == ContrainteExamen.Importance.BLOCUS) {
                return 1;
            } else if (this.importance == ContrainteExamen.Importance.MAJEUR) {
                return -1; // MAJOR comes before MINOR
            } else {
                return 1; // MINOR comes last
            }
        }

        // Compare parallel status: not parallel (0) < parallel (non-zero)
        if ((this.parallelId == 0) != (o.parallelId == 0)) {
            return this.parallelId == 0 ? -1 : 1;
        }

        // If both are parallel, compare their ContrainteClass lists sizes
        if (this.parallelId != 0) {
            try {
                ContrainteClasse thisConstraint = (ContrainteClasse) FlyWeight.getFlyWeight(FlyWeight.PARALLELE).get(this.id);
                ContrainteClasse otherConstraint = (ContrainteClasse) FlyWeight.getFlyWeight(FlyWeight.PARALLELE).get(o.id);

                int sizeComparison = Integer.compare(thisConstraint.getListClasse().size(), otherConstraint.getListClasse().size());
                if (sizeComparison != 0)
                    return sizeComparison;
            } catch (DatabaseAccessException | TriggerException e) {
                // If error occurs during flyweight access, fall back to comparing IDs
                System.err.println("Error accessing FlyWeight: " + e.getMessage());
            }
        }

        // Otherwise compare course IDs
        return Integer.compare(this.id, o.id);
    }

    @Override
    public String toString() {
        return "HEACourse{" +
                "id=" + id +
                ", classe=" + classe +
                ", teacher=" + teacher +
                ", parallelId=" + parallelId +
                ", slot=" + (slot != null ? slot.toString() : "null") +
                ", suitableSlotsCount=" + suitableSlots.size() +
                ", status=" + status +
                ", importance=" + importance +
                ", placed=" + placed +
                '}';
    }
}
