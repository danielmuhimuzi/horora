package dribblesoft.application.examScheduleView;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Screen;

import java.time.LocalDate;

public class ExCellHeader extends ExSchComponent {

    private final Rectangle shape;
    private VBox container;
    private double height;
    private double width;

    public ExCellHeader(LocalDate header) {
        this.computeSizes();
        this.shape = new Rectangle(this.width, this.height);
        this.paint();
        this.populate(header);
        this.getChildren().addAll(this.container);
    }

    private void computeSizes() {
        double dpi = Screen.getPrimary().getDpi();
        this.width = 1.062992125984252 * dpi - 1.0; // ≈ 27 mm
        this.height = 0.4724409448818898 * dpi;     // ≈ 12 mm

        this.setPrefSize(width, height);
        this.setMaxSize(Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY);
        this.setMinSize(Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY);
    }

    private void paint() {
        Background fill = new Background(
                new BackgroundFill(Color.WHITE, CornerRadii.EMPTY, Insets.EMPTY)
        );
        this.setBackground(fill);

        this.shape.setFill(Color.TRANSPARENT);
        this.shape.setStroke(null);

        BorderStroke stroke = new BorderStroke(
                Color.BLACK,
                BorderStrokeStyle.SOLID,
                CornerRadii.EMPTY,
                new BorderWidths(2.0),
                Insets.EMPTY
        );
        this.setBorder(new Border(stroke));

        this.container = new VBox();
        this.container.setBackground(fill);
        this.container.setBorder(null);
        this.container.setAlignment(Pos.CENTER);
    }

    private void populate(LocalDate date) {
        Label jour = new Label(DateManipulator.jourDeLaSemaine(date));
        jour.setStyle("-fx-font-weight: bold;");

        Label fDate = new Label(DateManipulator.formatJJMMAAAA(date));
        fDate.setStyle("-fx-font-weight: bold;");

        this.container.getChildren().addAll(jour, fDate);
    }
}