package dribblesoft.application.panes;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Option;
import dribblesoft.DataRepresntation.general.GeneralInfo;
import dribblesoft.DataRepresntation.general.ProgressionMonitor;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.dialogBoxes.HororaErrorAlert.HororaErrorType;
import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.myControls.MyLabel;
import dribblesoft.application.panes.creation.CEcole;
import dribblesoft.application.panes.update.MEcole;
import dribblesoft.application.stages.ConfirmationResetAnneeStage;
import dribblesoft.application.stages.MainStage;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.application.utilities.Fonts;
import dribblesoft.flyWeight.FlyWeight;
import javafx.event.ActionEvent;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.Objects;

public class EcolePane extends BorderPane {

    private final StackPane content;
    private ProgressionMonitor monitor;
    private static EcolePane instance;

    private EcolePane() {
        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.content = new StackPane();
        this.setCenter(this.content);

        try {
            this.monitor = ProgressionMonitor.get();
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorType.TRIGGER, te);
        }

        if (!this.monitor.isEcoleReady()) {
            showCreationPrompt();
        } else {
            showEcoleDetails();
        }
    }

    private void showCreationPrompt() {
        BorderPane pane = new BorderPane();
        pane.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));

        Label message = new Label("L'école n'a pas encore été créée.");
        message.setFont(Fonts.getFont(5));

        MyButton createButton = new MyButton("Créer");
        createButton.setOnAction(e -> openCreationDialog());

        VBox box = new VBox(20, message, createButton);
        box.setAlignment(Pos.CENTER);

        pane.setCenter(box);
        content.getChildren().setAll(pane);
    }

    private void openCreationDialog() {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initOwner(MainStage.getInstance());
        dialog.setTitle("Enregistrement école");
        dialog.getIcons().add(new Image("/application/icons/logo_horora_titlebar.png"));

        CEcole root = new CEcole();
        root.setOwner(dialog);
        root.getSave().addEventHandler(ActionEvent.ACTION, event -> {
            showEcoleDetails();
        });
        Scene scene = new Scene(root);
        dialog.setScene(scene);
        dialog.setTitle("Créer l'école");
        dialog.setWidth(800);
        dialog.setHeight(600);
        dialog.centerOnScreen();
        dialog.showAndWait();
    }

    private void showEcoleDetails() {
        GeneralInfo ecole = null;

        try {
            ecole = GeneralInfo.get();
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorType.TRIGGER, te);
        }

        GridPane grid = new GridPane();
        grid.setVgap(15);
        grid.setHgap(20);
        grid.setPadding(new Insets(40));

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setHalignment(HPos.LEFT);
        col1.setHgrow(Priority.NEVER);

        ColumnConstraints col2 = new ColumnConstraints();
        col2.setHalignment(HPos.LEFT);
        col2.setHgrow(Priority.ALWAYS);

        grid.getColumnConstraints().addAll(col1, col2);

        int row = 0;
        assert ecole != null;
        row = addRow(grid, row, "Nom de l'école", ecole.getNom().getValeur());
        row = addRow(grid, row, "Année scolaire", ecole.getAnneeScolaire().getValeur());
        row = addRow(grid, row, "Province", ecole.getProvince().getValeur());
        row = addRow(grid, row, "Ville", ecole.getVille().getValeur());
        row = addRow(grid, row, "Commune", ecole.getAgreement().getValeur());
        row = addRow(grid, row, "Adresse", ecole.getAdresse().getValeur());
        row = addRow(grid, row, "Email", ecole.getE_mail().getValeur());
        row = addRow(grid, row, "Site web", ecole.getWebSite().getValeur());
        row = addRow(grid, row, "Téléphone", ecole.getTele().getValeur());

        MyLabel optionsLabel = new MyLabel("Options associées :");
        GridPane.setMargin(optionsLabel, new Insets(20, 0, 10, 0));
        grid.add(optionsLabel, 0, row++, 2, 1);

        ListView<Option> optionsList = createListViewOptions();
        grid.add(optionsList, 0, row++, 2, 1);

        MyButton btnModifier = new MyButton("Modifier");
        btnModifier.setOnAction(event -> openUpdateDialog());

        MyButton btnNouvelleAnnee = new MyButton("Commencer une nouvelle année scolaire");
        btnNouvelleAnnee.setOnAction(event -> new ConfirmationResetAnneeStage().showAndWait());

        HBox buttonBox = new HBox(20, btnModifier, btnNouvelleAnnee);
        buttonBox.setAlignment(Pos.CENTER);
        GridPane.setMargin(buttonBox, new Insets(30, 0, 0, 0));

        grid.add(buttonBox, 0, row++, 2, 1);

        content.getChildren().setAll(grid);
    }

    private int addRow(GridPane grid, int row, String labelText, String valueText) {
        MyLabel label = new MyLabel(labelText);
        Label value = new Label(valueText != null ? valueText : "-");
        value.setFont(Fonts.getFont(5));

        grid.add(label, 0, row);
        grid.add(value, 1, row);
        return row + 1;
    }

    private ListView<Option> createListViewOptions() {
        ListView<Option> lvOptions = new ListView<>();
        lvOptions.setMinHeight(100);
        lvOptions.setMaxHeight(100);

        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.OPTION).getValues()) {
                lvOptions.getItems().add((Option) base);
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorType.TRIGGER, te);
        }

        lvOptions.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Option option, boolean empty) {
                super.updateItem(option, empty);
                if (option != null && !empty) {
                    setText(option.getNom().getValeur() + " (" + option.getAbreviation().getValeur() + ")");
                } else {
                    setText(null);
                }
            }
        });

        BorderStroke borderStroke = new BorderStroke(
                Color.rgb(106, 173, 232),
                BorderStrokeStyle.SOLID,
                new CornerRadii(3),
                new BorderWidths(3)
        );
        lvOptions.setBorder(new Border(borderStroke));

        lvOptions.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/application/cssFiles/my-list-view.css")).toExternalForm());

        Label placeholder = new Label("Aucune option enregistrée pour le moment");
        placeholder.setFont(Fonts.getFont(5));
        lvOptions.setPlaceholder(placeholder);

        return lvOptions;
    }

    public static void openUpdateDialog() {
        MEcole content = new MEcole();
        Scene scene = new Scene(content, 800, 600);
        Stage stage = new Stage();
        stage.setTitle("Modification de l'école");
        stage.getIcons().add(new Image("/application/icons/logo_horora_titlebar.png"));
        content.setOwner(stage);
        stage.setScene(scene);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setResizable(false);
        getInstance().showEcoleDetails();
        stage.showAndWait();
    }

    public static EcolePane getInstance() {
        if (instance == null) {
            instance = new EcolePane();
        }
        return instance;
    }
}