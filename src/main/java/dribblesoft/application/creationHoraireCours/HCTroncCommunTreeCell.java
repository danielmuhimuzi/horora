package dribblesoft.application.creationHoraireCours;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DataRepresntation.DataModel.Option;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;
import javafx.scene.control.TreeCell;

public class HCTroncCommunTreeCell extends TreeCell<BaseDataModel> {

    private BaseDataModel base;

    HCTroncCommunTreeCell() {
    }

    @Override
    public void updateItem(BaseDataModel item, boolean empty) {
        super.updateItem(item, empty);
        this.base = item;
        if (item != null && !empty) {
            if (item instanceof Classe classe) {
                Option op = null;
                try {
                    op = (Option) FlyWeight.getFlyWeight(22).get(classe.getOption().getValeur());
                } catch (DatabaseAccessException e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
                } catch (TriggerException e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
                }

                StringBuilder text = new StringBuilder();
                text.append(classe.getDegre().getValeur().chiffre()).append("e ");
                if (op != null) {
                    text.append(op.getAbreviation().getValeur());
                }
                String ordre = classe.getOrdre().getValeur();
                if (ordre != null && !ordre.isEmpty()) {
                    text.append(" ").append(ordre);
                }
                this.setText(text.toString());

            } else if (item instanceof Cours cours) {
                this.setText(cours.getNom().getValeur());
                HCTroncCommunDnDManager.configureAsSource(this);
            }
        } else {
            this.setText(null);
        }
    }

    public BaseDataModel getBase() {
        return this.base;
    }
}