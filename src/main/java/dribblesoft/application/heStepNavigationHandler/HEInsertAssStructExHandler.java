/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.application.Platform
 *  javafx.event.ActionEvent
 */
package dribblesoft.application.heStepNavigationHandler;


import dribblesoft.DataRepresntation.DataModel.StructHorExAssigner;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.hcStepsNavigationHandler.HCStepsNavigationHandler;
import javafx.application.Platform;
import javafx.event.ActionEvent;

public class HEInsertAssStructExHandler
extends HCStepsNavigationHandler {
    int session;

    public HEInsertAssStructExHandler(int session) {
        this.session = session;
    }

    @Override
    public void handleAction(ActionEvent event) {
        try {
            try {
                StructHorExAssigner.deleteAll(this.session);
            }
            catch (DatabaseAccessException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.DELETE, e.getSource());
            }
            catch (TriggerException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
            }
            for (StructHorExAssigner assigner : StructHorExAssigner.getAssignerList(this.session)) {
                if (!assigner.isInserted()) {
                    assigner.insert();
                }
                try {
                    Thread.sleep(10L);
                }
                catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        catch (DatabaseAccessException e) {
            Platform.runLater(() -> HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.INSERT, e.getSource()));
        }
        catch (TriggerException e) {
            Platform.runLater(() -> HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e));
        }
    }
}
