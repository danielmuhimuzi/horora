/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.application.Platform
 *  javafx.concurrent.Task
 *  javafx.event.ActionEvent
 */
package dribblesoft.application.hcStepsNavigationHandler;


import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.stages.HoraireConceptionStage;
import dribblesoft.application.utilities.ProcessingOverlay;
import dribblesoft.flyWeight.FlyWeight;
import javafx.event.ActionEvent;

public class HCContrainteCoursSaveHandler
extends HCStepsNavigationHandler {
    @Override
    public void handleAction(ActionEvent event) {
        // Créer et afficher l'overlay de traitement
        ProcessingOverlay overlay = new ProcessingOverlay();
        overlay.initOwner(HoraireConceptionStage.getInstance());
        overlay.show("Sauvegarde des contraintes de cours...");

        // Exécuter la sauvegarde directement dans le thread JavaFX Application
        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(1).getValues()) {
                Cours cours = (Cours)base;
                try {
                    cours.getContrCours().update();
                }
                catch (DatabaseAccessException e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.UPDATE, e.getSource());
                }
                catch (TriggerException e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
                }

                // Utilisation d'un court délai pour permettre à l'UI de rester responsive
                try {
                    Thread.sleep(10L);
                }
                catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.UPDATE, e.getSource());
        }
        catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }
        finally {
            // Fermer l'overlay
            overlay.hide();
            overlay.close();
        }
    }
}
