/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.event.ActionEvent
 */
package dribblesoft.application.hsStepNavigationHandler;


import dribblesoft.application.creationHoraireSurveillance.AssignerNbrSurvAuxSalles;
import dribblesoft.application.hcStepsNavigationHandler.HCStepsNavigationHandler;
import javafx.event.ActionEvent;

public class UpdateNbrSallesHandler
extends HCStepsNavigationHandler {
    private final AssignerNbrSurvAuxSalles content;

    public UpdateNbrSallesHandler(AssignerNbrSurvAuxSalles content) {
        this.content = content;
    }

    @Override
    public void handleAction(ActionEvent event) {
        this.content.updateNbrSurveillants();
    }
}
