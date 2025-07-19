package dribblesoft.application.creationHoraireExamen;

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

public class HEParallelTab extends Tab {
    private final SplitPane contentPane;
    private final StackPane leftPane;
    private final StackPane rightPane;
    private final Classe.Degre degre;

    public HEParallelTab(Classe.Degre degre) {
        super(degre.toString());
        this.degre = degre;

        this.contentPane = new SplitPane();
        this.leftPane = new StackPane();
        this.rightPane = new StackPane();

        createContentPane();
        createLeftPane();
        createRightPane();

        this.setContent(contentPane);
        this.setClosable(false);
    }

    private void createContentPane() {
        contentPane.setOrientation(Orientation.HORIZONTAL);
        contentPane.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        contentPane.setDividerPositions(0.3);
    }

    private void createLeftPane() {
        leftPane.setBorder(new Border(new BorderStroke(
                Color.TRANSPARENT, BorderStrokeStyle.NONE, new CornerRadii(10), BorderWidths.EMPTY
        )));
        leftPane.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15, 0, 5, 5));

        HEParallLeftContent leftContent = new HEParallLeftContent(degre);
        StackPane.setMargin(leftContent, new Insets(10));
        leftPane.getChildren().add(leftContent);

        contentPane.getItems().add(leftPane);
    }

    private void createRightPane() {
        rightPane.setBorder(new Border(new BorderStroke(
                Color.TRANSPARENT, BorderStrokeStyle.NONE, new CornerRadii(10), BorderWidths.EMPTY
        )));
        rightPane.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15, 0, 5, 5));

        HEParallelRightContent rightContent = new HEParallelRightContent(degre);
        StackPane.setMargin(rightContent, new Insets(10));
        rightPane.getChildren().add(rightContent);

        contentPane.getItems().add(rightPane);
    }

    public ReadOnlyBooleanProperty wasLastTCSaved() {
        Node node = this.rightPane.getChildren().get(0);
        if (node instanceof HEParallelRightContent rightContent)
            return rightContent.wasLastTCSaved();

        return null;
    }
}