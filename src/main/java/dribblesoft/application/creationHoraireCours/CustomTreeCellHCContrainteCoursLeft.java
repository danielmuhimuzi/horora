package dribblesoft.application.creationHoraireCours;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Option;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;
import javafx.scene.control.TreeCell;

public class CustomTreeCellHCContrainteCoursLeft extends TreeCell<BaseDataModel> {

    public CustomTreeCellHCContrainteCoursLeft() {
        // Constructeur par défaut
    }

    @Override
    public void updateItem(BaseDataModel item, boolean empty) {
        super.updateItem(item, empty);

        if (item != null && !empty) {
            if (item instanceof Option option) {
                setText(option.getNom().getValeur());
            } else if (item instanceof Classe classe) {
                try {
                    Option opt = (Option) FlyWeight.getFlyWeight(22).get(classe.getOption().getValeur());
                    StringBuilder sb = new StringBuilder();
                    sb.append(classe.getDegre().getValeur().chiffre()).append("e ");
                    sb.append(opt.getAbreviation().getValeur());

                    String ordre = classe.getOrdre().getValeur();
                    if (ordre != null && !ordre.isEmpty()) {
                        sb.append(" ").append(ordre);
                    }

                    setText(sb.toString());

                } catch (DatabaseAccessException dae) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
                } catch (TriggerException te) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                }
            }

            setGraphic(null);
        } else {
            setText(null);
            setGraphic(null);
        }
    }
}