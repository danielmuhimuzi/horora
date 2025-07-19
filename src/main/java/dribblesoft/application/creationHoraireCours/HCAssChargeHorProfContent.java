package dribblesoft.application.creationHoraireCours;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Prof;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.flyWeight.FlyWeight;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.control.SplitPane;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import java.util.HashMap;

public class HCAssChargeHorProfContent extends SplitPane {

    private StackPane leftPane;
    private StackPane centerPane;
    private StackPane rightPane;
    private HashMap<Prof, HCAssChargeHorProfCenter> centers;
    private HCAssChargeHorProfRight rightContent;

    public HCAssChargeHorProfContent() {
        this.setOrientation(Orientation.HORIZONTAL);
        this.setDividerPositions(0.25, 0.75);
        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15.0, 0.0, 5.0, 5.0));

        createLeftPane();
        createRightPane();
        createCenters();
        createCenterPane();
        createCenterPaneContentHandler();

        this.getItems().addAll(leftPane, centerPane, rightPane);
    }

    private void createLeftPane() {
        this.leftPane = new StackPane();
        this.leftPane.setBorder(new Border(new BorderStroke(Color.TRANSPARENT, BorderStrokeStyle.NONE, new CornerRadii(10.0), BorderWidths.EMPTY)));
        this.leftPane.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15.0, 0.0, 5.0, 5.0));

        HCAssChargeHorProfLeft leftContent = new HCAssChargeHorProfLeft();
        StackPane.setMargin(leftContent, new Insets(10.0));
        this.leftPane.getChildren().add(leftContent);
    }

    private void createRightPane() {
        this.rightPane = new StackPane();
        this.rightPane.setBorder(new Border(new BorderStroke(Color.TRANSPARENT, BorderStrokeStyle.NONE, new CornerRadii(10.0), BorderWidths.EMPTY)));
        this.rightPane.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15.0, 0.0, 5.0, 5.0));

        this.rightContent = new HCAssChargeHorProfRight();
        StackPane.setMargin(this.rightContent, new Insets(10.0));
        this.rightPane.getChildren().add(this.rightContent);
    }

    private void createCenters() {
        this.centers = new HashMap<>();
        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(3).getValues()) {
                Prof prof = (Prof) base;
                HCAssChargeHorProfCenter centerContent = new HCAssChargeHorProfCenter(prof);
                StackPane.setMargin(centerContent, new Insets(10.0));
                this.centers.put(prof, centerContent);
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }

    private void createCenterPane() {
        this.centerPane = new StackPane();
        this.centerPane.setBorder(new Border(new BorderStroke(Color.TRANSPARENT, BorderStrokeStyle.NONE, new CornerRadii(10.0), BorderWidths.EMPTY)));
        this.centerPane.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15.0, 0.0, 5.0, 5.0));
    }

    private void createCenterPaneContentHandler() {
        this.rightContent.selectedItemProperty().addListener((obs, oldV, newV) -> {
            this.centerPane.getChildren().clear();
            HCAssChargeHorProfCenter centerContent = this.centers.get(newV);
            if (centerContent != null) {
                this.centerPane.getChildren().add(centerContent);
            }
        });
        this.rightContent.selectFirstItem();
    }
}