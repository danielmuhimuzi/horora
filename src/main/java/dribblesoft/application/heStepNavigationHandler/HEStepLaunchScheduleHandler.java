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
 *  javafx.scene.control.ProgressIndicator
 *  javafx.scene.effect.DropShadow
 *  javafx.scene.effect.Effect
 *  javafx.scene.paint.Color
 *  javafx.util.Duration
 */
package dribblesoft.application.heStepNavigationHandler;


import dribblesoft.DataRepresntation.horaireExamen.HoraireExamenClasse;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.creationHoraireExamen.HELancementHoraire;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.hcStepsNavigationHandler.HCStepsNavigationHandler;
import dribblesoft.application.stages.HoraireExamenConceptionStage;
import dribblesoft.horaireExamenAlgorithms.HEADirector;
import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.util.Duration;

import static dribblesoft.DataRepresntation.Utility.SessionExamen.PREMIER_SEMESTRE;
import static dribblesoft.DataRepresntation.Utility.SessionExamen.SECOND_SEMESTRE;

public class HEStepLaunchScheduleHandler
extends HCStepsNavigationHandler {
    private final HELancementHoraire content;
    private final ProgressIndicator progress;
    private final int session;

    public HEStepLaunchScheduleHandler(HELancementHoraire content, int session) {
        this.content = content;
        this.progress = content.getProgressIndicator();
        this.session = session;
    }

    @Override
    public void handleAction(ActionEvent event) {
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
        this.progress.setVisible(true);
        this.content.getStatusLabel().setVisible(true);
        try {
            HoraireExamenClasse.deleteAll(this.session);
            HEADirector director = new HEADirector(this.session);

            switch (session){
                case PREMIER_SEMESTRE -> HoraireExamenConceptionStage.getInstanceS1().setDirector(director);
                case SECOND_SEMESTRE -> HoraireExamenConceptionStage.getInstanceS2().setDirector(director);
            }

            director.createSchedule();
        }
        catch (DatabaseAccessException e) {
            Platform.runLater(() -> HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource()));
        }
        catch (TriggerException e) {
            Platform.runLater(() -> HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e));
        }
    }
}
