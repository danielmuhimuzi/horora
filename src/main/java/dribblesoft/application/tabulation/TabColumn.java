package dribblesoft.application.tabulation;

import javafx.geometry.Insets;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import java.util.List;
import java.util.stream.Collectors;

public class TabColumn<T> extends VBox implements Cloneable {
    private TabCellUpdater<T> cellUpdater;
    private final TabColumnHeader header;

    public TabColumn(String header) {
        super();
        this.header = new TabColumnHeader(header);
        //this.header.prefWidthProperty().bind(this.widthProperty());
        this.getChildren().add(this.header);
        this.createBackground();
    }

    private void createBackground() {
        Background fill = new Background(
                new BackgroundFill(Color.WHITE, CornerRadii.EMPTY, Insets.EMPTY)
        );
        this.setBackground(fill);
    }

    public TabCellUpdater<T> getCellUpdater() {
        return this.cellUpdater;
    }

    public void setCellUpdater(TabCellUpdater<T> cellUpdater) {
        this.cellUpdater = cellUpdater;
    }

    @SafeVarargs
    public final void addChildren(TabCell<T>... cells) {
        for (TabCell<T> cell : cells) {
            RowValue<T> value = cell.getValue();
            boolean empty = value == null;
            cell.update(value, empty);
        }
        this.getChildren().addAll(cells);
    }

    @SafeVarargs
    public final void removeChildren(TabCell<T>... cells) {
        this.getChildren().removeAll(cells);
    }

    @Override
    public TabColumn<T> clone() {
        TabColumn<T> cloned = new TabColumn<>(this.header.getHeader());
        cloned.setCellUpdater(this.cellUpdater);
        cloned.setBorder(this.getBorder());
        return cloned;
    }

    public List<TabCell<T>> getCells() {
        return this.getChildren().stream()
                .skip(1) // Skip header
                .map(node -> (TabCell<T>) node)
                .collect(Collectors.toList());
    }
}