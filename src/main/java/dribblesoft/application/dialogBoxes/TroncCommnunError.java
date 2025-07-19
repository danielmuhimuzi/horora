package dribblesoft.application.dialogBoxes;

import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.ContrainteCours;
import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DataRepresntation.DataModel.Option;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.stages.MainStage;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.flyWeight.FlyWeight;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.scene.text.TextFlow;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.util.Objects;

public class TroncCommnunError extends Stage {
    private final TableView<Cours> table;
    private final ObservableList<Cours> items;

    public TroncCommnunError(ObservableList<Cours> items) {
        this.initStyle(StageStyle.UTILITY);
        this.initModality(Modality.APPLICATION_MODAL);
        this.initOwner(MainStage.getInstance());
        this.getIcons().add(new Image("/application/icons/logo_horora_titlebar.png"));
        this.setWidth(500.0);
        this.setHeight(400.0);

        this.items = FXCollections.observableList(items);

        ScrollPane contentPane = new ScrollPane();
        VBox content = new VBox();
        content.setBackground(new Background(new BackgroundFill[]{Backgrounds.get(2)}));
        content.setPadding(new Insets(20.0));
        content.setSpacing(15.0);
        content.setAlignment(Pos.CENTER);
        content.setPrefWidth(500.0);
        content.setPrefHeight(750.0);

        Label title = new Label("Impossible d'enregistrer le tronc-commun");
        title.setWrapText(true);
        content.getChildren().add(title);

        Text text = new Text("Les cours dispensés en tronc-commun doivent avoir le même volume horaire et aussi le même nombre d'heures par séance. Veuillez rentrer dans les cours concernés pour modifier les paramètres.");
        TextFlow textContainer = new TextFlow(text);
        textContainer.setTextAlignment(TextAlignment.LEFT);
        content.getChildren().add(textContainer);

        this.table = new TableView<>();
        this.createTableView();
        content.getChildren().add(this.table);

        Button ok = new MyButton("Ok");
        ok.setOnAction(event -> this.close());
        content.getChildren().add(ok);

        contentPane.setContent(content);
        Scene scene = new Scene(contentPane);
        this.setScene(scene);
    }

    private void createTableView() {
        table.setEditable(false);
        table.setSortPolicy(null);
        table.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/application/cssFiles/my-table-view-style.css")).toExternalForm());

        TableColumn<Cours, String> nom = new TableColumn<>("Cours");
        nom.setCellValueFactory(cellData -> {
            Cours cours = cellData.getValue();
            String nomCours = cours.getNom().getValeur() + " (" + cours.getAbrege().getValeur() + ")";
            return new ReadOnlyStringWrapper(nomCours);
        });
        table.getColumns().add(nom);

        TableColumn<Cours, String> classe = new TableColumn<>("Classe");
        classe.setCellValueFactory(cellData -> {
            ReadOnlyStringWrapper retour = new ReadOnlyStringWrapper();
            try {
                Cours cours = cellData.getValue();
                Classe cl = (Classe) FlyWeight.getFlyWeight(2).get(cours.getClasse().getValeur());
                Option op = (Option) FlyWeight.getFlyWeight(22).get(cl.getOption().getValeur());

                String text = cl.getDegre().getValeur().chiffre() + "e " + op.getAbreviation().getValeur();
                String ordre = cl.getOrdre().getValeur();
                if (ordre != null && !ordre.isEmpty()) {
                    text += " " + ordre;
                }
                retour.set(text);
            } catch (DatabaseAccessException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
            } catch (TriggerException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
            }
            return retour;
        });
        table.getColumns().add(classe);

        TableColumn<Cours, Number> nbrHCol = new TableColumn<>("Volume horaire");
        nbrHCol.setEditable(true);
        nbrHCol.setCellValueFactory(cellData -> {
            SimpleIntegerProperty retour = new SimpleIntegerProperty();
            try {
                ContrainteCours cc = cellData.getValue().getContrCours();
                retour.set(cc.getNbrHeures().getValeur());
            } catch (DatabaseAccessException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
            } catch (TriggerException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
            }
            return retour;
        });
        table.getColumns().add(nbrHCol);

        TableColumn<Cours, Number> nbrHCCol = new TableColumn<>("Nbr d'heures par séance");
        nbrHCCol.setEditable(true);
        nbrHCCol.setCellValueFactory(cellData -> {
            SimpleIntegerProperty retour = new SimpleIntegerProperty();
            try {
                ContrainteCours cc = cellData.getValue().getContrCours();
                retour.set(cc.getNbrHeuresCons().getValeur());
            } catch (DatabaseAccessException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
            } catch (TriggerException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
            }
            return retour;
        });
        table.getColumns().add(nbrHCCol);

        table.getItems().addAll(this.items);
    }
}