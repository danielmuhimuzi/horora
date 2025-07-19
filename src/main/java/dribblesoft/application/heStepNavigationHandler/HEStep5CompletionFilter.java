/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.event.ActionEvent
 */
package dribblesoft.application.heStepNavigationHandler;


import dribblesoft.application.creationHoraireExamen.HEVerificationClasseContent;
import dribblesoft.application.creationHoraireExamen.HEVerificationClassePage;
import dribblesoft.application.dialogBoxes.ErrorDialog;
import dribblesoft.application.hcStepsNavigationHandler.HCStepsNavigationHandler;
import javafx.event.ActionEvent;

import java.util.ArrayList;

public class HEStep5CompletionFilter
extends HCStepsNavigationHandler {
    private final HEVerificationClasseContent content;

    public HEStep5CompletionFilter(HEVerificationClasseContent content) {
        this.content = content;
    }

    @Override
    public void handleAction(ActionEvent event) {
        ArrayList<HEVerificationClassePage> pagesToRemove = new ArrayList<HEVerificationClassePage>();
        for (HEVerificationClassePage page : this.content.getPages()) {
            if (page.getVer().isInvalid()) continue;
            pagesToRemove.add(page);
        }
        this.content.getPages().removeAll(pagesToRemove);
        if (!this.content.getPages().isEmpty()) {
            this.content.setPageCount(this.content.getPages().size());
            this.content.setCurrentPageIndex(0);
            ErrorDialog error = new ErrorDialog("Incohérences dans les horaires d'examen", "Certaines classes ont des horaires invalides", "Il existe encore des classes dont l'horaire des examens n'est pas compatible avec les contraintes des cours.\nVeuillez vérifier et corriger ces horaires avant de poursuivre.");
            error.showAndWait();
            event.consume();
        }
    }
}
