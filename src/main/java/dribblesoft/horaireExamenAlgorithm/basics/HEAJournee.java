package dribblesoft.horaireExamenAlgorithm.basics;

import dribblesoft.DataRepresntation.horaireExamen.CellEx;
import dribblesoft.DataRepresntation.horaireExamen.DayEx;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;

public class HEAJournee {
    private final ObservableList<HEACours> listCours;
    private final DayEx day;
    private final ReadOnlyIntegerWrapper freeSize;

    public HEAJournee(DayEx day) {
        this.day = day;
        this.listCours = FXCollections.observableArrayList();
        this.freeSize = new ReadOnlyIntegerWrapper(day.getChildren().size());

        this.listCours.addListener((ListChangeListener<? super HEACours>) change -> {
            while (change.next()) {
                if (!change.wasAdded()) continue;

                this.freeSize.set(this.freeSize.get() - change.getAddedSize());

                int i = change.getFrom();
                int j = change.getTo();

                for (int k = i; k < j; k++) {
                    HEACours cours = this.listCours.get(k);
                    int indice = cours.getLocation().getIndice();
                    if (indice > 0 && indice <= day.getChildren().size()) {
                        CellEx cell = (CellEx) day.getChildren().get(indice);
                        cell.setCours(cours.getECours());
                        cours.setPlaced(true);
                    }
                }
            }
        });
    }

    public DayEx getDayEx() {
        return this.day;
    }

    public ObservableList<HEACours> getListCours() {
        return this.listCours;
    }

    public ReadOnlyIntegerProperty getFreeSizeProperty() {
        return this.freeSize.getReadOnlyProperty();
    }
}
