/*
 * Decompiled with CFR 0.152.
 */
package dribblesoft.application.hcStepsNavigationHandler;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.creationHoraireCours.HCBilanExecution;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.stages.HoraireConceptionStage;
import dribblesoft.application.utilities.ProcessingOverlay;
import dribblesoft.flyWeight.FlyWeight;
import javafx.event.ActionEvent;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;

import java.util.Collection;

public class HCEnregistrementHoraireHandler extends HCStepsNavigationHandler {
    private final ProgressIndicator progress;
    private final Label status;

    public HCEnregistrementHoraireHandler(HCBilanExecution content) {
        this.progress = content.getProgressIndicator();
        this.status = content.getStatusLabel();
    }

    @Override
    public void handleAction(ActionEvent event) {
        // Cacher les éléments visuels originaux
        this.progress.setVisible(false);
        this.status.setText("Enregistrement de l'horaire des cours...");
        this.status.setVisible(true);

        // Créer et afficher l'overlay de traitement
        ProcessingOverlay overlay = new ProcessingOverlay();
        overlay.initOwner(HoraireConceptionStage.getInstance());
        overlay.show("Enregistrement de l'horaire des cours...");

        // Exécuter l'enregistrement directement dans le thread JavaFX Application
        try {
            // Compter le nombre d'horaires à insérer
            Collection<BaseDataModel> horaires = FlyWeight.getFlyWeight(FlyWeight.HORAIRE_CLASSE).getValues();

            // Insérer chaque horaire dans la base de données
            for (BaseDataModel base : horaires) {
                try {
                    base.insert();
                } catch (Exception e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
                }
            }
        } catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.INSERT, e.getSource());
        } catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        } finally {
            // Fermer l'overlay
            overlay.hide();
            overlay.close();
        }
    }
}
