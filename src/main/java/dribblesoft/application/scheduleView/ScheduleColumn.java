package dribblesoft.application.scheduleView;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.layout.VBox;

import java.util.HashMap;

public class ScheduleColumn extends VBox {
    private int jour;
    private int indice;
    private final HashMap<Integer, ScheduleCell> cellsList;

    private final HeadCell header;
    private final BooleanProperty selectedProperty;

    public ScheduleColumn(HeadCell header) {
        super();
        this.header = header;
        this.cellsList = new HashMap<>();
        this.getChildren().add(header);
        this.indice = 1;
        this.selectedProperty = new SimpleBooleanProperty();
        this.selectedProperty.bind(header.selectedProperty());
    }

    public void addCell(ScheduleCell cell) {
        cell.prefWidthProperty().bind(this.header.widthProperty());
        this.getChildren().add(cell);
        this.cellsList.put(indice, cell);
        indice++;
    }

    public void addCell(EmptyCell cell) {
        cell.prefWidthProperty().bind(this.header.widthProperty());
        this.getChildren().add(cell);
    }

    public void addCell(HourCell cell) {
        cell.prefWidthProperty().bind(this.header.widthProperty());
        this.getChildren().add(cell);
    }

    public ScheduleCell getCell(int indice) {
        return this.cellsList.get(indice);
    }

    public void enableSelection() {
        this.header.enableSelection();
        for(ScheduleCell cell : this.cellsList.values())
            cell.enableSelection();

        this.selectedProperty().addListener((obs, oldV, newV) -> {
            if(newV)
                for(ScheduleCell cell : this.cellsList.values())
                    cell.setSelected(oldV);

            for(ScheduleCell cell : this.cellsList.values())
                cell.setSelected(newV);
        });
    }

    public HashMap<Integer, ScheduleCell> getCells() {
        return this.cellsList;
    }

    public HeadCell getHeader() {
        return this.header;
    }

    public BooleanProperty selectedProperty() {
        return this.selectedProperty;
    }

    public int getJour() {
        return jour;
    }

    public void setJour(int jour) {
        this.jour = jour;
    }
}
