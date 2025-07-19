/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.event.ActionEvent
 */
package dribblesoft.application.hcStepsNavigationHandler;


import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.ErrorDialog;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;
import javafx.event.ActionEvent;

public class HCMoutureAssignmentFilter
extends HCStepsNavigationHandler {
    @Override
    public void handleAction(ActionEvent event) {
        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(2).getValues()) {
                Classe classe = (Classe)base;
                Integer structId = classe.getStruct_horaire().getValeur();
                if (structId != null && structId != 0) continue;
                ErrorDialog error = new ErrorDialog("Assignation incomplète", "Des classes sont sans structure horaire", "Certaines classes n'ont pas encore reçu de structure horaire.\nVeuillez compléter l'assignation avant de continuer.");
                error.showAndWait();
                event.consume();
                return;
            }
        }
        catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.UPDATE, e.getSource());
        }
        catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }
    }
}
