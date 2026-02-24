package dribblesoft.application.panes.update;

import dribblesoft.DataRepresntation.DataModel.Option;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.myControls.MyLabel;
import dribblesoft.application.myControls.WarningLabel;
import dribblesoft.application.panes.creation.SaveLogicOption;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.application.utilities.Fonts;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class MOption extends GridPane {
    private Label lTitle;
    private Label lNom;
    private Label lAbreg;
    private Label lCycle;
    private WarningLabel wNom;
    private WarningLabel wAbreg;
    private WarningLabel wCycle;
    private TextField tfNom;
    private TextField tfAbreg;
    private ComboBox<String> cbCycle;
    private MyButton save;
    private MyButton cancel;

    private StringProperty nom;
    private StringProperty abreg;
    private StringProperty cycle;

    private BooleanProperty dataValidity;
    private boolean isNomValid;
    private boolean isAbregValid;
    private boolean isCycleValid;

    private final Option option;

    private Stage owner;

    public MOption(Option option) {
        this.option = option;
        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.setPadding(new Insets(50, 50, 50, 200));

        this.createTitle();
        this.createLabels();
        this.createWarningLabels();
        this.createFields();
        this.createComboBox();
        this.createProperties();
        this.saveButton();
        this.cancelButton();
        this.layingOutNodes();
    }

    private void createTitle() {
        this.lTitle = new Label("Modification d'une option");
        this.lTitle.setFont(Fonts.getFont(Fonts.MAIN_TITLE));
    }

    private void createLabels() {
        this.lNom = new MyLabel("Nom de l'option");
        this.lAbreg = new MyLabel("Abréviation");
        this.lCycle = new MyLabel("Type d'option");
    }

    private void createWarningLabels() {
        String espace = "                                        ";
        this.wNom = new WarningLabel(espace, "Ce champ est obligatoire");
        this.wAbreg = new WarningLabel(espace, "Ce champ est obligatoire");
        this.wCycle = new WarningLabel(espace, "Veuillez sélectionner le type d'option");
    }

    private void createFields() {
        this.tfNom = new TextField(option.getNom().getValeur());
        this.tfAbreg = new TextField(option.getAbreviation().getValeur());
    }

    private void createComboBox() {
        this.cbCycle = new ComboBox<>();
        this.cbCycle.getItems().addAll("Humanités (H)", "Humanités Techniques (HT)");
        this.cbCycle.getSelectionModel().select(option.getCycle().getValeur());
    }

    private void createProperties() {
        this.nom = new SimpleStringProperty();
        this.abreg = new SimpleStringProperty();
        this.cycle = new SimpleStringProperty();

        this.nom.bind(this.tfNom.textProperty());
        this.abreg.bind(this.tfAbreg.textProperty());
        this.cycle.bind(this.cbCycle.getSelectionModel().selectedItemProperty());

        this.dataValidity = new SimpleBooleanProperty(false);
    }

    private void validateData() {
        this.isNomValid = nom.get() != null && !nom.get().isBlank();
        this.isAbregValid = abreg.get() != null && !abreg.get().isBlank();
        this.isCycleValid = cycle.get() != null && !cycle.get().isBlank();
        this.dataValidity.set(isNomValid && isAbregValid && isCycleValid);
    }

    private void saveButton() {
        this.save = new MyButton("Enregistrer");
        this.save.setOnAction(e -> {
            validateData();
            if (!dataValidity.get()) {
                SaveLogicOption logic = new SaveLogicOption();
                logic.setNom(isNomValid);
                logic.setAbreg(isAbregValid);
                logic.handleSave();
                logic.getDialog().showAndWait();

                if (!isNomValid) wNom.setText2(); else wNom.setText1();
                if (!isAbregValid) wAbreg.setText2(); else wAbreg.setText1();
                if (!isCycleValid) wCycle.setText2(); else wCycle.setText1();

                e.consume();
                return;
            }

            tfNom.setEditable(false);
            tfAbreg.setEditable(false);
            cbCycle.setDisable(true);

            try {
                option.setNom(nom.get());
                option.setAbreviation(abreg.get());
                option.setCycle(cycle.get());
                option.update();
            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.UPDATE, dae.getSource());
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
            }

            save.setDisable(true);
            cancel.setDisable(true);

            this.owner.close();
        });
    }

    private void cancelButton() {
        this.cancel = new MyButton("Annuler");
        this.cancel.setOnAction(e -> {
            tfNom.setText(option.getNom().getValeur());
            tfAbreg.setText(option.getAbreviation().getValeur());
            cbCycle.getSelectionModel().select(option.getCycle().getValeur());

            if(owner != null) {
                owner.close();
            }
        });
    }

    private void layingOutNodes() {
        HBox buttonsBox = new HBox(save, cancel);
        buttonsBox.setSpacing(30);
        buttonsBox.setAlignment(Pos.CENTER);

        this.getChildren().addAll(lTitle, lNom, tfNom, wNom, lAbreg, tfAbreg, wAbreg, lCycle, cbCycle, wCycle, buttonsBox);
        this.setVgap(10);
        this.setHgap(20);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setHalignment(HPos.LEFT);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setHalignment(HPos.LEFT);
        ColumnConstraints col3 = new ColumnConstraints();
        col3.setHalignment(HPos.LEFT);

        this.getColumnConstraints().addAll(col1, col2, col3);

        for (int i = 0; i < 5; i++) {
            RowConstraints row = new RowConstraints();
            row.setValignment(VPos.CENTER);
            this.getRowConstraints().add(row);
        }

        GridPane.setConstraints(lTitle, 0, 0, 2, 1);
        GridPane.setHalignment(lTitle, HPos.CENTER);
        GridPane.setMargin(lTitle, new Insets(0, 0, 40, 0));

        GridPane.setConstraints(lNom, 0, 1);
        GridPane.setConstraints(tfNom, 1, 1);
        GridPane.setConstraints(wNom, 2, 1);

        GridPane.setConstraints(lAbreg, 0, 2);
        GridPane.setConstraints(tfAbreg, 1, 2);
        GridPane.setConstraints(wAbreg, 2, 2);

        GridPane.setConstraints(lCycle, 0, 3);
        GridPane.setConstraints(cbCycle, 1, 3);
        GridPane.setConstraints(wCycle, 2, 3);

        GridPane.setConstraints(buttonsBox, 0, 4, 2, 1);
    }

    public Button getSave(){
        return save;
    }

    public Stage getOwner() {
        return owner;
    }

    public void setOwner(Stage owner) {
        this.owner = owner;
    }
}