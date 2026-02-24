package dribblesoft.horaireCoursAlgorithms;

import dribblesoft.DataRepresntation.Utility.Paire;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class HCASlot implements Comparable<HCASlot>{
    private final int id;
    private final int startTime;
    private final int endTime;
    private final int dayOfWeek;
    private int weight = 0; // Default weight
    private boolean isFree;
    private boolean occupied;
    private Paire<Integer, Integer> key;
    private Set<HCASlot> linkedSlots;

    public HCASlot(int id, int No, int startTime, int endTime, int dayOfWeek) {
        this.id = id;
        this.startTime = startTime;
        this.endTime = endTime;
        this.dayOfWeek = dayOfWeek;
        this.isFree = true; // Initialize as free by default
        this.occupied = false;
        this.key = new Paire<>(id, No);
        this.linkedSlots = new HashSet<>();
        this.linkedSlots.add(this);
    }

    /**
     * Constructor without an ID for slots that aren't associated with a specific course yet
     *
     * @param startTime the start time of the slot
     * @param endTime the end time of the slot
     * @param dayOfWeek the day of week (1=Monday to 6=Saturday)
     */
    public HCASlot(int startTime, int endTime, int dayOfWeek) {
        this.id = 0; // Use 0 as default ID when not specified
        this.startTime = startTime;
        this.endTime = endTime;
        this.dayOfWeek = dayOfWeek;
        this.isFree = true; // Initialize as free by default
    }

    public int getStartTime() {
        return startTime;
    }

    public int getEndTime() {
        return endTime;
    }

    public int getDayOfWeek() {
        return dayOfWeek;
    }

    public boolean isFree() {
        return isFree;
    }

    public void  setFree(boolean free){
        this.isFree = free;
    }

    public int getId() {
        return id;
    }

    public int getWeight() {
        return weight;
    }

    /**
     * Incrémente le poids du slot par la valeur spécifiée
     * @param value la valeur d'incrémentation
     */
    public void incrementWeight(int value) {
        this.weight += value;

        if(value != 0) {
            this.isFree = false; // Update isFree based on weight
        }
    }

    /**
     * Décrémente le poids du slot par la valeur spécifiée
     * @param value la valeur de décrémentation
     */
    public void decrementWeight(int value) {
        this.weight -= value;
        this.isFree = this.weight == 0;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof HCASlot other)) return false;
        return startTime == other.startTime && endTime == other.endTime && dayOfWeek == other.dayOfWeek && this.key.equals(other.key);
    }

    @Override
    public int hashCode() {
        return Objects.hash(startTime, endTime, dayOfWeek, key);
    }

    public boolean matches(HCASlot other) {
        return startTime == other.startTime && endTime == other.endTime && dayOfWeek == other.dayOfWeek;
    }

    @Override
    public int compareTo(HCASlot o) {
        // First compare by day of week
        int dayComparison = Integer.compare(this.dayOfWeek, o.dayOfWeek);
        if (dayComparison != 0) {
            return dayComparison;
        }

        // If same day, compare by start time
        int startTimeComparison = Integer.compare(this.startTime, o.startTime);
        if (startTimeComparison != 0) {
            return startTimeComparison;
        }

        // If same start time, compare by end time
        return Integer.compare(this.endTime, o.endTime);
    }

    public int compareUsingWeight(HCASlot o) {
        // Compare by weight first
        return Integer.compare(this.weight, o.weight);
    }

    /**
     * Vérifie si ce slot chevauche un intervalle de temps donné
     * @param start heure de début de l'autre intervalle
     * @param end heure de fin de l'autre intervalle
     * @return vrai s'il y a un indice horaire commun, faux sinon
     */
    private boolean traverse(int start, int end) {
        // Deux intervalles se chevauchent si et seulement si:
        // Le début du premier est avant la fin du second ET le début du second est avant la fin du premier
        // Cette formule garantit la symétrie: A.traverse(B) = B.traverse(A)
        return this.startTime <= end && start <= this.endTime;
    }

    /**
     * Vérifie si ce slot chevauche un autre slot
     * @param other l'autre slot à vérifier
     * @return vrai s'ils sont le même jour et partagent au moins un indice horaire commun, faux sinon
     */
    public boolean traverse(HCASlot other) {
        // Vérifier d'abord si c'est le même jour, puis vérifier le chevauchement temporel
        return dayOfWeek == other.dayOfWeek && traverse(other.startTime, other.endTime);
    }

    /**
     * Returns a string representation of this slot
     * @return String with the slot's day, time range, id, weight and free status
     */
    @Override
    public String toString() {
        String day = switch (dayOfWeek) {
            case 1 -> "Monday";
            case 2 -> "Tuesday";
            case 3 -> "Wednesday";
            case 4 -> "Thursday";
            case 5 -> "Friday";
            case 6 -> "Saturday";
            default -> "Unknown";
        };

        return "HCASlot{id=" + id +
               ", day=" + day +
               ", time=" + startTime + "-" + endTime +
               ", weight=" + weight +
               ", isFree=" + isFree + "}";
    }

    public boolean isOccupied() {
        return occupied;
    }

    public void setOccupied(boolean occupied) {
        this.occupied = occupied;
    }

    public Set<HCASlot> getLinkedSlots() {
        return linkedSlots;
    }

    public void setLinkedSlots(Set<HCASlot> slots) {
        this.linkedSlots.addAll(slots);
    }
}
