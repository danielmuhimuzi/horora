/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.event.ActionEvent
 */
package dribblesoft.application.hcStepsNavigationHandler;


import dribblesoft.application.creationHoraireCours.HCVerificationClasseContent;
import dribblesoft.application.creationHoraireCours.HCVerificationClassePage;
import dribblesoft.application.dialogBoxes.ErrorDialog;
import javafx.event.ActionEvent;

import java.util.ArrayList;

public class HCStep6CompletionFilter
extends HCStepsNavigationHandler {
    private final HCVerificationClasseContent content;

    public HCStep6CompletionFilter(HCVerificationClasseContent content) {
        this.content = content;
    }

    @Override
    public void handleAction(ActionEvent event) {
        ArrayList<HCVerificationClassePage> pagesToRemove = new ArrayList<HCVerificationClassePage>();
        for (HCVerificationClassePage page : this.content.getPages()) {
            if (!page.areContraintesCoursCorrect() || !page.chargeHoraireCompatible()) continue;
            page.update();
            pagesToRemove.add(page);
        }
        this.content.getPages().removeAll(pagesToRemove);
        if (!this.content.getPages().isEmpty()) {
            this.content.setPageCount(this.content.getPages().size());
            this.content.setCurrentPageIndex(0);
            ErrorDialog error = new ErrorDialog("Contraintes horaires non valides", "Certaines classes ont des volumes horaires incoh\u00e9rents", "Il existe encore des classes pour lesquelles le volume horaire des cours n'est pas conforme au nombre d'heures disponibles \u00e0 l'horaire. Veuillez ajuster les contraintes avant de poursuivre.");
            error.showAndWait();
            event.consume();
        }
    }
}
