/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.event.ActionEvent
 */
package dribblesoft.application.heStepNavigationHandler;


import dribblesoft.DataRepresntation.DataModel.StructHorExAssigner;
import dribblesoft.application.dialogBoxes.ErrorDialog;
import dribblesoft.application.hcStepsNavigationHandler.HCStepsNavigationHandler;
import javafx.event.ActionEvent;

public class HEMoutureAssignmentFilter
extends HCStepsNavigationHandler {
    private final int session;

    public HEMoutureAssignmentFilter(int session) {
        this.session = session;
    }

    @Override
    public void handleAction(ActionEvent event) {
        for (StructHorExAssigner assigner : StructHorExAssigner.getAssignerList(this.session)) {
            Integer structId = assigner.getStruct();
            if (structId != null && structId != 0) continue;
            ErrorDialog error = new ErrorDialog("Assignation incomplète", "Des classes sont sans structure d'horaire des examens", "Certaines classes n'ont pas encore reçu de structure d'horaire des examens.\nVeuillez compléter l'assignation avant de continuer.");
            error.showAndWait();
            event.consume();
            return;
        }
    }
}
