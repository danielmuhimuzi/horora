package dribblesoft.application.tabulation;

import dribblesoft.application.utilities.Backgrounds;
import javafx.beans.Observable;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.VBox;
import javafx.util.Callback;

import java.util.*;

public class Tabulation<T> extends ScrollPane {
    private VBox contentPane;
    private TabPage<T> courantPage;
    private int index;
    private Comparator<RowValue<T>> comparator;
    private Callback<RowValue<T>, Observable[]> extractorForRows;
    private Callback<TabPage<T>, Observable[]> extractorForPages;

    private final ObservableList<RowValue<T>> rowsList;
    private final TreeMap<Integer, ArrayList<TabCell<T>>> rowsMap;

    private final ObservableList<TabPage<T>> pages;
    private final ArrayList<TabColumn<T>> columns;

    private String[] headerArgs;

    private TabulationSelector<T> selector;
    private final Set<RowValue<T>> selectedRows = new HashSet<>();
    private boolean selectionEnabled = false;
    private TabulationContextMenu<T> contextMenu;

    public Tabulation() {
        this.index = 0;
        this.headerArgs = new String[0];
        this.createContentPane();
        this.setContent(this.contentPane);

        this.createExtractorForRows();
        this.createExtractorForPages();

        this.rowsList = FXCollections.observableArrayList(this.extractorForRows);
        this.pages = FXCollections.observableArrayList(this.extractorForPages);

        this.rowsList.addListener(new ChangeListenerForRows());
        this.pages.addListener(new ChangeListenerForPages());

        this.rowsMap = new TreeMap<>();
        this.columns = new ArrayList<>();
    }

    public RowValue<T> addRow(T t) {
        RowValue<T> row = new RowValue<>(++index, t);
        this.rowsList.add(row);

        ArrayList<TabCell<T>> mapValue = new ArrayList<>();
        for (TabColumn<T> column : this.columns) {
            mapValue.add(new TabCell<>(index, row, column));
        }

        this.rowsMap.put(index, mapValue);

        if (this.courantPage == null || this.courantPage.isFull()) {
            this.courantPage = new TabPage<>(this.headerArgs);
            this.courantPage.cloneColumns(this.columns);
            this.contentPane.getChildren().add(courantPage);
            this.pages.add(courantPage);
        }

        this.courantPage.putRow(index, mapValue);
        return row;
    }

    public void removeRow(RowValue<T> value) {
        int id = value.getId();
        this.rowsList.remove(value);
        this.rowsMap.remove(id);
        this.courantPage.removeRow(id);
        index--;
    }

    public void clearAllRows() {
        ArrayList<RowValue<T>> snapshot = new ArrayList<>(this.rowsList);
        for (RowValue<T> value : snapshot) {
            removeRow(value);
        }
    }

    public void refresh() {
        int i = 1;
        for (RowValue<T> value : this.rowsList) {
            ArrayList<TabCell<T>> cells = this.rowsMap.get(i);
            if (cells != null) {
                for (TabCell<T> cell : cells) {
                    cell.setValue(value);
                }
            }
            value.setId(i);
            i++;
        }
    }

    private void createExtractorForRows() {
        this.extractorForRows = value -> new Observable[] {
                value.getIdProperty(),
                value.getValueProperty()
        };
    }

    private void createExtractorForPages() {
        this.extractorForPages = page -> new Observable[] {
                page.emptyProperty()
        };
    }

    private void createContentPane() {
        this.contentPane = new VBox();
        BackgroundFill fill = Backgrounds.get(Backgrounds.CONTAINEUR);
        this.contentPane.setBackground(new Background(fill));
        this.contentPane.setSpacing(30.0);
    }

    public void addColumn(TabColumn<T> col) {
        this.columns.add(col);
    }

    public void removeColumn(TabColumn<T> col) {
        this.columns.remove(col);
    }

    public void setComparator(Comparator<RowValue<T>> comparator) {
        this.comparator = comparator;
    }

    public void setHeadArgs(String... headArgs) {
        this.headerArgs = headArgs;
    }

    public void enableSelection() {
        if (!this.selectionEnabled) {
            this.selector = new TabulationSelector<>(this);
            this.selectionEnabled = true;
            this.contextMenu = new TabulationContextMenu<>(this);
            this.setOnContextMenuRequested(event -> {
                this.contextMenu.updateMenuState();
                this.contextMenu.show(this, event.getScreenX(), event.getScreenY());
            });
        }
    }

    public TabulationSelector<T> getSelector() {
        if (!this.selectionEnabled) {
            throw new IllegalStateException("La sélection n'est pas activée pour cette tabulation.");
        }
        return this.selector;
    }

    public TabulationContextMenu<T> getTabContextMenu() {
        if (!this.selectionEnabled || this.contextMenu == null) {
            throw new IllegalStateException("Le menu contextuel n'est pas disponible : la sélection n'est pas activée.");
        }
        return this.contextMenu;
    }

    public void setSelectedRows(Set<RowValue<T>> rows) {
        this.selectedRows.clear();
        if (rows != null) {
            this.selectedRows.addAll(rows);
        }
    }

    public Set<RowValue<T>> getSelectedRows() {
        return this.selectedRows;
    }

    public ObservableList<TabPage<T>> getPages() {
        return FXCollections.unmodifiableObservableList(this.pages);
    }

    public ObservableList<RowValue<T>> getRowsList() {
        return FXCollections.unmodifiableObservableList(this.rowsList);
    }

    public VBox getContentPane() {
        return this.contentPane;
    }

    private class ChangeListenerForRows implements ListChangeListener<RowValue<T>> {
        @Override
        public void onChanged(Change<? extends RowValue<T>> change) {
            while (change.next()) {
                if (change.wasAdded()) {
                    if (comparator != null)
                        change.getList().sort(comparator);
                }

                if (change.wasRemoved()) {
                    if (comparator != null)
                        change.getList().sort(comparator);

                    int i = 1;
                    for (RowValue<T> value : change.getList()) {
                        ArrayList<TabCell<T>> cells = rowsMap.get(i);
                        if (cells != null) {
                            for (TabCell<T> cell : cells) {
                                cell.setValue(value);
                            }
                        }
                        i++;
                    }
                }

                if (change.wasUpdated()) {
                    for (int i = change.getFrom(); i < change.getTo(); i++) {
                        RowValue<T> value = change.getList().get(i);
                        if (rowsMap.get(i) != null) {
                            for (TabCell<T> cell : rowsMap.get(i)) {
                                cell.update(value, false);
                            }
                        }
                    }
                }
            }
        }
    }

    private class ChangeListenerForPages implements ListChangeListener<TabPage<T>> {
        @Override
        public void onChanged(Change<? extends TabPage<T>> change) {
            while (change.next()) {
                if (change.wasUpdated()) {
                    for (int i = change.getFrom(); i < change.getTo(); i++) {
                        TabPage<T> page = change.getList().get(i);
                        if (page.emptyProperty().get()) {
                            change.getList().remove(page);
                        }
                    }
                }

                if (change.wasRemoved()) {
                    int size = change.getList().size();
                    if (size > 0) {
                        courantPage = change.getList().get(size - 1);
                    }
                    contentPane.getChildren().remove(change.getRemoved().get(0));
                }

                if (change.wasAdded()) {
                    courantPage = change.getAddedSubList().get(0);
                }
            }
        }
    }
}