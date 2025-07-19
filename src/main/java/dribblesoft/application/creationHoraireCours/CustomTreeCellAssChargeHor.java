package dribblesoft.application.creationHoraireCours;

import dribblesoft.DataRepresntation.DataModel.*;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TreeCell;

public class CustomTreeCellAssChargeHor extends TreeCell<BaseDataModel> {

    private BaseDataModel base;

    public CustomTreeCellAssChargeHor() {
        // Constructeur vide
    }

    @Override
    public void updateItem(BaseDataModel item, boolean empty) {
        super.updateItem(item, empty);
        this.base = item;

        if (item != null && !empty) {
            if (item instanceof Option option) {
                setText(option.getNom().getValeur());
                setGraphic(null);

            } else if (item instanceof Classe classe) {
                StringBuilder sb = new StringBuilder();
                Option opt = null;
                try {
                    opt = (Option) FlyWeight.getFlyWeight(22).get(classe.getOption().getValeur());
                } catch (DatabaseAccessException dae) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
                } catch (TriggerException te) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                }

                sb.append(classe.getDegre().getValeur().chiffre()).append("e ");
                if (opt != null) {
                    sb.append(opt.getAbreviation().getValeur());
                }

                String ordre = classe.getOrdre().getValeur();
                if (ordre != null && !ordre.isEmpty()) {
                    sb.append(" ").append(ordre);
                }

                setText(sb.toString());
                setGraphic(null);

            } else if (item instanceof Cours cours) {
                StringBuilder sb = new StringBuilder();
                sb.append(cours.getNom().getValeur());
                CheckBox cb = new CheckBox();
                cb.setDisable(true);

                if (cours.getProf().getValeur() != 0) {
                    cb.setSelected(true);
                    try {
                        Prof prof = (Prof) FlyWeight.getFlyWeight(3).get(cours.getProf().getValeur());
                        String nomProf = String.format("%c.%c.%s",
                                prof.getNom().getValeur().charAt(0),
                                prof.getPostNom().getValeur().charAt(0),
                                prof.getPrenom().getValeur());
                        sb.append("\n(").append(nomProf).append(")");
                    } catch (DatabaseAccessException dae) {
                        HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
                    } catch (TriggerException te) {
                        HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                    }
                } else {
                    cb.setSelected(false);
                }

                setText(sb.toString());
                setGraphic(cb);
                HCAssChargeHorProf6DnDManager.configureAsSource(this);
            }

        } else {
            setText(null);
            setGraphic(null);
        }
    }

    public BaseDataModel getBase() {
        return base;
    }
}