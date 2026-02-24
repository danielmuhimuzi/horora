package dribblesoft.horaireExamenAlgorithms;

import dribblesoft.DataRepresntation.DataModel.ContrainteExamen;

import java.time.LocalDate;

public class HEASlot implements Comparable<HEASlot> {
    private final int id;
    private final LocalDate jour;
    private final int indice;
    private boolean isFree;
    private ContrainteExamen.Importance importance; // Assuming Importance is an enum or class defined elsewhere

    /**
     * Constructor for HEASlot
     *
     * @param id The slot identifier
     * @param jour The date of the slot
     * @param indice The index of the slot
     */
    public HEASlot(int id, LocalDate jour, int indice) {
        this.id = id;
        this.jour = jour;
        this.indice = indice;
        this.isFree = true; // Default to free
    }

    public int getId() {
        return id;
    }

    public boolean isFree() {
        return isFree;
    }

    public void setFree(boolean free) {
        isFree = free;
    }

    public int getIndice() {
        return indice;
    }

    public LocalDate getJour() {
        return jour;
    }

    public ContrainteExamen.Importance getImportance() {
        return importance;
    }

    public void setImportance(ContrainteExamen.Importance importance) {
        this.importance = importance;
    }

    public boolean matches(HEASlot other) {
        return this.jour.equals(other.jour) && this.indice == other.indice;
    }

    @Override
    public int compareTo(HEASlot other) {
        int dateComparison = this.jour.compareTo(other.jour);
        if (dateComparison != 0) {
            return dateComparison;
        }
        return Integer.compare(this.indice, other.indice);
    }

    @Override
    public String toString() {
        return "HEASlot{" +
               "id=" + id +
               ", jour=" + jour +
               ", indice=" + indice +
               ", isFree=" + isFree +
               ", importance=" + importance +
               '}';
    }
}
