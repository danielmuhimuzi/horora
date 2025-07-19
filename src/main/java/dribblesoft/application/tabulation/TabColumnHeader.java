package dribblesoft.application.tabulation;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

public class TabColumnHeader extends HBox {
    private final String header;

    public TabColumnHeader(String header) {
        this.header = header;
        this.createBorder();
        this.createBackground();
        this.setPadding(new Insets(2, 25, 2, 25));
        this.getChildren().add(new Label(header));
    }

    private void createBorder() {
        BorderStroke stroke = new BorderStroke(
                Color.BLACK, BorderStrokeStyle.SOLID,
                CornerRadii.EMPTY, new BorderWidths(2),
                Insets.EMPTY
        );
        this.setBorder(new Border(stroke));
    }

    private void createBackground() {
        Background fill = new Background(
                new BackgroundFill(Color.WHITE, CornerRadii.EMPTY, Insets.EMPTY)
        );
        this.setBackground(fill);
    }

    public String getHeader() {
        return header;
    }
}