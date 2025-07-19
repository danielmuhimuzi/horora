package dribblesoft.application.hcStepsNavigationHandler;

import dribblesoft.DataRepresntation.Horaire_Cours.HoraireCours;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.creationHoraireCours.HCBilanExecution;
import dribblesoft.application.creationHoraireCours.HCLancementHoraire;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.dialogBoxes.HororaErrorAlert.HororaErrorType;
import dribblesoft.application.stages.HoraireConceptionStage;
import dribblesoft.horaireCoursAlgorithm.strategy.HCASchedulerCore;
import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.util.Duration;

public class HCStepLaunchScheduleHandler extends HCStepsNavigationHandler {

    private final HCLancementHoraire content;
    private final ProgressIndicator progress;

    public HCStepLaunchScheduleHandler(HCLancementHoraire content) {
        this.content = content;
        this.progress = content.getProgressIndicator();
    }

    @Override
    public void handleAction(ActionEvent event) {
        System.out.println("Debut création horaire handler : avant lancement Thread");

        DropShadow glow = new DropShadow();
        glow.setColor(Color.CYAN);
        glow.setRadius(15.0);
        progress.setEffect(glow);

        ScaleTransition pulse = new ScaleTransition(Duration.seconds(1), progress);
        pulse.setFromX(1.0);
        pulse.setFromY(1.0);
        pulse.setToX(1.1);
        pulse.setToY(1.1);
        pulse.setCycleCount(ScaleTransition.INDEFINITE);
        pulse.setAutoReverse(true);
        pulse.play();

        RotateTransition rotate = new RotateTransition(Duration.seconds(2), progress);
        rotate.setByAngle(360);
        rotate.setCycleCount(RotateTransition.INDEFINITE);
        rotate.setInterpolator(Interpolator.LINEAR);
        rotate.play();

        progress.setVisible(true);
        content.getStatusLabel().setVisible(true);

        try {
            System.out.println("Debut création horaire handler");
            HoraireCours.deleteAll();
            HCASchedulerCore.getInstance().createSchedule();
            System.out.println("fin création horaire handler");
            this.handleTaskSuccess(HCASchedulerCore.getInstance().isTerminated());
        } catch (DatabaseAccessException dae) {
            Platform.runLater(() -> HororaErrorAlert.showError(HororaErrorType.INSERT, dae.getSource()));
        } catch (TriggerException te) {
            Platform.runLater(() ->
                    HororaErrorAlert.showError(HororaErrorType.TRIGGER, te)
            );
        }
    }

    private void handleTaskSuccess(boolean success) {
        HCBilanExecution bilan = (HCBilanExecution) HoraireConceptionStage.getInstance()
                .getSteps().get(11).getContent();
        bilan.start(success);
        HoraireConceptionStage.getInstance().goToNextStep();
    }
}