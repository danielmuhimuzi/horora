/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.event.ActionEvent
 */
package dribblesoft.application.heStepNavigationHandler;


import dribblesoft.application.creationHoraireExamen.HEParallelContent;
import dribblesoft.application.dialogBoxes.ErrorDialog;
import dribblesoft.application.hcStepsNavigationHandler.HCStepsNavigationHandler;
import javafx.event.ActionEvent;

public class HEPreventIfUnsavedParallel
extends HCStepsNavigationHandler {
    private final HEParallelContent content;

    public HEPreventIfUnsavedParallel(HEParallelContent content, int session) {
        this.content = content;
    }

    @Override
    public void handleAction(ActionEvent event) {
        if (!this.content.savedProperty().get()) {
            ErrorDialog error = new ErrorDialog("Enregistrement cours parallèles", "Erreur d'enregistrement cours parallèles", "Rassurez-vous que tous les cours parallèles créés ont été enregistrés avant de poursuivre.");
            error.showAndWait();
            event.consume();
        }
    }
}
