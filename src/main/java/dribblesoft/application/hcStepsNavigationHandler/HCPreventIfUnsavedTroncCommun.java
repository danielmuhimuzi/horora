/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.event.ActionEvent
 */
package dribblesoft.application.hcStepsNavigationHandler;


import dribblesoft.application.creationHoraireCours.HCTroncCommunContent;
import dribblesoft.application.dialogBoxes.ErrorDialog;
import javafx.event.ActionEvent;

public class HCPreventIfUnsavedTroncCommun
extends HCStepsNavigationHandler {
    private final HCTroncCommunContent content;

    public HCPreventIfUnsavedTroncCommun(HCTroncCommunContent content) {
        this.content = content;
    }

    @Override
    public void handleAction(ActionEvent event) {
        if (!this.content.savedProperty().get()) {
            ErrorDialog error = new ErrorDialog("Enregistrement Tronc-commun", "Erreur d'enregistrement des bloc tronc-commun", "Rassurez-vous que tous les blocs tronc-communs créés ont été enregistrés avant de poursuivre.");
            error.showAndWait();
            event.consume();
        }
    }
}
