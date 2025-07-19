/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.animation.Interpolator
 *  javafx.animation.RotateTransition
 *  javafx.animation.ScaleTransition
 *  javafx.application.Platform
 *  javafx.event.ActionEvent
 *  javafx.scene.Node
 *  javafx.scene.control.Label
 *  javafx.scene.control.ProgressIndicator
 *  javafx.scene.effect.DropShadow
 *  javafx.scene.effect.Effect
 *  javafx.scene.paint.Color
 *  javafx.util.Duration
 */
package dribblesoft.application.hsStepNavigationHandler;


import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.horaireExamen.HoraireSurvExSalle;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.creationHoraireSurveillance.HSBilanExecution;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.hcStepsNavigationHandler.HCStepsNavigationHandler;
import dribblesoft.flyWeight.FlyWeight;
import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.util.Duration;

public class HSEnregistrementHoraireHandler
extends HCStepsNavigationHandler {
    private final ProgressIndicator progress;
    private final Label status;
    private final int session;

    public HSEnregistrementHoraireHandler(HSBilanExecution content, int session) {
        this.progress = content.getProgressIndicator();
        this.status = content.getStatusLabel();
        this.session = session;
    }

    @Override
    public void handleAction(ActionEvent event) {
        this.progress.setVisible(true);
        this.status.setVisible(true);
        DropShadow glow = new DropShadow();
        glow.setColor(Color.DARKORANGE);
        glow.setRadius(15.0);
        this.progress.setEffect(glow);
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
        int flyWeightArg = 0;
        if (this.session == 1) {
            flyWeightArg = 13;
        } else if (this.session == 2) {
            flyWeightArg = 14;
        }
        int flyWeightArg1 = 0;
        if (this.session == 1) {
            flyWeightArg1 = 15;
        } else if (this.session == 2) {
            flyWeightArg1 = 16;
        }
        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(flyWeightArg).getValues()) {
                HoraireSurvExSalle horaire = (HoraireSurvExSalle)base;
                try {
                    horaire.insert();
                }
                catch (DatabaseAccessException e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.INSERT, e.getSource());
                }
                catch (TriggerException e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
                }
            }
            FlyWeight.getFlyWeight(flyWeightArg).refresh();
            FlyWeight.getFlyWeight(flyWeightArg1).refresh();
        }
        catch (DatabaseAccessException e) {
            Platform.runLater(() -> HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource()));
        }
        catch (TriggerException e) {
            Platform.runLater(() -> HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e));
        }
    }
}
