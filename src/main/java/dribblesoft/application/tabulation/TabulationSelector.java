package dribblesoft.application.tabulation;

import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.paint.Color;

import java.util.HashSet;
import java.util.Set;

public class TabulationSelector<T> {
    private final Tabulation<T> tabulation;
    private final Set<RowValue<T>> selectedRows = new HashSet<>();
    private boolean dragging = false;

    public TabulationSelector(Tabulation<T> tabulation) {
        this.tabulation = tabulation;
        this.installHandlers();
    }

    private void installHandlers() {
        tabulation.getContentPane().setOnMousePressed(this::handleMousePressed);
        tabulation.getContentPane().setOnMouseDragged(this::handleMouseDragged);
        tabulation.getContentPane().setOnMouseReleased(this::handleMouseReleased);
    }

    private void handleMousePressed(MouseEvent event) {
        tabulation.getContentPane().requestFocus();

        if (event.getButton() == MouseButton.PRIMARY) {
            TabCell<T> clickedCell = findCellUnderMouse(event.getSceneX(), event.getSceneY());

            if (clickedCell != null) {
                RowValue<T> clickedRow = clickedCell.getValue();

                if (event.isControlDown()) {
                    if (selectedRows.contains(clickedRow)) {
                        selectedRows.remove(clickedRow);
                    } else {
                        selectedRows.add(clickedRow);
                    }
                } else {
                    selectedRows.clear();
                    selectedRows.add(clickedRow);
                }
                tabulation.setSelectedRows(selectedRows);
            } else {
                selectedRows.clear();
                clearSelection();
            }
            repaint();
            dragging = true;
        }
    }

    private void handleMouseDragged(MouseEvent event) {
        if (!dragging) return;

        if (event.getButton() == MouseButton.PRIMARY && event.isPrimaryButtonDown()) {
            TabCell<T> draggedCell = findCellUnderMouse(event.getSceneX(), event.getSceneY());

            if (draggedCell != null) {
                RowValue<T> draggedRow = draggedCell.getValue();

                if (!selectedRows.contains(draggedRow)) {
                    selectedRows.add(draggedRow);
                    repaint();
                }
            }
        }
    }

    private void handleMouseReleased(MouseEvent event) {
        dragging = false;
    }

    private TabCell<T> findCellUnderMouse(double sceneX, double sceneY) {
        for (TabPage<T> page : tabulation.getPages()) {
            for (TabColumn<T> column : page.getColumns()) {
                for (TabCell<T> cell : column.getCells()) {
                    if (cell.localToScene(cell.getBoundsInLocal()).contains(sceneX, sceneY)) {
                        return cell;
                    }
                }
            }
        }
        return null;
    }

    private void repaint() {
        for (TabPage<T> page : tabulation.getPages()) {
            for (TabColumn<T> column : page.getColumns()) {
                for (TabCell<T> cell : column.getCells()) {
                    if (selectedRows.contains(cell.getValue())) {
                        cell.setBackground(new Background(new BackgroundFill(Color.rgb(106, 173, 232), null, null)));
                    } else {
                        cell.setBackground(new Background(new BackgroundFill(Color.WHITE, null, null)));
                    }
                }
            }
        }
    }

    public Set<RowValue<T>> getSelectedRows() {
        return selectedRows;
    }

    public void clearSelection() {
        selectedRows.clear();
        repaint();
    }
}