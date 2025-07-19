/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.application.Platform
 *  javafx.concurrent.Task
 *  javafx.event.ActionEvent
 */
package dribblesoft.application.hcStepsNavigationHandler;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.stages.HoraireConceptionStage;
import dribblesoft.flyWeight.FlyWeight;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;

public class HCUpdateClassesStructHandler
extends HCStepsNavigationHandler {
    private final StepExecutionBarrier barrier = HoraireConceptionStage.getInstance().getStepBarrier();

    @Override
    public void handleAction(final ActionEvent event) {
        Task<Void> updateTask = new Task<Void>(){

            protected Void call() {
                barrier.waitUntilStepCompleted(1);

                try {
                    for (BaseDataModel base : FlyWeight.getFlyWeight(2).getValues()) {
                        Classe classe = (Classe)base;
                        try {
                            classe.update();
                        }
                        catch (DatabaseAccessException e) {
                            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.UPDATE, e.getSource());
                        }
                        catch (TriggerException e) {
                            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
                        }
                        try {
                            Thread.sleep(10L);
                        }
                        catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            break;
                        }
                    }

                    FlyWeight.getFlyWeight(FlyWeight.HORAIRE_CLASSE).refresh();
                    FlyWeight.getFlyWeight(FlyWeight.HORAIRE_PROF).refresh();
                }
                catch (DatabaseAccessException e) {
                    Platform.runLater(() -> HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.INSERT, e.getSource()));
                    event.consume();
                }
                catch (TriggerException e) {
                    Platform.runLater(() -> HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e));
                    event.consume();
                }

                barrier.markStepCompleted(2);  // ← numéro de l'étape
                barrier.notifyAllSteps();

                return null;
            }
        };

        new Thread((Runnable)updateTask).start();
    }
}
