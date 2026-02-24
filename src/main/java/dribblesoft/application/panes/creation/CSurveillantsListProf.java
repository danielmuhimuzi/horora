package dribblesoft.application.panes.creation;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Prof;
import dribblesoft.DataRepresntation.DataModel.Surveillant;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.dialogBoxes.HororaErrorAlert.HororaErrorType;
import dribblesoft.flyWeight.FlyWeight;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

import java.util.Objects;

public class CSurveillantsListProf extends TableView<SurveillantsListData> {

    private final ObservableList<SurveillantsListData> dataModel;

    public CSurveillantsListProf() throws DatabaseAccessException, TriggerException {
        this.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/application/cssFiles/my-table-view-style.css")).toExternalForm());
        this.setEditable(false);
        this.setSortPolicy(null);
        this.setFocusTraversable(false);
        this.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        this.dataModel = FXCollections.observableArrayList();
        this.setItems(this.dataModel);

        setupAutoIncrement();
        createIdColumn();
        createNameColumns();
        createEnabledColumn();
        initDataModel();
    }

    private void setupAutoIncrement() {
        this.dataModel.addListener((ListChangeListener<? super SurveillantsListData>) change -> {
            while (change.next()) {
                if (change.wasAdded()) {
                    for (SurveillantsListData item : change.getAddedSubList()) {
                        // set ID only for new items
                        item.setId(dataModel.size());
                    }
                }
            }
        });
    }

    private void createIdColumn() {
        TableColumn<SurveillantsListData, Number> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(cellData -> cellData.getValue().idProperty());
        idColumn.setSortable(true);
        this.getColumns().add(idColumn);
    }

    private void createNameColumns() {
        TableColumn<SurveillantsListData, String> nomColumn = new TableColumn<>("NOM");
        nomColumn.setCellValueFactory(cellData -> {
            Surveillant surv = cellData.getValue().getSurv();
            return new SimpleStringProperty(surv.getNom());
        });
        nomColumn.setSortable(false);

        TableColumn<SurveillantsListData, String> postNomColumn = new TableColumn<>("POST-NOM");
        postNomColumn.setCellValueFactory(cellData -> {
            Surveillant surv = cellData.getValue().getSurv();
            return new SimpleStringProperty(surv.getPostNom());
        });
        postNomColumn.setSortable(false);

        TableColumn<SurveillantsListData, String> prenomColumn = new TableColumn<>("PRÉNOM");
        prenomColumn.setCellValueFactory(cellData -> {
            Surveillant surv = cellData.getValue().getSurv();
            return new SimpleStringProperty(surv.getPrenom());
        });
        prenomColumn.setSortable(false);

        this.getColumns().addAll(nomColumn, postNomColumn, prenomColumn);
    }

    private void createEnabledColumn() {
        TableColumn<SurveillantsListData, Boolean> disableColumn = new TableColumn<>("GARDER/IGNORER");
        disableColumn.setPrefWidth(250);

        disableColumn.setCellValueFactory(cellData -> cellData.getValue().checkBoxStateProperty());

        disableColumn.setCellFactory(column -> new TableCell<>() {
            private final CheckBox checkBox = new CheckBox();
            private final HBox boxContainer = new HBox(checkBox);

            {
                boxContainer.setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || getTableRow() == null) {
                    setGraphic(null);
                } else {
                    SurveillantsListData data = getTableRow().getItem();
                    if (data != null) {
                        checkBox.setSelected(item != null && item);
                        checkBox.selectedProperty().addListener((obs, oldVal, newVal) ->
                                data.checkBoxStateProperty().set(newVal));
                        setGraphic(boxContainer);
                    }
                }
            }
        });

        disableColumn.setSortable(false);
        disableColumn.setEditable(true);
        this.getColumns().add(disableColumn);
    }

    private void initDataModel() {
        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.PROF).getValues()) {
                Prof prof = (Prof) base;
                SurveillantsListData newData = new SurveillantsListData(prof);
                dataModel.add(newData);
                this.getSelectionModel().select(newData);
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorType.TRIGGER, te);
        }
    }

    public void addSurveillant(Surveillant surv) {
        try {
            SurveillantsListData newData = new SurveillantsListData(surv);
            dataModel.add(newData);
            this.getSelectionModel().select(newData);
            Platform.runLater(() -> {
                int lastIndex = this.getItems().size() - 1;
                if (lastIndex >= 0) {
                    this.scrollTo(lastIndex);
                }
            });
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorType.TRIGGER, te);
        }
    }

    public void removeSurveillant(Surveillant surv) {
        for (SurveillantsListData data : dataModel) {
            if (data.getSurv() == surv) {
                dataModel.remove(data);
                break;
            }
        }
    }

    public ObservableList<SurveillantsListData> getDataModel() {
        return FXCollections.unmodifiableObservableList(dataModel);
    }
}