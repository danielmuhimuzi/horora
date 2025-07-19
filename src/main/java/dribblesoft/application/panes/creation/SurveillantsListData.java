package dribblesoft.application.panes.creation;

import dribblesoft.DataRepresntation.DataModel.Prof;
import dribblesoft.DataRepresntation.DataModel.Surveillant;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;

public class SurveillantsListData {

    private final Surveillant surv;
    private final BooleanProperty checkBoxState;
    private final BooleanProperty checkBoxEnabledState;
    private final IntegerProperty id;

    public SurveillantsListData(Surveillant surv) throws DatabaseAccessException, TriggerException {
        this.surv = surv;
        this.checkBoxState = new SimpleBooleanProperty(true);
        this.checkBoxEnabledState = new SimpleBooleanProperty(true);
        this.id = new SimpleIntegerProperty(0);
    }

    public SurveillantsListData(Prof prof) throws DatabaseAccessException, TriggerException {
        this.surv = new Surveillant(prof);
        this.checkBoxState = new SimpleBooleanProperty(true);
        this.checkBoxEnabledState = new SimpleBooleanProperty(false);
        this.id = new SimpleIntegerProperty(0);
    }

    public Surveillant getSurv() {
        return this.surv;
    }

    public BooleanProperty checkBoxStateProperty() {
        return this.checkBoxState;
    }

    public BooleanProperty checkBoxEnabledStateProperty() {
        return this.checkBoxEnabledState;
    }

    public IntegerProperty idProperty() {
        return this.id;
    }

    public void setId(int newId) {
        this.id.set(newId);
    }
}