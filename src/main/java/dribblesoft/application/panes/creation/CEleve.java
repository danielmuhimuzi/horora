package dribblesoft.application.panes.creation;

import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Eleve;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.myControls.MyLabel;
import dribblesoft.application.myControls.WarningLabel;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.application.utilities.Fonts;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class CEleve extends GridPane {

    private Label lTitle;
    private Label lNom;
    private Label lPostNom;
    private Label lPrenom;

    private TextField tfNom;
    private TextField tfPostNom;
    private TextField tfPrenom;

    private WarningLabel wNom;
    private WarningLabel wPostNom;
    private WarningLabel wPrenom;

    private Button save;
    private Button cancel;

    private StringProperty nom;
    private StringProperty postNom;
    private StringProperty prenom;

    private final Classe classe;

    private boolean isNomValid;
    private boolean isPostNomValid;
    private boolean isPrenomValid;
    private boolean dataValidity;

    private Stage owner;

    public CEleve(Classe classe) {
        this.classe = classe;
        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.setPadding(new Insets(30, 30, 30, 200));

        this.createTitle();
        this.createLabels();
        this.createTextFields();
        this.createWarningLabels();
        this.createProperties();
        this.saveButton();
        this.cancelButton();
        this.LayingOutNodes();
    }

    private void createTitle() {
        this.lTitle = new Label("Créer un nouvel élève");
        this.lTitle.setFont(Fonts.getFont(Fonts.MAIN_TITLE));
    }

    private void createLabels() {
        this.lNom = new MyLabel("Nom");
        this.lPostNom = new MyLabel("Post-nom");
        this.lPrenom = new MyLabel("Prénom");
    }

    private void createTextFields() {
        this.tfNom = new TextField();
        this.tfNom.setPromptText("KABASELE");

        this.tfPostNom = new TextField();
        this.tfPostNom.setPromptText("FATAKI");

        this.tfPrenom = new TextField();
        this.tfPrenom.setPromptText("JEAN");
    }

    private void createWarningLabels() {
        String pad = "                                    ";
        String text = "Ce champ est obligatoire";
        this.wNom = new WarningLabel(pad, text);
        this.wPostNom = new WarningLabel(pad, text);
        this.wPrenom = new WarningLabel(pad, text);
    }

    private void createProperties() {
        this.nom = new SimpleStringProperty();
        this.nom.bind(this.tfNom.textProperty());

        this.postNom = new SimpleStringProperty();
        this.postNom.bind(this.tfPostNom.textProperty());

        this.prenom = new SimpleStringProperty();
        this.prenom.bind(this.tfPrenom.textProperty());
    }

    private void computeDataValidity() {
        this.isNomValid = this.nom.get() != null && !this.nom.get().isEmpty();
        this.isPostNomValid = this.postNom.get() != null && !this.postNom.get().isEmpty();
        this.isPrenomValid = this.prenom.get() != null && !this.prenom.get().isEmpty();

        this.dataValidity = this.isNomValid && this.isPostNomValid && this.isPrenomValid;
    }

    private void saveButton() {
        this.save = new MyButton("Enregistrer");

        this.save.setOnAction(e -> {
            this.computeDataValidity();

            if (!this.dataValidity) {
                SaveLogicEleve saveLogic = new SaveLogicEleve();
                saveLogic.setNom(this.isNomValid);
                saveLogic.setPostNom(this.isPostNomValid);
                saveLogic.setPrenom(this.isPrenomValid);
                saveLogic.handleSave();
                saveLogic.getDialog().show();

                if (!this.isNomValid) this.wNom.setText2(); else this.wNom.setText1();
                if (!this.isPostNomValid) this.wPostNom.setText2(); else this.wPostNom.setText1();
                if (!this.isPrenomValid) this.wPrenom.setText2(); else this.wPrenom.setText1();

                e.consume();
                return;
            }
            else {
                this.tfNom.setEditable(false);
                this.tfPostNom.setEditable(false);
                this.tfPrenom.setDisable(true);

                try {
                    Eleve eleve = new Eleve();
                    eleve.setNom(nom.get());
                    eleve.setPostNom(postNom.get());
                    eleve.setPrenom(prenom.get());
                    eleve.setClasse(classe.getId());
                    eleve.insert();

                    this.wNom.setVisible(false);
                    this.wPostNom.setVisible(false);
                    this.wPrenom.setVisible(false);

                    this.save.setDisable(true);
                    this.cancel.setDisable(true);
                } catch (DatabaseAccessException dae) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.INSERT, dae.getSource());
                } catch (TriggerException te) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                }

                this.owner.close();
            }
        });
    }

    private void cancelButton() {
        this.cancel = new MyButton("Annuler");
        this.cancel.setOnAction(e -> {
            this.tfNom.clear();
            this.tfPostNom.clear();
            this.tfPrenom.clear();

            if(this.owner != null) {
                this.owner.close();
            }
        });
    }

    private void LayingOutNodes() {
        HBox buttonsBox = new HBox(this.save, this.cancel);
        buttonsBox.setSpacing(30);
        buttonsBox.setAlignment(Pos.CENTER);

        this.getChildren().addAll(
                this.lTitle,
                this.lNom, this.tfNom, this.wNom,
                this.lPostNom, this.tfPostNom, this.wPostNom,
                this.lPrenom, this.tfPrenom, this.wPrenom, buttonsBox
        );

        this.setHgap(20);
        this.setVgap(10);

        ColumnConstraints col0 = new ColumnConstraints();
        col0.setHalignment(HPos.LEFT);
        col0.setHgrow(Priority.NEVER);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setHalignment(HPos.LEFT);
        col1.setHgrow(Priority.SOMETIMES);

        ColumnConstraints col2 = new ColumnConstraints();
        col2.setHalignment(HPos.LEFT);
        col2.setHgrow(Priority.SOMETIMES);

        this.getColumnConstraints().addAll(col0, col1, col2);

        for (int i = 0; i < 5; i++) {
            RowConstraints row = new RowConstraints();
            row.setValignment(VPos.CENTER);
            row.setVgrow(Priority.NEVER);
            this.getRowConstraints().add(row);
        }

        GridPane.setConstraints(this.lTitle, 0, 0, 2, 1);
        GridPane.setHalignment(this.lTitle, HPos.CENTER);
        GridPane.setMargin(this.lTitle, new Insets(0, 0, 40, 0));

        GridPane.setConstraints(this.lNom, 0, 1);
        GridPane.setConstraints(this.tfNom, 1, 1);
        GridPane.setConstraints(this.wNom, 2, 1);

        GridPane.setConstraints(this.lPostNom, 0, 2);
        GridPane.setConstraints(this.tfPostNom, 1, 2);
        GridPane.setConstraints(this.wPostNom, 2, 2);

        GridPane.setConstraints(this.lPrenom, 0, 3);
        GridPane.setConstraints(this.tfPrenom, 1, 3);
        GridPane.setConstraints(this.wPrenom, 2, 3);

        GridPane.setConstraints(buttonsBox, 0, 4, 2, 1);
    }

    public Eleve getEleve() {
        try {
            Eleve eleve = new Eleve();
            eleve.setNom(nom.get());
            eleve.setPostNom(postNom.get());
            eleve.setPrenom(prenom.get());
            eleve.setClasse(classe.getId());

            return eleve;
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.INSERT, dae.getSource());
            return null;
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
            return null;
        }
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