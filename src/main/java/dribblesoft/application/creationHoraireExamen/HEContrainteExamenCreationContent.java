package dribblesoft.application.creationHoraireExamen;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SplitPane;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import java.util.HashMap;

public class HEContrainteExamenCreationContent extends SplitPane {
    private StackPane leftPane;
    private StackPane rightPane;
    private HashMap<Classe, HEContrainteExamenCreationCenter> rightContentMap;
    private HEContrainteExamenCreationLeft leftContent;

    public HEContrainteExamenCreationContent() {
        this.setOrientation(Orientation.HORIZONTAL);
        this.setDividerPositions(0.25);
        this.createLeftPane();
        this.createRightPane();
        this.createRightContents();
        this.createRightPaneContentHandler();
        this.leftPane.setBackground(Background.EMPTY);
        this.rightPane.setBackground(Background.EMPTY);
        this.setBackground(Background.EMPTY);
        this.getItems().addAll(leftPane, rightPane);
    }

    private void createLeftPane() {
        leftPane = new StackPane();
        leftPane.setBorder(new Border(new BorderStroke(
                Color.TRANSPARENT,
                BorderStrokeStyle.NONE,
                new CornerRadii(10.0),
                BorderWidths.EMPTY
        )));
        leftPane.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15, 0.0, 5, 5));
        leftContent = new HEContrainteExamenCreationLeft();
        StackPane.setMargin(leftContent, new Insets(10));
        leftPane.getChildren().add(leftContent);
    }

    private void createRightPane() {
        rightPane = new StackPane();
        rightPane.setBorder(new Border(new BorderStroke(
                Color.TRANSPARENT,
                BorderStrokeStyle.NONE,
                new CornerRadii(10.0),
                BorderWidths.EMPTY
        )));
        rightPane.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15, 0.0, 5, 5));
        StackPane.setMargin(rightPane, new Insets(10));
    }

    private void createRightContents() {
        rightContentMap = new HashMap<>();
        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(2).getValues()) {
                Classe classe = (Classe) base;
                HEContrainteExamenCreationCenter center = new HEContrainteExamenCreationCenter(classe);
                StackPane.setMargin(center, new Insets(10));
                rightContentMap.put(classe, center);
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }

    private void createRightPaneContentHandler() {
        leftContent.getSelectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && newVal.getValue() instanceof Classe selectedClasse) {
                rightPane.getChildren().clear();
                HEContrainteExamenCreationCenter center = rightContentMap.get(selectedClasse);
                if (center != null) {
                    ScrollPane scroll = new ScrollPane(center);
                    scroll.setFitToWidth(true);
                    scroll.setFitToHeight(true);
                    scroll.setBackground(Background.EMPTY);
                    rightPane.getChildren().add(scroll);
                }
            }
        });
        leftContent.selectFirstItem();
    }
}