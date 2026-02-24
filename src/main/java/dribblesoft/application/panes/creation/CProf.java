/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.beans.property.StringProperty
 *  javafx.scene.control.Button
 *  javafx.scene.control.Label
 *  javafx.scene.control.TextField
 *  javafx.scene.layout.GridPane
 */
package dribblesoft.application.panes.creation;

import dribblesoft.DataRepresntation.DataModel.Prof;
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

public class CProf extends GridPane {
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

    private StringProperty nom;
    private StringProperty postNom;
    private StringProperty prenom;
    private StringProperty domaine;

    private boolean dataValidity;
    private boolean isNomValid;
    private boolean isPostNomValid;
    private boolean isPrenomValid;

    private Button save;
    private Button cancel;

    private Prof prof;
    private Stage owner;

    public CProf() {
        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.setPadding(new Insets(30, 30, 30, 200));

        this.createTitle();
        this.createLabels();
        this.createWarningLabels();
        this.createTextFields();
        this.createProperties();
        this.saveButton();
        this.cancelButton();
        this.LayingOutNodes();
    }

    private void createTitle() {
        this.lTitle = new Label("Créer un nouvel enseignant");
        this.lTitle.setFont(Fonts.getFont(Fonts.MAIN_TITLE));
    }

    private void createLabels() {
        this.lNom = new MyLabel("Nom");
        this.lPostNom = new MyLabel("Post-nom");
        this.lPrenom = new MyLabel("Prenom");
        this.lDomaine = new MyLabel("Domaine");
    }

    private void createWarningLabels() {
        String text1 = "                                    ";
        String text2 = "Ce champ est obligatoire";

        this.wNom = new WarningLabel(text1, text2);
        this.wPostNom = new WarningLabel(text1, text2);
        this.wPrenom = new WarningLabel(text1, text2);
    }

    private void createTextFields() {
        this.tfNom = new TextField();
        this.tfNom.setPromptText("KABASELE");

        this.tfPostNom = new TextField();
        this.tfPostNom.setPromptText("FATAKI");

        this.tfPrenom = new TextField();
        this.tfPrenom.setPromptText("JEAN");

        this.tfDomaine = new TextField();
        this.tfDomaine.setPromptText("CHIMIE");
    }

    private void createProperties() {
        this.nom = new SimpleStringProperty();
        this.nom.bind(this.tfNom.textProperty());

        this.postNom = new SimpleStringProperty();
        this.postNom.bind(this.tfPostNom.textProperty());

        this.prenom = new SimpleStringProperty();
        this.prenom.bind(this.tfPrenom.textProperty());

        this.domaine = new SimpleStringProperty();
        this.domaine.bind(this.tfDomaine.textProperty());
    }

    private void createProf() {
        try {
            this.prof = new Prof();
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }

        this.prof.setNom(this.nom.get());
        this.prof.setPostNom(this.postNom.get());
        this.prof.setPrenom(this.prenom.get());
        this.prof.setDomaine(this.domaine.get());
    }

    private void computeDataValidity() {
        this.isNomValid = !(this.nom.get() == null || this.nom.get().isEmpty());
        this.isPostNomValid = !(this.postNom.get() == null || this.postNom.get().isEmpty());
        this.isPrenomValid = this.prenom.get() != null || !this.prenom.get().isEmpty();

        this.dataValidity = this.isNomValid & this.isPostNomValid & this.isPrenomValid;
    }

