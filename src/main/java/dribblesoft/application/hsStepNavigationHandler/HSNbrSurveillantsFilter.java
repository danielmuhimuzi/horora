/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.event.ActionEvent
 *  javafx.event.EventHandler
 */
package dribblesoft.application.hsStepNavigationHandler;


import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.SalleExamen;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.ErrorDialog;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.panes.creation.CSurveillantsListProf;
import dribblesoft.application.panes.creation.SurveillantsListData;
import dribblesoft.flyWeight.FlyWeight;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class HSNbrSurveillantsFilter
implements EventHandler<ActionEvent> {
    private final CSurveillantsListProf surveillantsList;

    public HSNbrSurveillantsFilter(CSurveillantsListProf surveillantsList) {
        this.surveillantsList = surveillantsList;
    }

    public void handle(ActionEvent event) {
        int totalRequired = 0;
        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(12).getValues()) {
                SalleExamen salle = (SalleExamen)base;
                totalRequired += salle.getNbrSurveillants();
            }
        }
        catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
        }
        catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }
        int totalAvailable = this.surveillantsList.getDataModel().size();
        for (SurveillantsListData data : this.surveillantsList.getDataModel()) {
            if (data.checkBoxStateProperty().get()) continue;
            --totalAvailable;
        }
        if (totalAvailable < totalRequired) {
            ErrorDialog error = new ErrorDialog("Nombre insuffisant de surveillants", "Nombre insuffisant de surveillants", "Le nombre total de surveillants disponibles (" + totalAvailable + ") est insuffisant pour couvrir le besoin total (" + totalRequired + ").\n" + "Veuillez ajouter d'autres surveillants ou réactiver certains surveillants ignorés.");
            error.showAndWait();
            event.consume();
        }
    }
}
