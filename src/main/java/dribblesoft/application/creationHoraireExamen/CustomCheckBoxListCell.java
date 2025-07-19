/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.beans.property.BooleanProperty
 *  javafx.beans.value.ObservableValue
 *  javafx.scene.control.cell.CheckBoxListCell
 *  javafx.util.Callback
 *  javafx.util.StringConverter
 */
package dribblesoft.application.creationHoraireExamen;

import dribblesoft.DataRepresntation.DataModel.Classe;
import javafx.beans.property.BooleanProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.cell.CheckBoxListCell;
import javafx.util.Callback;
import javafx.util.StringConverter;

class CustomCheckBoxListCell
extends CheckBoxListCell<Classe> {
    private final Callback<Classe, BooleanProperty> disabled;

    public CustomCheckBoxListCell(Callback<Classe, ObservableValue<Boolean>> selected, Callback<Classe, BooleanProperty> disabled, StringConverter<Classe> converter) {
        super(selected, converter);
        this.disabled = disabled;
    }

    public void updateItem(Classe item, boolean empty) {
        super.updateItem(item, empty);
        if (!(item == null | empty)) {
            BooleanProperty disabledProperty = (BooleanProperty)this.disabled.call(item);
            disabledProperty.addListener((obs, oldV, newV) -> this.setDisable((boolean)newV));
        }
    }
}
