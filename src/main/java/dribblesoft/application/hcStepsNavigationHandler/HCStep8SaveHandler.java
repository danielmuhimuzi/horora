/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.application.Platform
 *  javafx.concurrent.Task
 *  javafx.event.ActionEvent
 *  javafx.event.EventHandler
 */
package dribblesoft.application.hcStepsNavigationHandler;


import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class HCStep8SaveHandler
implements EventHandler<ActionEvent> {
    public void handle(ActionEvent event) {
                try {
                    for (BaseDataModel base : FlyWeight.getFlyWeight(1).getValues()) {
                        Cours cours = (Cours) base;
                        try {
                            cours.update();
                        } catch (DatabaseAccessException e) {
                            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.UPDATE, e.getSource());
                        } catch (TriggerException e) {
                            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
                        }
                        try {
                            Thread.sleep(10L);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            break;
                        }
                    }
                } catch (DatabaseAccessException e) {
                    Platform.runLater(() -> HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource()));
                } catch (TriggerException e) {
                    Platform.runLater(() -> HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e));
                }
    }
}
