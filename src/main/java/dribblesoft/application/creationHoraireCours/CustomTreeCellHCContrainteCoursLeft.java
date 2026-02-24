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
                    Option opt = (Option) FlyWeight.getFlyWeight(FlyWeight.OPTION).get(classe.getOption().getValeur());
                    String sb = classe.getDegre().getValeur().chiffre() + "e " +
                            opt.getAbreviation().getValeur();

                    setText(sb);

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