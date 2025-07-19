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
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.Query;
import dribblesoft.DatabaseAccess.RootAccess.QueryBuilderDirector;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.hcStepsNavigationHandler.HCStep8SaveHandler;
import dribblesoft.application.panes.creation.CSurveillantsListProf;
import dribblesoft.application.panes.creation.SurveillantsListData;
import dribblesoft.application.stages.SurveillanceExamenConceptionStage;
import dribblesoft.flyWeight.FlyWeight;
import dribblesoft.horaireSurveillanceAlgorithm.HSEAlgorithmCore;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;

public class HSInsertionSurveillantsHandler
extends HCStep8SaveHandler {
    private final CSurveillantsListProf surveillantsList;
    private final int flyweightArg;
    private final int session;

    public HSInsertionSurveillantsHandler(CSurveillantsListProf surveillantsList, int session) {
        this.surveillantsList = surveillantsList;
        this.session = session;
        this.flyweightArg = session == 1 ? 15 : 16;
    }

    public void handleAction(ActionEvent event) {
        Task<Void> backgroundTask = new Task<Void>(){

            protected Void call() {
                try {
                    Query query = new Query();
                    query.setTableName("SURVEILLANTS");
                    query.eraseData();
                    query.setQueryType(4);
                    query.setWhereClause("");
                    QueryBuilderDirector.execute(query);
                    query = new Query();
                    query.setTableName("HORAIRE_SURVEILLANCE_EX");
                    query.eraseData();
                    query.setQueryType(4);
                    query.setWhereClause("");
                    QueryBuilderDirector.execute(query);
                }
                catch (DatabaseAccessException e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.DELETE, e.getSource());
                }
                catch (TriggerException e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
                }
                for (SurveillantsListData data : HSInsertionSurveillantsHandler.this.surveillantsList.getDataModel()) {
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
                    FlyWeight.getFlyWeight(24).refresh();
                    FlyWeight.getFlyWeight(HSInsertionSurveillantsHandler.this.flyweightArg).refresh();
                }
                catch (DatabaseAccessException e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
                }
                catch (TriggerException e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
                }
                return null;
            }
        };

        backgroundTask.setOnSucceeded(workerStateEvent -> {
            try {
                HSEAlgorithmCore.getInstance(this.session).start();
            }
            catch (DatabaseAccessException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
            }
            catch (TriggerException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
            }
            if (this.session == 1) {
                SurveillanceExamenConceptionStage.getInstanceS1().goToNextStep();
            } else if (this.session == 2) {
                SurveillanceExamenConceptionStage.getInstanceS2().goToNextStep();
            }
        });

        new Thread(backgroundTask).start();
    }
}
