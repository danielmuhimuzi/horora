package dribblesoft.application.creationHoraireCours;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Prof;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.myControls.MyLabel;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.flyWeight.FlyWeight;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.layout.Background;
import javafx.scene.layout.VBox;

import java.util.Objects;

public class HCAssChargeHorProfRight extends VBox {

    private final ListView<Prof> listProf;

    public HCAssChargeHorProfRight() {
        this.setPadding(new Insets(20.0));
        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/application/cssFiles/my-list-view.css")).toExternalForm());

        Label title = new MyLabel("Liste des enseignants");
        this.getChildren().add(title);

        this.listProf = new ListView<>();
        this.listProf.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Prof item, boolean empty) {
                super.updateItem(item, empty);
                this.setBackground(Background.EMPTY);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String text = item.getNom().getValeur() + " " +
                            item.getPostNom().getValeur() + " " +
                            item.getPrenom().getValeur();
                    setText(text);
                }
            }
        });

        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(3).getValues()) {
                Prof prof = (Prof) base;
                this.listProf.getItems().add(prof);
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }

        this.listProf.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        this.getChildren().add(listProf);
    }

    public ReadOnlyObjectProperty<Prof> selectedItemProperty() {
        return this.listProf.getSelectionModel().selectedItemProperty();
    }

    public void selectFirstItem() {
        if (!this.listProf.getItems().isEmpty()) {
            this.listProf.getSelectionModel().select(0);
        }
    }
}