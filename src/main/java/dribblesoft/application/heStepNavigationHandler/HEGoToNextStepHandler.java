/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.event.ActionEvent
 */
package dribblesoft.application.heStepNavigationHandler;


import dribblesoft.application.hcStepsNavigationHandler.HCStepsNavigationHandler;
import dribblesoft.application.stages.HoraireExamenConceptionStage;
import javafx.event.ActionEvent;

public class HEGoToNextStepHandler
extends HCStepsNavigationHandler {
    int session;

    public HEGoToNextStepHandler(int session) {
        this.session = session;
    }

    @Override
    public void handleAction(ActionEvent event) {
        if (this.isToExecute()) {
            switch (this.session) {
                case 1: {
                    HoraireExamenConceptionStage.getInstanceS1().goToNextStep();
                    break;
                }
                case 2: {
                    HoraireExamenConceptionStage.getInstanceS2().goToNextStep();
                }
            }
        }
    }
}
