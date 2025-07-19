/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.animation.Interpolator
 *  javafx.animation.RotateTransition
 *  javafx.animation.ScaleTransition
 *  javafx.application.Platform
 *  javafx.concurrent.Task
 *  javafx.event.ActionEvent
 *  javafx.scene.Node
 *  javafx.scene.control.Label
 *  javafx.scene.control.ProgressIndicator
 *  javafx.scene.effect.DropShadow
 *  javafx.scene.effect.Effect
 *  javafx.scene.paint.Color
 *  javafx.util.Duration
 */
package dribblesoft.application.hcStepsNavigationHandler;


import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.creationHoraireCours.HCBilanExecution;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.stages.HoraireConceptionStage;
import dribblesoft.flyWeight.FlyWeight;
import dribblesoft.horaireCoursAlgorithm.strategy.HCASchedulerCore;
import dribblesoft.horaireCoursAlgorithm.utility.HCAConverter;
import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Effect;
import javafx.scene.paint.Color;
import javafx.util.Duration;

public class HCEnregistrementHoraireHandler
extends HCStepsNavigationHandler {
    private final ProgressIndicator progress;
    private final Label status;

    public HCEnregistrementHoraireHandler(HCBilanExecution content) {
        this.progress = content.getProgressIndicator();
        this.status = content.getStatusLabel();
    }

    @Override
    public void handleAction(ActionEvent event) {
        try {
            if (!HCASchedulerCore.getInstance().isTerminated()) {
                HoraireConceptionStage.getInstance().close();
                return;
            }
        }
        catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
        }
        catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }
        this.progress.setVisible(true);
        this.status.setVisible(true);
        DropShadow glow = new DropShadow();
        glow.setColor(Color.CYAN);
        glow.setRadius(15.0);
        this.progress.setEffect((Effect)glow);
        ScaleTransition pulse = new ScaleTransition(Duration.seconds(1.0), this.progress);
        pulse.setFromX(1.0);
        pulse.setFromY(1.0);
        pulse.setToX(1.1);
        pulse.setToY(1.1);
        pulse.setCycleCount(-1);
        pulse.setAutoReverse(true);
        pulse.play();
        RotateTransition rotate = new RotateTransition(Duration.seconds(2.0), this.progress);
        rotate.setByAngle(360.0);
        rotate.setCycleCount(-1);
        rotate.setInterpolator(Interpolator.LINEAR);
        rotate.play();

        Task<Void> saveTask = new Task<Void>(){

            protected Void call() {
                try {
                    HCAConverter.convertAllHCAClasseToHorairesClassesInFlyWeiht();
                    for (BaseDataModel base : FlyWeight.getFlyWeight(4).getValues()) {
                        base.insert();
                    }
                }
                catch (DatabaseAccessException e) {
                    Platform.runLater(() -> HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.INSERT, e.getSource()));
                }
                catch (TriggerException e) {
                    Platform.runLater(() -> HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e));
                }
                return null;
            }

            protected void succeeded() {
                Platform.runLater(() -> HoraireConceptionStage.getInstance().close());
            }
        };
        new Thread((Runnable)saveTask).start();
    }
}
