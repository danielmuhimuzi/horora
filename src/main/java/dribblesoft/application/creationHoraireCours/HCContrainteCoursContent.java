package dribblesoft.application.creationHoraireCours;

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

import java.util.Collection;
import java.util.HashMap;

public class HCContrainteCoursContent extends SplitPane {

    private StackPane leftPane;
    private StackPane rightPane;
    private final HashMap<Classe, HCContrainteCoursCreationCenter> rightContentMap;
    private HCContrainteCoursLeft leftContent;

    public HCContrainteCoursContent() {
        this.setOrientation(Orientation.HORIZONTAL);
        this.setDividerPositions(0.25);

        this.rightContentMap = new HashMap<>();

        createLeftPane();
        createRightPane();
        createRightContents();
        createRightPaneContentHandler();

        this.leftPane.setBackground(Background.EMPTY);
        this.rightPane.setBackground(Background.EMPTY);
        this.setBackground(Background.EMPTY);

        this.getItems().addAll(leftPane, rightPane);
    }

    private void createLeftPane() {
        this.leftPane = new StackPane();
        this.leftPane.setBorder(new Border(new BorderStroke(Color.TRANSPARENT, BorderStrokeStyle.NONE, new CornerRadii(10.0), BorderWidths.EMPTY)));
        this.leftPane.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15.0, 0.0, 5.0, 5.0));

        this.leftContent = new HCContrainteCoursLeft();
        StackPane.setMargin(this.leftContent, new Insets(10.0));
        this.leftPane.getChildren().add(this.leftContent);
    }

    private void createRightPane() {
        this.rightPane = new StackPane();
        this.rightPane.setBorder(new Border(new BorderStroke(Color.TRANSPARENT, BorderStrokeStyle.NONE, new CornerRadii(10.0), BorderWidths.EMPTY)));
        this.rightPane.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15.0, 0.0, 5.0, 5.0));
        StackPane.setMargin(this.rightPane, new Insets(10.0));
    }

    private void createRightContents() {
        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(2).getValues()) {
                Classe classe = (Classe) base;
                HCContrainteCoursCreationCenter rightContent = new HCContrainteCoursCreationCenter(classe);
                StackPane.setMargin(rightContent, new Insets(10.0));
                this.rightContentMap.put(classe, rightContent);
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }

    private void createRightPaneContentHandler() {
        this.leftContent.getSelectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null && newV.getValue() instanceof Classe classe) {
                this.rightPane.getChildren().clear();
                HCContrainteCoursCreationCenter rightContent = this.rightContentMap.get(classe);
                if (rightContent != null) {
                    ScrollPane scroll = new ScrollPane(rightContent);
                    scroll.setFitToWidth(true);
                    scroll.setFitToHeight(true);
                    scroll.setBackground(Background.EMPTY);
                    this.rightPane.getChildren().add(scroll);
                }
            }
        });
        this.leftContent.selectFirstItem();
    }

    public Collection<HCContrainteCoursCreationCenter> getCenters() {
        return this.rightContentMap.values();
    }
}