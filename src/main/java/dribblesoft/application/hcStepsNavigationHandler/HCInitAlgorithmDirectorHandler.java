package dribblesoft.application.hcStepsNavigationHandler;

import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.stages.HoraireConceptionStage;
import dribblesoft.flyWeight.FlyWeight;
import dribblesoft.horaireCoursAlgorithms.HCADirector;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;

/**
 * Handler responsable de l'initialisation de l'instance HCADirector
 * dans la classe HoraireConceptionStage
 */
public class HCInitAlgorithmDirectorHandler implements EventHandler<ActionEvent> {

    @Override
    public void handle(ActionEvent event) {
        try {
            // Opérations qui prennent du temps, mais exécutées directement dans le JavaFX Application Thread
            FlyWeight.getFlyWeight(FlyWeight.HORAIRE_CLASSE).refresh();
            FlyWeight.getFlyWeight(FlyWeight.HORAIRE_PROF).refresh();
            HCADirector director = new HCADirector();

            // Assigner cette instance à HoraireConceptionStage
            HoraireConceptionStage.getInstance().setHCADirector(director);
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.DELETE, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        } catch (Exception e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
        }
    }
}
