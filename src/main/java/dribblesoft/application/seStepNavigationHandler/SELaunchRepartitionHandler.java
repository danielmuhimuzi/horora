package dribblesoft.application.seStepNavigationHandler;

import dribblesoft.DataRepresntation.DataModel.SalleExamenData;
import dribblesoft.application.creationSallesExamens.SEBilanExecution;
import dribblesoft.application.creationSallesExamens.SELancementRepartition;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.hcStepsNavigationHandler.HCStepsNavigationHandler;
import dribblesoft.application.stages.SalleExamenStage;
import dribblesoft.application.utilities.ProcessingOverlay;
import dribblesoft.flyWeight.FlyWeight;
import dribblesoft.salleExamenAlgorithms.algorithm.SEDAlgorithm;
import javafx.event.ActionEvent;
import javafx.scene.control.Label;

public class SELaunchRepartitionHandler extends HCStepsNavigationHandler {
    private final Label status;

    public SELaunchRepartitionHandler(SELancementRepartition content) {
        this.status = content.getStatusLabel();
    }

    @Override
    public void handleAction(ActionEvent event) {
        // Désactiver les éléments d'interface
        status.setText("Lancement de la répartition...");
        status.setVisible(true);

        // Créer et afficher l'overlay de traitement
        ProcessingOverlay overlay = new ProcessingOverlay();
        overlay.initOwner(SalleExamenStage.getInstance());
        overlay.show("Calcul de la répartition des élèves...");

        // Exécuter la répartition directement dans le thread JavaFX Application
        boolean success = false;
        try {
            SEDAlgorithm algorithm = SalleExamenStage.getInstance().getAlgorithm();
            if (algorithm != null) {
                algorithm.execute();
                algorithm.convertAllSalles();

                for(SalleExamenData data : algorithm.getConversionOutcome())
                    data.insert();

                FlyWeight.getFlyWeight(FlyWeight.ASS_PLACES_CLASSE).refresh();
                FlyWeight.getFlyWeight(FlyWeight.ASS_PLACES_SALLE).refresh();

                success = algorithm.isTerminated();
            }
        } catch (Exception e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
        } finally {
            // Fermer l'overlay
            overlay.hide();
            overlay.close();

            // Passer à l'étape suivante
            try {
                SEDAlgorithm algorithm = SalleExamenStage.getInstance().getAlgorithm();
                if (algorithm != null) {
                    ((SEBilanExecution) SalleExamenStage.getInstance().getSteps().get(5).getContent())
                            .start(success);
                    SalleExamenStage.getInstance().goToNextStep();
                } else {
                    HororaErrorAlert.showError(
                            HororaErrorAlert.HororaErrorType.GENERIC,
                            new Exception("Aucun algorithme n'a été configuré pour la répartition.")
                    );
                }
            } catch (Exception dae) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, dae);
            }
        }
    }
}