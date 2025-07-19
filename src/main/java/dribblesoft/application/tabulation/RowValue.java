package dribblesoft.application.tabulation;

import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;

public class RowValue<T> {
    private final ReadOnlyIntegerWrapper id;
    private final ReadOnlyObjectWrapper<T> value;

    public RowValue(T value) {
        this.id = new ReadOnlyIntegerWrapper();
        this.value = new ReadOnlyObjectWrapper<>(value);
    }

    public RowValue(int id, T value) {
        this(value);
        this.id.set(id);
    }

    public void setValue(T value) {
        this.value.set(value);
    }

    public void setId(int id) {
        this.id.set(id);
    }

    public T getValue() {
        return value.get();
    }

    public int getId() {
        return id.get();
    }

    public ReadOnlyIntegerProperty getIdProperty() {
        return id.getReadOnlyProperty();
    }

    public ReadOnlyObjectProperty<T> getValueProperty() {
        return value.getReadOnlyProperty();
    }
}