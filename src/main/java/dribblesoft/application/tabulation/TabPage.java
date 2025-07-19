package dribblesoft.application.tabulation;

import dribblesoft.application.printing.HororaPrintable;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.MapChangeListener;
import javafx.collections.ObservableMap;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.print.PageOrientation;
import javafx.print.Paper;
import javafx.scene.Node;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Screen;

import java.util.*;

public class TabPage<T> extends VBox implements HororaPrintable {

    private static final int MAX_NUMBER_LINES = 40;

    private int linesNum;
    private boolean full;
    private final BooleanProperty empty;

    private final ArrayList<TabColumn<T>> columns;
    private final ObservableMap<Integer, ArrayList<TabCell<T>>> lines;

    private final TabPageHeader header;
    private final HBox content;

    public TabPage(String... headerArgs) {
        this(new TabPageHeader(headerArgs));
    }

    public TabPage(TabPageHeader header) {
        super();
        this.setSpacing(20.0);
        this.header = header;
        this.getChildren().add(header);

        double dpi = Screen.getPrimary().getDpi();
        this.setAlignment(Pos.TOP_CENTER);

        double height = 297 / 25.4 * dpi;
        double width = 210 / 25.4 * dpi;
        double padding = 15 / 25.4 * dpi;

        this.setPrefSize(width, height);
        this.setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
        this.setMinSize(USE_PREF_SIZE, USE_PREF_SIZE);
        this.setPadding(new Insets(padding));

        this.empty = new SimpleBooleanProperty(true);
        this.full = false;
        this.linesNum = 0;
        this.columns = new ArrayList<>();
        this.lines = FXCollections.observableMap(new TreeMap<>());

        this.content = new HBox();
        this.content.setAlignment(Pos.CENTER);
        this.getChildren().add(content);

        this.createBackground();
        this.setupLineListener();
    }

    private void createBackground() {
        Background bg = new Background(new BackgroundFill(Color.WHITE, CornerRadii.EMPTY, Insets.EMPTY));
        this.setBackground(bg);
        this.header.setBackground(bg);
        this.content.setBackground(bg);
    }

    private void setupLineListener() {
        this.lines.addListener((MapChangeListener<Integer, ArrayList<TabCell<T>>>) change -> {
            if (change.wasAdded()) {
                linesNum++;
                full = linesNum >= MAX_NUMBER_LINES;
                empty.set(linesNum == 0);

                Iterator<TabColumn<T>> colIter = columns.iterator();
                Iterator<TabCell<T>> cellIter = change.getValueAdded().iterator();

                while (colIter.hasNext() && cellIter.hasNext()) {
                    TabColumn<T> col = colIter.next();
                    TabCell<T> cell = cellIter.next();
                    cell.setColumn(col);
                    cell.getValue().setId(change.getKey());
                    col.addChildren(cell);
                }
            }

            if (change.wasRemoved()) {
                linesNum--;
                full = linesNum >= MAX_NUMBER_LINES;
                empty.set(linesNum == 0);

                Iterator<TabColumn<T>> colIter = columns.iterator();
                Iterator<TabCell<T>> cellIter = change.getValueRemoved().iterator();

                while (colIter.hasNext() && cellIter.hasNext()) {
                    TabColumn<T> col = colIter.next();
                    TabCell<T> cell = cellIter.next();
                    col.removeChildren(cell);
                }
            }
        });
    }

    public int numberOfLines() {
        return this.linesNum;
    }

    public boolean isFull() {
        return this.full;
    }

    public BooleanProperty emptyProperty() {
        return this.empty;
    }

    private void cloneColumn(TabColumn<T> col) {
        TabColumn<T> cloned = col.clone();
        this.columns.add(cloned);
        this.content.getChildren().add(cloned);
    }

    public void cloneColumns(ArrayList<TabColumn<T>> cols) {
        int i = 0;
        for (TabColumn<T> col : cols) {
            col.setBorder(i == 0 ? TabColumnBorders.getFirst() : TabColumnBorders.getLast());
            cloneColumn(col);
            i++;
        }
    }

    public void putRow(Map.Entry<Integer, ArrayList<TabCell<T>>> row) {
        this.lines.put(row.getKey(), row.getValue());
    }

    public void putRow(Integer key, ArrayList<TabCell<T>> value) {
        this.lines.put(key, value);
    }

    public void removeRow(int id) {
        this.lines.remove(id);
    }

    public ArrayList<TabColumn<T>> getColumns() {
        return this.columns;
    }

    // HororaPrintable implementation

    @Override
    public List<Node> getPages() {
        return Collections.singletonList(this);
    }

    @Override
    public Paper getPreferredPaperFormat() {
        return Paper.A4;
    }

    @Override
    public PageOrientation getPreferredPageOrientation() {
        return PageOrientation.PORTRAIT;
    }
}