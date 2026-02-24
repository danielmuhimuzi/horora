package dribblesoft.application.panes.update;

import dribblesoft.DataRepresntation.DataModel.Prof;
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

public class MProf extends GridPane {
    private final Prof prof;

    private Label lTitle;
    private Label lNom;
    private Label lPostNom;
    private Label lPrenom;
    private Label lDomaine;

    private TextField tfNom;
    private TextField tfPostNom;
    private TextField tfPrenom;
    private TextField tfDomaine;

    private WarningLabel wNom;
    private WarningLabel wPostNom;
    private WarningLabel wPrenom;

    private Button save;
    private Button cancel;

    private boolean dataValidity;
    private boolean isNomValid;
    private boolean isPostNomValid;
    private boolean isPrenomValid;

    private StringProperty pNom;
    private StringProperty pPostNom;
    private StringProperty pPrenom;
    private StringProperty pDomaine;

    private Stage owner;

    public MProf(Prof prof) {
        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.setPadding(new Insets(0, 0, 0, 200));

        this.prof = prof;
        createLabels();
        createTextFields();
        createWarningLabels();
        createProperties();
        saveButton();
        cancelButton();
        layoutNodes();
    }

    private void createLabels() {
        this.lTitle = new Label("Modification d'un enseignant");
        this.lNom = new Label("Nom");
        this.lPostNom = new Label("Post-nom");
        this.lPrenom = new Label("Prénom");
        this.lDomaine = new Label("Domaine");
    }

    private void createTextFields() {
        this.tfNom = new TextField(prof.getNom().getValeur());
        this.tfPostNom = new TextField(prof.getPostNom().getValeur());
        this.tfPrenom = new TextField(prof.getPrenom().getValeur());
        this.tfDomaine = new TextField(prof.getDomaine().getValeur());
    }

    private void createWarningLabels() {
        this.wNom = new WarningLabel("                              ", "Ce champ est obligatoire");
        this.wPostNom = new WarningLabel("                              ", "Ce champ est obligatoire");
        this.wPrenom = new WarningLabel("                              ", "Ce champ est obligatoire");
    }

    private void createProperties() {
        this.pNom = new SimpleStringProperty();
        this.pNom.bind(this.tfNom.textProperty());

        this.pPostNom = new SimpleStringProperty();
        this.pPostNom.bind(this.tfPostNom.textProperty());

        this.pPrenom = new SimpleStringProperty();
        this.pPrenom.bind(this.tfPrenom.textProperty());

        this.pDomaine = new SimpleStringProperty();
        this.pDomaine.bind(this.tfDomaine.textProperty());
    }

    private void computeDataValidity() {
        this.isNomValid = pNom.get() != null && !pNom.get().isBlank();
        this.isPostNomValid = pPostNom.get() != null && !pPostNom.get().isBlank();
        this.isPrenomValid = pPrenom.get() != null && !pPrenom.get().isBlank();
        this.dataValidity = isNomValid && isPostNomValid && isPrenomValid;
    }

    private void saveButton() {
        this.save = new MyButton("Enregistrer");
        this.save.setOnAction(e -> {
            computeDataValidity();
            if (!dataValidity) {
                UpdateLogicProf logic = new UpdateLogicProf();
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
            tfDomaine.setEditable(false);

            prof.setNom(pNom.get());
            prof.setPostNom(pPostNom.get());
            prof.setPrenom(pPrenom.get());
            prof.setDomaine(pDomaine.get());
            try {
                prof.update();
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
        this.cancel = new MyButton("Annuler");
        this.cancel.setOnAction(e -> {
            tfNom.setText(prof.getNom().getValeur());
            tfPostNom.setText(prof.getPostNom().getValeur());
            tfPrenom.setText(prof.getPrenom().getValeur());
            tfDomaine.setText(prof.getDomaine().getValeur());
            tfNom.setEditable(true);
            tfPostNom.setEditable(true);
            tfPrenom.setEditable(true);
            tfDomaine.setEditable(true);

            if(owner != null) {
                owner.close();
            }
        });
    }

    private void layoutNodes() {
        HBox buttonBox = new HBox(save, cancel);
        buttonBox.setSpacing(30);
        buttonBox.setAlignment(Pos.CENTER);

        getChildren().addAll(lTitle, lNom, tfNom, wNom,
                lPostNom, tfPostNom, wPostNom,
                lPrenom, tfPrenom, wPrenom,
                lDomaine, tfDomaine,
                buttonBox);
        setVgap(15);
        setHgap(30);
        setPadding(new Insets(25));

        ColumnConstraints col0 = new ColumnConstraints();
        col0.setHalignment(HPos.LEFT);
        col0.setHgrow(Priority.NEVER);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setHalignment(HPos.CENTER);
        col1.setHgrow(Priority.SOMETIMES);

        ColumnConstraints col2 = new ColumnConstraints();
        col2.setHalignment(HPos.CENTER);
        col2.setHgrow(Priority.ALWAYS);

        this.getColumnConstraints().addAll(col0, col1, col2);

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

        GridPane.setConstraints(lDomaine, 0, 4);
        GridPane.setConstraints(tfDomaine, 1, 4);

        GridPane.setConstraints(buttonBox, 0, 5, 2, 1);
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