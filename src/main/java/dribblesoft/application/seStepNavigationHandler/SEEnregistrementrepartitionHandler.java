package dribblesoft.application.seStepNavigationHandler;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.horaireExamen.AssignationPlacesSalle;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.hcStepsNavigationHandler.HCStepsNavigationHandler;
import dribblesoft.application.stages.SalleExamenStage;
import dribblesoft.application.utilities.ProcessingOverlay;
import dribblesoft.flyWeight.FlyWeight;
import dribblesoft.salleExamenAlgorithms.algorithm.SEDAlgorithm;
import javafx.event.ActionEvent;

public class SEEnregistrementrepartitionHandler extends HCStepsNavigationHandler {
    @Override
    public void handleAction(ActionEvent event) {
        // Récupérer l'algorithme depuis SalleExamenStage
        SEDAlgorithm algorithm = SalleExamenStage.getInstance().getAlgorithm();

        try {
            if (algorithm != null && !algorithm.isTerminated()) {
                SalleExamenStage.getInstance().close();
                return;
            }
        } catch (Exception e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e);
            return;
        }

        // Créer et afficher l'overlay de traitement
        ProcessingOverlay overlay = new ProcessingOverlay();
        overlay.initOwner(SalleExamenStage.getInstance());
        overlay.show("Enregistrement de la répartition des élèves...");

        // Exécuter l'enregistrement directement dans le thread JavaFX Application
        boolean success = false;
        try {
            // Remplacer SEAConverter par le nouveau SEDConverter si nécessaire
            assert algorithm != null;
            algorithm.convertAllSalles();

            for(BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.ASS_PLACES_SALLE).getValues()) {
                AssignationPlacesSalle ass = (AssignationPlacesSalle) base;
                ass.insert();
            }

            FlyWeight.getFlyWeight(FlyWeight.ASS_PLACES_CLASSE).refresh();
            success = true;
        } catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.INSERT, e.getSource());
        } catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        } catch (Exception e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
        } finally {
            // Fermer l'overlay
            overlay.hide();
            overlay.close();

            if (success) {
                // Afficher un message de réussite si nécessaire
            }

            // Fermer la fenêtre principale
            SalleExamenStage.getInstance().close();
        }
    }
}