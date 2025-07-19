package dribblesoft.application.creationHoraireSurveillance;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Option;
import dribblesoft.DataRepresntation.DataModel.SalleExamen;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.flyWeight.FlyWeight;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class AssignerNbrSurvAuxSalles extends VBox {
    private final ObservableList<SalleExamen> salles;
    private final Map<Integer, Integer> originalSurvCount = new HashMap<>();

    public AssignerNbrSurvAuxSalles() {
        this.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/application/cssFiles/my-table-view-style.css")).toExternalForm());
        this.setSpacing(20.0);
        this.setPadding(new Insets(30.0));
        this.setAlignment(Pos.CENTER);
        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15, 0.1, 5, 5));

        Label title = createTitle();
        this.salles = createListSalles();
        TableView<SalleExamen> table = createTableView();

        this.getChildren().addAll(title, table);
    }

    private Label createTitle() {
        Label label = new Label("Assigner le nombre de Surveillants aux salles");
        label.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        return label;
    }

    private ObservableList<SalleExamen> createListSalles() {
        ObservableList<SalleExamen> list = FXCollections.observableArrayList();
        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(12).getValues()) {
                SalleExamen salle = (SalleExamen) base;
                list.add(salle);
                originalSurvCount.put(salle.getId(), salle.getNbrSurveillants());
            }
        } catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
        } catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }
        return list;
    }

    private TableView<SalleExamen> createTableView() {
        TableView<SalleExamen> tableView = new TableView<>();
        tableView.setItems(salles);
        tableView.setMaxWidth(600);

        // Nom de la salle
        TableColumn<SalleExamen, String> nameColumn = new TableColumn<>("Nom de la salle");
        nameColumn.setCellValueFactory(cellData -> {
            SalleExamen salle = cellData.getValue();
            return new ReadOnlyStringWrapper(salle.getNom() + " (" + salle.getAbrege() + ")");
        });
        nameColumn.setMinWidth(150);

        // Classe
        TableColumn<SalleExamen, String> classeCol = new TableColumn<>("Classe");
        classeCol.setCellValueFactory(cellData -> {
            SalleExamen salle = cellData.getValue();
            int classeId = salle.getClasse();
            if (classeId == 0) {
                return new ReadOnlyStringWrapper("");
            }
            try {
                Classe classe = (Classe) FlyWeight.getFlyWeight(2).get(classeId);
                Option op = (Option) FlyWeight.getFlyWeight(22).get(classe.getOption().getValeur());
                String text = classe.getDegre().getValeur().chiffre() + "e " + op.getAbreviation().getValeur();
                String ordre = classe.getOrdre().getValeur();
                if (ordre != null && !ordre.isEmpty()) {
                    text += " " + ordre;
                }
                return new ReadOnlyStringWrapper(text);
            } catch (DatabaseAccessException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
            } catch (TriggerException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
            }
            return new ReadOnlyStringWrapper("");
        });
        classeCol.setMinWidth(200);

        // Nbre de Surveillants
        TableColumn<SalleExamen, Integer> surveillantsCol = new TableColumn<>("Nbre de Surveillants");
        surveillantsCol.setMinWidth(150);
        surveillantsCol.setCellFactory(tc -> new TableCell<SalleExamen, Integer>() {
            private final ComboBox<Integer> comboBox = new ComboBox<>(FXCollections.observableArrayList(1, 2, 3, 4, 5));

            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getIndex() >= salles.size()) {
                    setGraphic(null);
                } else {
                    SalleExamen salle = getTableView().getItems().get(getIndex());
                    comboBox.setValue(salle.getNbrSurveillants() > 0 ? salle.getNbrSurveillants() : 1);
                    comboBox.setOnAction(event -> salle.setNbrSurveillants(comboBox.getValue()));
                    setGraphic(comboBox);
                }
            }
        });

        tableView.getColumns().addAll(nameColumn, classeCol, surveillantsCol);
        return tableView;
    }

    public void updateNbrSurveillants() {
        for (SalleExamen salle : salles) {
            int original = originalSurvCount.getOrDefault(salle.getId(), 1);
            int current = salle.getNbrSurveillants();
            if (original != current) {
                try {
                    salle.update();
                } catch (DatabaseAccessException e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.UPDATE, e.getSource());
                } catch (TriggerException e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
                }
            }
            originalSurvCount.put(salle.getId(), current);
        }
    }
}