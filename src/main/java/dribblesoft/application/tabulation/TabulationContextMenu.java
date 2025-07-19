package dribblesoft.application.tabulation;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;

public class TabulationContextMenu<T> extends ContextMenu {
    private final Tabulation<T> tabulation;
    private final TabulationSelector<T> selector;

    private final MenuItem addItem;
    private final MenuItem editItem;
    private final MenuItem deleteItem;
    private final MenuItem deleteAllItem;
    private final MenuItem loadExcelItem;

    public TabulationContextMenu(Tabulation<T> tabulation) {
        this.tabulation = tabulation;
        this.selector = tabulation.getSelector();

        this.addItem = new MenuItem("Nouveau");
        this.editItem = new MenuItem("Modifier");
        this.deleteItem = new MenuItem("Supprimer");
        this.deleteAllItem = new MenuItem("Supprimer tout");
        this.loadExcelItem = new MenuItem("Charger depuis Excel");

        this.getItems().addAll(addItem, editItem, deleteItem, deleteAllItem, loadExcelItem);

        this.setOnShowing(event -> updateMenuState());
    }

    public void setOnAddAction(EventHandler<ActionEvent> handler) {
        this.addItem.setOnAction(handler);
    }

    public void setOnEditAction(EventHandler<ActionEvent> handler) {
        this.editItem.setOnAction(handler);
    }

    public void setOnLoadExcelAction(EventHandler<ActionEvent> handler) {
        this.loadExcelItem.setOnAction(handler);
    }

    public void setOnDeleteItemAction(EventHandler<ActionEvent> handler) {
        this.deleteItem.setOnAction(handler);
    }

    public void setOnDeleteAllItemAction(EventHandler<ActionEvent> handler) {
        this.deleteAllItem.setOnAction(handler);
    }

    public void removeSelectedRows() {
        for (RowValue<T> row : selector.getSelectedRows()) {
            tabulation.removeRow(row);
        }
        selector.clearSelection();
    }

    public void removeAllRows() {
        tabulation.clearAllRows();
        selector.clearSelection();
    }

    public void updateMenuState() {
        int selectionCount = selector.getSelectedRows().size();
        editItem.setDisable(selectionCount != 1);
        deleteItem.setDisable(selectionCount == 0);
    }
}