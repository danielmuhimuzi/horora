package dribblesoft.horaireExamenAlgorithm.basics;

import dribblesoft.DataRepresntation.horaireExamen.DayEx;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;

public class HEALocation {
    private final ObjectProperty<DayEx> day = new SimpleObjectProperty<>();
    private final IntegerProperty indice = new SimpleIntegerProperty();
    private final IntegerProperty locationChangeTracker = new SimpleIntegerProperty(0);

    public DayEx getDayEx() {
        return this.day.get();
    }

    public void setDayEx(DayEx dayEx) {
        this.day.set(dayEx);
    }

    public ObjectProperty<DayEx> getDayProperty() {
        return this.day;
    }

    public int getIndice() {
        return this.indice.get();
    }

    public void setIndice(int indice) {
        this.indice.set(indice);
    }

    public IntegerProperty getIndicePropery() {
        return this.indice;
    }

    public void setLocation(DayEx day, int indice) {
        this.day.set(day);
        this.indice.set(indice);
        this.locationChangeTracker.set(this.locationChangeTracker.get() + 1);
    }

    public IntegerProperty getLocationChangeTracker() {
        return this.locationChangeTracker;
    }
}