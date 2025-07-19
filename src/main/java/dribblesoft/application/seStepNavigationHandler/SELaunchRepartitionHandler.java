package dribblesoft.application.seStepNavigationHandler;

import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.creationSallesExamens.SEBilanExecution;
import dribblesoft.application.creationSallesExamens.SELancementRepartition;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.hcStepsNavigationHandler.HCStepsNavigationHandler;
import dribblesoft.application.stages.SalleExamenStage;
import dribblesoft.salleExamenAlgorithm.algorithm.SEAAlgorithm;
import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.util.Duration;

public class SELaunchRepartitionHandler extends HCStepsNavigationHandler {
    private final ProgressIndicator progress;
    private final Label status;

    public SELaunchRepartitionHandler(SELancementRepartition content) {
        this.progress = content.getProgressIndicator();
        this.status = content.getStatusLabel();
    }

    @Override
    public void handleAction(ActionEvent event) {
        // Animation visuelle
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
        status.setVisible(true);
        status.setText("Lancement de la répartition...");

        Task<Boolean> backgroundTask = new Task<>() {
            @Override
            protected Boolean call() {
                try {
                    System.out.println("Launching repartition...");
                    SEAAlgorithm.getInstance().proceed();
                    System.out.println("Result : " + SEAAlgorithm.getInstance().isTerminated());
                    return true;
                } catch (DatabaseAccessException dae) {
                    javafx.application.Platform.runLater(() ->
                            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource())
                    );
                } catch (TriggerException te) {
                    javafx.application.Platform.runLater(() ->
                            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te)
                    );
                } catch (Exception e) {
                    javafx.application.Platform.runLater(() ->
                            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e)
                    );
                }
                return false;
            }
        };

        backgroundTask.setOnSucceeded(eventSuccess -> {
            javafx.application.Platform.runLater(() -> {
                try {
                    pulse.stop();
                    rotate.stop();
                    progress.setEffect(null);
                    ((SEBilanExecution) SalleExamenStage.getInstance().getSteps().get(5).getContent()).start(SEAAlgorithm.getInstance().isTerminated());
                    SalleExamenStage.getInstance().goToNextStep();
                } catch (DatabaseAccessException dae) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
                } catch (TriggerException te) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                }
            });
        });

        backgroundTask.setOnFailed(eventFail -> {
            Throwable exception = backgroundTask.getException();
            System.err.println("[ERREUR] Échec de la répartition : " + (exception != null ? exception.getMessage() : "inconnue"));
            if (exception != null)
                exception.printStackTrace();

            javafx.application.Platform.runLater(() -> {
                pulse.stop();
                rotate.stop();
                progress.setEffect(null);
                status.setText("Erreur lors de la répartition.");
            });
        });

        new Thread(backgroundTask).start();
    }
}