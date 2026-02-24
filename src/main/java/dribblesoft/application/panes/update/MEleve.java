package dribblesoft.application.panes.update;

import dribblesoft.DataRepresntation.DataModel.Eleve;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.myControls.WarningLabel;
import dribblesoft.application.utilities.Backgrounds;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class MEleve extends GridPane {
    private final Eleve eleve;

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

    private boolean isNomValid;
    private boolean isPostNomValid;
    private boolean isPrenomValid;
    private boolean dataValidity;

    private Stage owner;

    public MEleve(Eleve eleve) {
        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.setPadding(new Insets(0, 0, 0, 200));

        this.eleve = eleve;
        createLabels();
        createTextFields();
        createWarningLabels();
        createProperties();
        saveButton();
        cancelButton();
        layoutNodes();
    }

    private void createLabels() {
        lTitle = new Label("Modification d'un élève");
        lNom = new Label("Nom");
        lPostNom = new Label("Post-nom");
        lPrenom = new Label("Prénom");
    }

    private void createTextFields() {
        tfNom = new TextField(eleve.getNom().getValeur());
        tfPostNom = new TextField(eleve.getPostNom().getValeur());
        tfPrenom = new TextField(eleve.getPrenom().getValeur());
    }

    private void createWarningLabels() {
        String pad = "                              ";
        String text = "Ce champ est obligatoire";
        wNom = new WarningLabel(pad, text);
        wPostNom = new WarningLabel(pad, text);
        wPrenom = new WarningLabel(pad, text);
    }

    private void createProperties() {
        nom = new SimpleStringProperty();
        postNom = new SimpleStringProperty();
        prenom = new SimpleStringProperty();
        nom.bind(tfNom.textProperty());
        postNom.bind(tfPostNom.textProperty());
        prenom.bind(tfPrenom.textProperty());
    }

    private void computeDataValidity() {
        isNomValid = nom.get() != null && !nom.get().isEmpty();
        isPostNomValid = postNom.get() != null && !postNom.get().isEmpty();
        isPrenomValid = prenom.get() != null && !prenom.get().isEmpty();
        dataValidity = isNomValid && isPostNomValid && isPrenomValid;
    }

    private void saveButton() {
        save = new MyButton("Enregistrer");
        save.setOnAction(e -> {
            computeDataValidity();
            if (!dataValidity) {
                UpdateLogicEleve logic = new UpdateLogicEleve();
                logic.setNom(isNomValid);
                logic.setPostNom(isPostNomValid);
                logic.setPrenom(isPrenomValid);
                logic.handleSave();
                logic.getDialog().showAndWait();

                if (!isNomValid) wNom.setText2(); else wNom.setText1();
                if (!isPostNomValid) wPostNom.setText2(); else wPostNom.setText1();
                if (!isPrenomValid) wPrenom.setText2(); else wPrenom.setText1();

                e.consume();
                return;
            }

            tfNom.setEditable(false);
            tfPostNom.setEditable(false);
            tfPrenom.setEditable(false);

            eleve.setNom(nom.get());
            eleve.setPostNom(postNom.get());
            eleve.setPrenom(prenom.get());

            try {
                eleve.update();
            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.UPDATE, dae.getSource());
                return;
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                return;
            }

            save.setDisable(true);
            cancel.setDisable(true);

            this.owner.close();
        });
    }

    private void cancelButton() {
        cancel = new MyButton("Annuler");
        cancel.setOnAction(e -> {
            tfNom.setText(eleve.getNom().getValeur());
            tfPostNom.setText(eleve.getPostNom().getValeur());
            tfPrenom.setText(eleve.getPrenom().getValeur());
            tfNom.setEditable(true);
            tfPostNom.setEditable(true);
            tfPrenom.setEditable(true);

            if(owner != null) {
                owner.close();
            }
        });
    }

    private void layoutNodes() {
        HBox buttonBox = new HBox(save, cancel);
        buttonBox.setSpacing(30);
        buttonBox.setAlignment(Pos.CENTER);

        getChildren().addAll(lTitle, lNom, tfNom, wNom, lPostNom, tfPostNom, wPostNom, lPrenom, tfPrenom, wPrenom, buttonBox);
        setVgap(15);
        setHgap(30);
        setPadding(new Insets(25));

        getColumnConstraints().addAll(
                new ColumnConstraints(100, 100, Double.MAX_VALUE, Priority.NEVER, HPos.LEFT, true),
                new ColumnConstraints(200, 200, Double.MAX_VALUE, Priority.ALWAYS, HPos.LEFT, true),
                new ColumnConstraints(200, 200, Double.MAX_VALUE, Priority.SOMETIMES, HPos.LEFT, true)
        );

        GridPane.setConstraints(lTitle, 0, 0, 2, 1);
        GridPane.setHalignment(lTitle, HPos.CENTER);
        GridPane.setMargin(lTitle, new Insets(0, 0, 40, 0));

        GridPane.setConstraints(lNom, 0, 1);
        GridPane.setConstraints(tfNom, 1, 1);
        GridPane.setConstraints(wNom, 2, 1);

        GridPane.setConstraints(lPostNom, 0, 2);
        GridPane.setConstraints(tfPostNom, 1, 2);
        GridPane.setConstraints(wPostNom, 2, 2);

        GridPane.setConstraints(lPrenom, 0, 3);
        GridPane.setConstraints(tfPrenom, 1, 3);
        GridPane.setConstraints(wPrenom, 2, 3);

        GridPane.setConstraints(buttonBox, 0, 4, 2, 1);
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