package dribblesoft.application.seStepNavigationHandler;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.horaireExamen.AssignationPlacesSalle;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.creationSallesExamens.SEBilanExecution;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.hcStepsNavigationHandler.HCStepsNavigationHandler;
import dribblesoft.application.stages.SalleExamenStage;
import dribblesoft.flyWeight.FlyWeight;
import dribblesoft.salleExamenAlgorithm.algorithm.SEAAlgorithm;
import dribblesoft.salleExamenAlgorithm.utility.SEAConverter;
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

public class SEEnregistrementrepartitionHandler extends HCStepsNavigationHandler {
    private final ProgressIndicator progress;
    private final Label status;

    public SEEnregistrementrepartitionHandler(SEBilanExecution content) {
        this.progress = content.getProgressIndicator();
        this.status = content.getStatusLabel();
    }

    @Override
    public void handleAction(ActionEvent event) {
        try{
            if(!SEAAlgorithm.getInstance().isTerminated()){
                System.out.println("Succeded : " + SEAAlgorithm.getInstance().isTerminated() + " échec");
                SalleExamenStage.getInstance().close();
                return;
            }
        } catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
        } catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }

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

        try{
            SEAConverter.convertAllSalles();

            for(BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.ASS_PLACES_SALLE).getValues()){
                AssignationPlacesSalle ass = (AssignationPlacesSalle) base;
                ass.insert();
            }

            FlyWeight.getFlyWeight(FlyWeight.ASS_PLACES_SALLE).refresh();
            FlyWeight.getFlyWeight(FlyWeight.ASS_PLACES_CLASSE).refresh();
            System.out.println("Succeded : " + SEAAlgorithm.getInstance().isTerminated());
        } catch (DatabaseAccessException e) {
            Platform.runLater(() -> HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.INSERT, e.getSource()));
        }
        catch (TriggerException e) {
            Platform.runLater(() -> HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e));
        }

        SalleExamenStage.getInstance().close();
    }
}