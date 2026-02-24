/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.concurrent.Task
 *  javafx.event.ActionEvent
 *  javafx.event.EventHandler
 */
package dribblesoft.application.hsStepNavigationHandler;


import dribblesoft.DataRepresntation.DataModel.Surveillant;
import dribblesoft.DataRepresntation.Utility.SessionExamen;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.DatabaseObjects;
import dribblesoft.DatabaseAccess.RootAccess.Query;
import dribblesoft.DatabaseAccess.RootAccess.QueryBuilderDirector;
import dribblesoft.DatabaseAccess.RootAccess.QueryTypes;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.hcStepsNavigationHandler.HCStepsNavigationHandler;
import dribblesoft.application.panes.creation.CSurveillantsListProf;
import dribblesoft.application.panes.creation.SurveillantsListData;
import dribblesoft.flyWeight.FlyWeight;
import dribblesoft.horaireSurveillanceAlgorithm.HSEAlgorithmCore;
import javafx.event.ActionEvent;

public class HSInsertionSurveillantsHandler
extends HCStepsNavigationHandler {
    private final CSurveillantsListProf surveillantsList;
    private final int flyweightArg;
    private final int session;

    public HSInsertionSurveillantsHandler(CSurveillantsListProf surveillantsList, int session) {
        this.surveillantsList = surveillantsList;
        this.session = session;
        this.flyweightArg = session == SessionExamen.PREMIER_SEMESTRE ? FlyWeight.HORAIRE_EX_SURV_SURV1 : FlyWeight.HORAIRE_EX_SURV_SURV2;
    }

    public void handleAction(ActionEvent event) {
        try {
            Query query = new Query();
            query.setTableName(DatabaseObjects.SURVEILLANTS);
            query.eraseData();
            query.setQueryType(QueryTypes.DELETE);
            QueryBuilderDirector.execute(query);

            query = new Query();
            query.setTableName(DatabaseObjects.HOR_SURV_EX);
            query.eraseData();
            query.setQueryType(QueryTypes.DELETE);
            QueryBuilderDirector.execute(query);
        }
        catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.DELETE, e.getSource());
        }
        catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }

        for (SurveillantsListData data : this.surveillantsList.getDataModel()) {
            if (!data.checkBoxStateProperty().get()) continue;
            Surveillant surveillant = data.getSurv();
            try {
                surveillant.insert();
            }
            catch (DatabaseAccessException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.INSERT, e.getSource());
            }
            catch (TriggerException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
            }
        }

        try {
            FlyWeight.getFlyWeight(FlyWeight.SURVEILLANTS).refresh();
            FlyWeight.getFlyWeight(flyweightArg).refresh();
        }
        catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
        }
        catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }

        try {
            HSEAlgorithmCore.getInstance(this.session).start();
        }
        catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
        }
        catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }
    }
}
