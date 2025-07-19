/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.scene.control.TreeCell
 */
package dribblesoft.application.creationHoraireExamen;


import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Option;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;
import javafx.scene.control.TreeCell;

public class CustomTreeCellHEContrainteCoursLeft
extends TreeCell<BaseDataModel> {
    private BaseDataModel base;

    CustomTreeCellHEContrainteCoursLeft() {
    }

    public void updateItem(BaseDataModel item, boolean empty) {
        super.updateItem(item, empty);
        if (item != null && !empty) {
            if (item instanceof Option option) {
                this.setText(option.getNom().getValeur());
            } else {
                if (item instanceof Classe classe) {
                    try {
                        Option op = (Option) FlyWeight.getFlyWeight(22).get(classe.getOption().getValeur());
                        String text = String.valueOf(classe.getDegre().getValeur().chiffre()) + "e " + op.getAbreviation().getValeur();
                        String ordre = classe.getOrdre().getValeur();
                        if (ordre != null && !ordre.isEmpty()) {
                            text = String.valueOf(text) + " " + ordre;
                        }
                        this.setText(text);
                    }
                    catch (DatabaseAccessException e) {
                        HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
                    }
                    catch (TriggerException e) {
                        HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
                    }
                }
            }
            this.setGraphic(null);
        } else {
            this.setText(null);
            this.setGraphic(null);
        }
    }

    public BaseDataModel getBase() {
        return this.base;
    }
}
