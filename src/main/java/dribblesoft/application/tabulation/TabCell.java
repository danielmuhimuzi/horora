package dribblesoft.application.tabulation;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

public class TabCell<T> extends HBox {
    private TabColumn<T> column;
    private RowValue<T> value;
    private final Label label;
    private final int id;

    public TabCell(int id, TabColumn<T> col) {
        this(id, null, col);
    }

    public TabCell(int id, RowValue<T> value, TabColumn<T> col) {
        super();
        this.id = id;
        this.label = new Label();
        this.getChildren().add(label);
        this.value = value;
        this.column = col;

        this.createBackground();
        this.createBorder();
        this.setPrefHeight(6);
        this.setPadding(new Insets(2, 4, 2, 4));
    }

    public void update(RowValue<T> value, boolean empty) {
        this.value = value;
        if (value != null) value.setId(id);
        this.column.getCellUpdater().update(this, empty);
    }

    public RowValue<T> getValue() {
        return value;
    }

    public void setValue(RowValue<T> value) {
        this.value = value;
    }

    public void setColumn(TabColumn<T> column) {
        this.column = column;
    }

    public int getID() {
        return this.id;
    }

    public Label getLabel() {
        return label;
    }

    private void createBackground() {
        Background fill = new Background(new BackgroundFill(Color.WHITE, CornerRadii.EMPTY, Insets.EMPTY));
        this.setBackground(fill);
    }

    private void createBorder() {
        if (id % 40 != 0) {
            BorderStroke stroke = new BorderStroke(
                    Color.BLACK,
                    BorderStrokeStyle.SOLID,
                    CornerRadii.EMPTY,
                    new BorderWidths(0, 0, 1, 0),
                    Insets.EMPTY
            );
            this.setBorder(new Border(stroke));
        }
    }
}