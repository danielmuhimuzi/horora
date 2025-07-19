/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.event.ActionEvent
 */
package dribblesoft.application.hcStepsNavigationHandler;


import dribblesoft.application.creationHoraireCours.HCVerificationProfContent;
import dribblesoft.application.creationHoraireCours.HCVerificationProfPage;
import dribblesoft.application.dialogBoxes.ErrorDialog;
import javafx.event.ActionEvent;

import java.util.ArrayList;

public class HCStep9CompletionFilter
extends HCStepsNavigationHandler {
    private final HCVerificationProfContent content;

    public HCStep9CompletionFilter(HCVerificationProfContent content) {
        this.content = content;
    }

    @Override
    public void handleAction(ActionEvent event) {
        ArrayList<HCVerificationProfPage> pagesToRemove = new ArrayList<HCVerificationProfPage>();
        for (HCVerificationProfPage page : this.content.getPages()) {
            if (!page.chargeHoraireCompatible()) continue;
            page.update();
            pagesToRemove.add(page);
        }
        this.content.getPages().removeAll(pagesToRemove);
        if (!this.content.getPages().isEmpty()) {
            this.content.setPageCount(this.content.getPages().size());
            this.content.setCurrentPageIndex(0);
            ErrorDialog error = new ErrorDialog("Contraintes horaires non valides", "Certains enseignants ont des volumes horaires incohérents", "Il existe encore des enseignants pour lesquels le volume horaire des cours n'est pas conforme au nombre d'heures disponibles dans leur horaire. Veuillez ajuster les contraintes avant de poursuivre.");
            error.showAndWait();
            event.consume();
        }
    }
}
