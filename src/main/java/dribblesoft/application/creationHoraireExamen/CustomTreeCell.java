/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.scene.control.TreeCell
 */
package dribblesoft.application.creationHoraireExamen;


import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DataRepresntation.DataModel.Option;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;
import javafx.scene.control.TreeCell;

public class CustomTreeCell
extends TreeCell<BaseDataModel> {
    private BaseDataModel base;

    CustomTreeCell() {
    }

    public void updateItem(BaseDataModel item, boolean empty) {
        super.updateItem(item, empty);
        this.base = item;
        if (item != null & !empty) {
            if (item instanceof Classe classe) {
                Option op = null;
                try {
                    op = (Option) FlyWeight.getFlyWeight(22).get(classe.getOption().getValeur());
                }
                catch (DatabaseAccessException e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
                }
                catch (TriggerException e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
                }
                String text = "";
                text = String.valueOf(text) + classe.getDegre().getValeur().chiffre() + "e ";
                assert op != null;
                text = String.valueOf(text) + op.getAbreviation().getValeur();
                String ordre = classe.getOrdre().getValeur();
                if (ordre != null && !ordre.isEmpty()) {
                    text = String.valueOf(text) + " " + ordre;
                }
                this.setText(text);
            } else if (item instanceof Cours cours) {
                this.setText(cours.getNom().getValeur());
                HEParallelDnDManager.configureAsSource(this);
            }
        }
    }

    public BaseDataModel getBase() {
        return this.base;
    }
}
