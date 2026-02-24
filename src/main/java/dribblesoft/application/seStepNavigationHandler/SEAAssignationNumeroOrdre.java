package dribblesoft.application.seStepNavigationHandler;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.hcStepsNavigationHandler.HCStepsNavigationHandler;
import dribblesoft.application.stages.SalleExamenStage;
import dribblesoft.application.utilities.ProcessingOverlay;
import dribblesoft.flyWeight.FlyWeight;
import dribblesoft.flyWeight.FlyWeightBase;
import javafx.event.ActionEvent;

public class SEAAssignationNumeroOrdre extends HCStepsNavigationHandler {

    @Override
    public void handleAction(ActionEvent event) {
        // Créer et afficher le ProcessingOverlay pour indiquer que le traitement est en cours
        ProcessingOverlay overlay = new ProcessingOverlay();
        overlay.show("Attribution des numéros d'ordre aux élèves...");

        try {
            // Récupérer toutes les classes via le FlyWeight
            FlyWeightBase classesFW = FlyWeight.getFlyWeight(FlyWeight.CLASSE);

            // Parcourir chaque classe et attribuer des numéros d'ordre à ses élèves
            for (BaseDataModel baseClasse : classesFW.getValues()) {
                Classe classe = (Classe) baseClasse;
                // Utiliser la méthode améliorée de la classe Classe
                classe.assignNumEleves();
            }

            // Une fois le traitement terminé, fermer l'overlay et passer à l'étape suivante
            overlay.close();
            SalleExamenStage.getInstance().goToNextStep();

        } catch (DatabaseAccessException dae) {
            overlay.close();
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.UPDATE, dae.getSource());
        } catch (TriggerException te) {
            overlay.close();
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }
}
