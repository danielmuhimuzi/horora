/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.event.ActionEvent
 *  javafx.event.EventHandler
 */
package dribblesoft.application.hcStepsNavigationHandler;


import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.ErrorDialog;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;
import javafx.event.ActionEvent;

public class HCStep8CoursAssignmentFilter
extends HCStepsNavigationHandler {

    public void handleAction(ActionEvent event) {
        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(1).getValues()) {
                Cours cours = (Cours)base;
                if (cours.getProf().getValeur() != null && cours.getProf().getValeur() != 0) continue;
                ErrorDialog error = new ErrorDialog("Cours non assignés", "Affectations incomplètes", "Certains cours n'ont pas encore été assignés à un enseignant. Veuillez compléter les assignations avant de continuer.");
                error.showAndWait();
                event.consume();
                return;
            }
        }
        catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
        }
        catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }
    }
}
