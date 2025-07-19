/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.event.ActionEvent
 */
package dribblesoft.application.seStepNavigationHandler;

import dribblesoft.application.hcStepsNavigationHandler.HCStepsNavigationHandler;
import dribblesoft.application.stages.SalleExamenStage;
import javafx.event.ActionEvent;

public class SEGoToNextStepHandler
extends HCStepsNavigationHandler {
    @Override
    public void handleAction(ActionEvent event) {
        if (this.isToExecute()) {
            SalleExamenStage.getInstance().goToNextStep();
        }
    }
}
