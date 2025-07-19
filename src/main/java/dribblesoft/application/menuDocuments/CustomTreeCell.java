package dribblesoft.application.menuDocuments;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Option;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.dialogBoxes.HororaErrorAlert.HororaErrorType;
import dribblesoft.flyWeight.FlyWeight;
import javafx.scene.control.TreeCell;

class CustomTreeCell extends TreeCell<BaseDataModel> {

    private BaseDataModel base;

    public CustomTreeCell() {
        // Constructeur vide
    }

    @Override
    public void updateItem(BaseDataModel item, boolean empty) {
        super.updateItem(item, empty);
        this.base = item;

        if (empty || item == null) {
            setText(null);
            setGraphic(null);
            return;
        }

        if (item instanceof Option op) {
            String nom = op.getNom().getValeur();
            String abbr = op.getAbreviation().getValeur();
            setText(nom + " (" + abbr + ")");
        } else if (item instanceof Classe classe) {
            Option op = null;
            try {
                op = (Option) FlyWeight.getFlyWeight(22).get(classe.getOption().getValeur());
            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorType.SELECT, dae.getSource());
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorType.TRIGGER, te);
            }

            StringBuilder sb = new StringBuilder();
            sb.append(classe.getDegre().getValeur().chiffre()).append("e ");
            if (op != null) {
                sb.append(op.getAbreviation().getValeur());
            }

            String ordre = classe.getOrdre().getValeur();
            if (ordre != null && !ordre.isEmpty()) {
                sb.append(" ").append(ordre);
            }

            setText(sb.toString());
        }
    }

    public BaseDataModel getBase() {
        return this.base;
    }
}