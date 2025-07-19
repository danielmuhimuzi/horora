/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.event.ActionEvent
 */
package dribblesoft.application.hsStepNavigationHandler;


import dribblesoft.application.hcStepsNavigationHandler.HCStepsNavigationHandler;
import dribblesoft.application.stages.SurveillanceExamenConceptionStage;
import javafx.event.ActionEvent;

public class HSGoToNextStepHandler
extends HCStepsNavigationHandler {
    int session;

    public HSGoToNextStepHandler(int session) {
        this.session = session;
    }

    @Override
    public void handleAction(ActionEvent event) {
        if (this.isToExecute()) {
            switch (this.session) {
                case 1: {
                    SurveillanceExamenConceptionStage.getInstanceS1().goToNextStep();
                    break;
                }
                case 2: {
                    SurveillanceExamenConceptionStage.getInstanceS2().goToNextStep();
                }
            }
        }
    }
}
