/*
 * Decompiled with CFR 0.152.
 */
package dribblesoft.application.hcStepsNavigationHandler;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.stages.HoraireConceptionStage;
import dribblesoft.application.utilities.ProcessingOverlay;
import dribblesoft.flyWeight.FlyWeight;
import javafx.event.ActionEvent;

public class HCUpdateClassesStructHandler
extends HCStepsNavigationHandler {
    @Override
    public void handleAction(final ActionEvent event) {
        // Créer et afficher l'overlay de traitement
        ProcessingOverlay overlay = new ProcessingOverlay();
        overlay.initOwner(HoraireConceptionStage.getInstance());
        overlay.show("Mise à jour des structures de classes...");

        // Exécuter la mise à jour directement dans le thread JavaFX Application
        try {
            // Mise à jour des classes
            for (BaseDataModel base : FlyWeight.getFlyWeight(2).getValues()) {
                Classe classe = (Classe) base;
                try {
                    classe.update();
                } catch (DatabaseAccessException e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.UPDATE, e.getSource());
                } catch (TriggerException e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
                }

                // Utilisation d'un court délai pour permettre à l'UI de rester responsive
                try {
                    Thread.sleep(10L);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }

            // Rafraîchir les FlyWeights
            FlyWeight.getFlyWeight(FlyWeight.HORAIRE_CLASSE).refresh();
            FlyWeight.getFlyWeight(FlyWeight.HORAIRE_PROF).refresh();
        } catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.INSERT, e.getSource());
            event.consume();
        } catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
            event.consume();
        } catch (Exception e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
        } finally {
            // Fermer l'overlay
            overlay.hide();
            overlay.close();
        }
    }
}
