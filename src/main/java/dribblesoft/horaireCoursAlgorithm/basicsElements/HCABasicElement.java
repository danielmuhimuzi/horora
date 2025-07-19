package dribblesoft.horaireCoursAlgorithm.basicsElements;

import dribblesoft.horaireCoursAlgorithm.utility.HCAPlage;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;

public class HCABasicElement implements Comparable<HCABasicElement> {
    private final HCACours cours;
    private final HCALocation location;
    private final BooleanProperty placed;
    private final DoubleProperty changetracker;
    private int priority;
    private int rowPriority;
    private static int priorityBase = 0;

    public HCABasicElement(HCACours cours) {
        this.cours = cours;
        this.location = new HCALocation();
        this.placed = new SimpleBooleanProperty(false);
        this.changetracker = new SimpleDoubleProperty(0.0);
        this.computePriority();
    }

    public HCACours getCours() {
        return this.cours;
    }

    public HCALocation getLocation() {
        return this.location;
    }

    public boolean getPlaced() {
        return this.placed.get();
    }

    public void setPlaced(boolean placed) {
        this.placed.set(placed);
    }

    public BooleanProperty placedProperty() {
        return this.placed;
    }

    public void setLocation(HCAPlage plage) {
        this.location.setJournee(plage.getJournee());
        this.location.setDebut(plage.getDebut());
        this.location.setFin(plage.getDebut() + plage.getNbrHeures() - 1);
        double old = this.changetracker.get();
        this.changetracker.set(old + 1.0);
    }

    public DoubleProperty getLocationChangeTracker() {
        return this.changetracker;
    }

    public boolean traverseCell(int indiceCell) {
        int debut = this.location.getDebut();
        int fin = this.location.getFin();
        return debut <= indiceCell && indiceCell <= fin;
    }

    public int getPriority() {
        return this.priority;
    }

    public int getRowPrioority() {
        return this.rowPriority;
    }

    private void computePriority() {
        int sizeCl = this.getCours().listClasses().size();
        int nbrHeures = this.getCours().nbrHConsProperty().get();
        this.rowPriority = sizeCl + nbrHeures;
        this.priority = this.rowPriority * 100000 + ++priorityBase;
    }

    @Override
    public int compareTo(HCABasicElement comp) {
        return Integer.compare(this.priority, comp.priority);
    }
}