    private void saveButton(){
        this.save = new MyButton("Enregistrer");

        this.save.setOnAction(e -> {
            this.computeDataValidity();

            if(!this.dataValidity) {
                SaveLogicProf saveLogic = new SaveLogicProf();
                saveLogic.setNom(this.isNomValid);
                saveLogic.setPostNom(this.isPostNomValid);
                saveLogic.setPrenom(this.isPrenomValid);
                saveLogic.handleSave();
                saveLogic.getDialog().show();

                if(!this.isNomValid)
                    this.wNom.setText2();
                else this.wNom.setText1();

                if(!this.isPostNomValid)
                    this.wPostNom.setText2();
                else this.wPostNom.setText1();

                if(!this.isPrenomValid)
                    this.wPrenom.setText2();
                else this.wPrenom.setText1();

                e.consume();
                return;
            }

            else{
                this.tfNom.setEditable(false);
                this.tfPostNom.setEditable(false);
                this.tfPrenom.setDisable(true);
                this.tfDomaine.setDisable(true);

                try {
                    this.createProf();
                    this.prof.insert();
                } catch (DatabaseAccessException dae) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.INSERT, dae.getSource());
                } catch (TriggerException te) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                }

                this.wNom.setVisible(false);
                this.wPostNom.setVisible(false);
                this.wPrenom.setVisible(false);

                this.save.setDisable(true);
                this.cancel.setDisable(true);

                this.owner.close();
            }
        });
    }

    private void cancelButton() {
        this.cancel = new MyButton("Annuler");
        this.cancel.setOnAction(e -> {
            this.tfNom.setText(null);
            this.tfPostNom.setText(null);
            this.tfPrenom.setText(null);
            this.tfDomaine.setText(null);

            this.tfNom.setEditable(true);
            this.tfPostNom.setEditable(true);
            this.tfPrenom.setEditable(true);
            this.tfDomaine.setEditable(true);

            if(this.owner != null) {
                this.owner.close();
            }
        });
    }

    private void LayingOutNodes() {
        HBox buttonsBox = new HBox(this.save, this.cancel);
        buttonsBox.setSpacing(30.0);
        buttonsBox.setAlignment(Pos.CENTER);

        this.getChildren().addAll(this.lTitle, this.lNom, this.lPostNom, this.lPrenom, this.lDomaine,
                this.tfNom,this.tfPostNom,this.tfPrenom, this.tfDomaine, buttonsBox,
                this.wNom, this.wPostNom, this.wPrenom);

        this.setVgap(10);
        this.setHgap(20);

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

        RowConstraints row1 = new RowConstraints();
        row1.setValignment(VPos.CENTER);
        row1.setVgrow(Priority.NEVER);

        RowConstraints row2 = new RowConstraints();
        row2.setValignment(VPos.CENTER);
        row2.setVgrow(Priority.NEVER);

        RowConstraints row3 = new RowConstraints();
        row3.setValignment(VPos.CENTER);
        row3.setVgrow(Priority.NEVER);

        RowConstraints row4 = new RowConstraints();
        row4.setValignment(VPos.CENTER);
        row4.setVgrow(Priority.NEVER);

        RowConstraints row5 = new RowConstraints();
        row5.setValignment(VPos.CENTER);
        row5.setVgrow(Priority.NEVER);

        RowConstraints row6 = new RowConstraints();
        row6.setValignment(VPos.CENTER);
        row6.setVgrow(Priority.NEVER);

        this.getRowConstraints().addAll(row1, row2, row3, row4, row5, row6);

        GridPane.setConstraints(this.lTitle, 0, 0, 2, 1);
        GridPane.setHalignment(this.lTitle, HPos.CENTER);
        GridPane.setMargin(this.lTitle, new Insets(0, 0, 40, 0));

        GridPane.setConstraints(this.lNom, 0, 1);
        GridPane.setConstraints(this.lPostNom, 0, 2);
        GridPane.setConstraints(this.lPrenom, 0, 3);
        GridPane.setConstraints(this.lDomaine, 0, 4);

        GridPane.setConstraints(this.tfNom, 1, 1);
        GridPane.setConstraints(this.tfPostNom, 1, 2);
        GridPane.setConstraints(this.tfPrenom, 1, 3);
        GridPane.setConstraints(this.tfDomaine, 1, 4);


        GridPane.setConstraints(this.wNom, 3, 1);
        GridPane.setConstraints(this.wPostNom, 3, 2);
        GridPane.setConstraints(this.wPrenom, 3, 3);

        GridPane.setConstraints(buttonsBox, 0, 5, 2, 1);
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