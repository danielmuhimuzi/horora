/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.event.ActionEvent
 */
package dribblesoft.application.hcStepsNavigationHandler;


import dribblesoft.application.stages.HoraireConceptionStage;
import javafx.event.ActionEvent;

public class GoToNextStepHandler
extends HCStepsNavigationHandler {
    @Override
    public void handleAction(ActionEvent event) {
        if (this.isToExecute()) {
            HoraireConceptionStage.getInstance().goToNextStep();
        }
    }
}
