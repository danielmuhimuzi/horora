package dribblesoft.application.hcStepsNavigationHandler;

import dribblesoft.DataRepresntation.Horaire_Cours.HoraireCours;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.creationHoraireCours.HCBilanExecution;
import dribblesoft.application.creationHoraireCours.HCLancementHoraire;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.dialogBoxes.HororaErrorAlert.HororaErrorType;
import dribblesoft.application.stages.HoraireConceptionStage;
import dribblesoft.application.utilities.ProcessingOverlay;
import dribblesoft.flyWeight.FlyWeight;
import dribblesoft.horaireCoursAlgorithms.HCADirector;
import javafx.event.ActionEvent;

public class HCStepLaunchScheduleHandler extends HCStepsNavigationHandler {
    private final HCLancementHoraire content;

    public HCStepLaunchScheduleHandler(HCLancementHoraire content) {
        this.content = content;
    }

    @Override
    public void handleAction(ActionEvent event) {
        content.getStatusLabel().setText("Génération de l'horaire en cours...");
        content.getStatusLabel().setVisible(true);

        // Créer et afficher l'overlay de traitement
        ProcessingOverlay overlay = new ProcessingOverlay();
        overlay.initOwner(HoraireConceptionStage.getInstance());
        overlay.show("Génération de l'horaire en cours...");

        // Exécuter l'algorithme directement dans le thread JavaFX Application
        boolean success = false;
        try {
            // Supprimer tous les horaires existants
            HoraireCours.deleteAll();
            FlyWeight.getFlyWeight(FlyWeight.HORAIRE_CLASSE).refresh();
            FlyWeight.getFlyWeight(FlyWeight.HORAIRE_PROF).refresh();

            // Utiliser l'instance de HCADirector stockée dans HoraireConceptionStage
            HCADirector hcaDirector = HoraireConceptionStage.getInstance().getHCADirector();

            // Créer et convertir l'horaire
            hcaDirector.createSchedule();
            hcaDirector.convertToSchedule();

            success = hcaDirector.isTerminated();
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorType.INSERT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorType.TRIGGER, te);
        } catch (Exception e) {
            HororaErrorAlert.showError(HororaErrorType.GENERIC, e);
        } finally {
            // Fermer l'overlay
            overlay.hide();
            overlay.close();

            // Gérer le résultat
            handleTaskSuccess(success);
        }
    }

    private void handleTaskSuccess(boolean success) {
        HCBilanExecution bilan = (HCBilanExecution) HoraireConceptionStage.getInstance()
                .getSteps().get(11).getContent();
        bilan.start(success);
        HoraireConceptionStage.getInstance().goToNextStep();
    }
}