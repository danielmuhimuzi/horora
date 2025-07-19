package dribblesoft.application.creationHoraireCours;

import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.application.utilities.Backgrounds;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.SplitPane;
import javafx.scene.control.Tab;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

public class HCTroncCommunTab extends Tab {

    private SplitPane contentPane;
    private StackPane rightPane;
    private final Classe.Degre degre;

    public HCTroncCommunTab(Classe.Degre degre) {
        super(degre.toString());
        this.degre = degre;
        this.createContentPane();
        this.createLeftPane();
        this.createRightPane();
        this.setContent(this.contentPane);
        this.setClosable(false);
    }

    private void createContentPane() {
        this.contentPane = new SplitPane();
        this.contentPane.setOrientation(Orientation.HORIZONTAL);
        this.contentPane.setDividerPositions(0.3);
        this.contentPane.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
    }

    private void createLeftPane() {
        StackPane leftPane = new StackPane();
        leftPane.setBorder(new Border(new BorderStroke(
                Color.TRANSPARENT, BorderStrokeStyle.NONE, new CornerRadii(10.0), BorderWidths.EMPTY
        )));
        leftPane.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15.0, 0.0, 5.0, 5.0));

        HCTroncCommunLeftContent leftContent = new HCTroncCommunLeftContent(this.degre);
        StackPane.setMargin(leftContent, new Insets(10.0));
        leftPane.getChildren().add(leftContent);

        this.contentPane.getItems().add(leftPane);
    }

    private void createRightPane() {
        System.out.println("Creating right pane for " + this.degre.toString());
        this.rightPane = new StackPane();
        this.rightPane.setBorder(new Border(new BorderStroke(
                Color.TRANSPARENT, BorderStrokeStyle.NONE, new CornerRadii(10.0), BorderWidths.EMPTY
        )));
        this.rightPane.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15.0, 0.0, 5.0, 5.0));

        HCTroncCommunRightContent rightContent = new HCTroncCommunRightContent(this.degre);
        StackPane.setMargin(rightContent, new Insets(10.0));
        this.rightPane.getChildren().add(rightContent);

        this.contentPane.getItems().add(this.rightPane);
    }

    public ReadOnlyBooleanProperty wasLastTCSaved() {
        Node node = this.rightPane.getChildren().get(0);
        if (node instanceof HCTroncCommunRightContent rightContent)
            return rightContent.wasLastTCSaved();

        return null;
    }
}