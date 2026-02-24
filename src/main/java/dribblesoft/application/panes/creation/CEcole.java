/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.scene.control.Button
 *  javafx.scene.control.ComboBox
 *  javafx.scene.control.Label
 *  javafx.scene.control.TextField
 *  javafx.scene.layout.GridPane
 *  javafx.scene.layout.HBox
 */
package dribblesoft.application.panes.creation;

import dribblesoft.DataRepresntation.general.GeneralInfo;
import dribblesoft.DataRepresntation.general.ProgressionMonitor;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.myControls.MyLabel;
import dribblesoft.application.myControls.WarningLabel;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.application.utilities.Fonts;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.Objects;

public class CEcole
extends GridPane {
    private GeneralInfo ecole;

    private Label title;
    private Label lNomEcole;
    private Label lAnneeScolaire;
    private Label lProvince;
    private Label lVille;
    private Label lCommune;
    private Label lAdresse;
    private Label lMail;
    private Label lWebsite;
    private Label lTele;

    private TextField tfNomEcole;
    private ComboBox<String> cbAnneeScolaire;
    private ComboBox<String> cbProvince;
    private TextField tfVille;
    private TextField tfCommune;
    private TextField tfAdresse;
    private TextField tfMail;
    private TextField tfWebsite;
    private TextField tfTele;

    private Button save;
    private Button cancel;
    private HBox buttonBox;

    private WarningLabel wNomEcole;
    private WarningLabel wAnneeScolaire;
    private WarningLabel wProvince;
    private WarningLabel wVille;

    private boolean isNomEcoleValid;
    private boolean isAnneeScolaireValid;
    private boolean isProvinceValid;
    private boolean isVilleValid;
    private boolean saveStateProperty;

    private Stage owner;

    public CEcole() {
        super();

        try {
            this.ecole = GeneralInfo.get();
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }

        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.setPadding(new Insets(0, 0, 0, 200));

        this.createTitle();
        this.createLabels();
        this.createWarnigLabels();
        this.nomEcole();
        this.anneeScolaire();
        this.province();
        this.ville();
        this.commune();
        this.adresse();
        this.mail();
        this.siteweb();
        this.telephone();
        this.saveButton();
        this.cancelButton();
        this.buttonBox();
        this.layingoutNodes();
    }

    private void createTitle() {
        this.title = new Label("Enregistrement de l'école");
        this.title.setFont(Fonts.getFont(Fonts.MAIN_TITLE));
        this.title.setAlignment(Pos.CENTER);
    }

    private void createLabels() {
        this.lNomEcole = new MyLabel("Nom de l'école");
        this.lAnneeScolaire = new MyLabel("Année scolaire");
        this.lProvince = new MyLabel("Province");
        this.lVille = new MyLabel("Ville");
        this.lCommune = new MyLabel("Commune");
        this.lAdresse = new MyLabel("Adresse (Q/Av)");
        this.lMail = new MyLabel("E-Mail");
        this.lTele = new MyLabel("Téléphone");
        this.lWebsite = new MyLabel("Site web");
    }

    private void createWarnigLabels() {
        String text1 = "                               ";
        String text2 = "Ce champ est obligatoire ";

        this.wNomEcole = new WarningLabel(text1, text2);

        this.wAnneeScolaire = new WarningLabel(text1, "Veuillez sélectionner l'année");

        this.wProvince = new WarningLabel(text1, "Veuille sélectionner la province");

        this.wVille = new WarningLabel(text1, text2);
    }

    private void nomEcole() {
        this.tfNomEcole = new TextField();
        this.tfNomEcole.setPromptText("COMPLEXE SCOLAIRE XXXXXXXXXXXXXX");

        this.tfNomEcole.textProperty().addListener((obs, oldV, newV) -> {
            ecole.setNom(newV);
        });
    }

    private void anneeScolaire() {
        this.cbAnneeScolaire = new ComboBox<>();
        this.cbAnneeScolaire.getItems().add("2023-2024");
        this.cbAnneeScolaire.getItems().add("2024-2025");
        this.cbAnneeScolaire.getItems().add("2025-2026");
        this.cbAnneeScolaire.getItems().add("2026-2027");
        this.cbAnneeScolaire.getItems().add("2027-2028");
        this.cbAnneeScolaire.getItems().add("2028-2029");
        this.cbAnneeScolaire.getItems().add("2029-2030");
        this.cbAnneeScolaire.getItems().add("2030-2031");
        this.cbAnneeScolaire.getItems().add("2031-2032");
        this.cbAnneeScolaire.getItems().add("2032-2033");
        this.cbAnneeScolaire.getItems().add("2033-2034");
        this.cbAnneeScolaire.getItems().add("2034-2035");
        this.cbAnneeScolaire.getItems().add("2035-2036");
        this.cbAnneeScolaire.getItems().add("2036-2037");
        this.cbAnneeScolaire.getItems().add("2037-2038");
        this.cbAnneeScolaire.getItems().add("2038-2039");
        this.cbAnneeScolaire.getItems().add("2039-2040");
        this.cbAnneeScolaire.getItems().add("2040-2041");
        this.cbAnneeScolaire.getItems().add("2041-2042");
        this.cbAnneeScolaire.getItems().add("2042-2043");
        this.cbAnneeScolaire.getItems().add("2043-2044");

        SingleSelectionModel<String> sm = this.cbAnneeScolaire.getSelectionModel();
        sm.selectedItemProperty().addListener((prop, oldV, newV) -> {
            this.ecole.setAnneeScolaire(newV);
        });

        this.cbAnneeScolaire.setVisibleRowCount(5);
    }

    private void province() {
        this.cbProvince = new ComboBox<>();
        cbProvince.getItems().add("KINSHASA");
        cbProvince.getItems().add("HAUT-KATANGA");
        cbProvince.getItems().add("LUALABA");
        cbProvince.getItems().add("NORD-KIVU");
        cbProvince.getItems().add("SUD-KIVU");
        cbProvince.getItems().add("TANGANYIKA");
        cbProvince.getItems().add("ITURI");
        cbProvince.getItems().add("MANIEMA");
        cbProvince.getItems().add("TSHOPO");
        cbProvince.getItems().add("EQUATEUR");
        cbProvince.getItems().add("SUD-UBANGI");
        cbProvince.getItems().add("NORD-UBANGI");
        cbProvince.getItems().add("MONGALA");
        cbProvince.getItems().add("BAS-UELE");
        cbProvince.getItems().add("HAUT-UELE");
        cbProvince.getItems().add("KONGO-CENTRAL");
        cbProvince.getItems().add("MAI-NDOMBE");
        cbProvince.getItems().add("KWILU");
        cbProvince.getItems().add("KWANGO");
        cbProvince.getItems().add("TSHUAPA");
        cbProvince.getItems().add("SANKURU");
        cbProvince.getItems().add("KASA ");
        cbProvince.getItems().add("KASA  ORIENTAL");
        cbProvince.getItems().add("KASA  CENTRAL");
        cbProvince.getItems().add("LOMAMI");
        cbProvince.getItems().add("HAUT-LOMAMI");

        SingleSelectionModel<String> sm = this.cbProvince.getSelectionModel();
        sm.selectedItemProperty().addListener((prop, oldV, newV) -> {
            this.ecole.setProvince(newV);
        });

        this.cbProvince.setVisibleRowCount(5);
    }

    private void ville() {
        this.tfVille = new TextField();
        this.tfVille.setPromptText("VILLE");

        tfVille.textProperty().addListener((obs, oldV, newV) -> {
            ecole.setVille(newV);
        });
    }

    private void commune() {
        this.tfCommune = new TextField();
        this.tfCommune.setPromptText("COMMUNE");

        tfCommune.textProperty().addListener((obs, oldV, newV) -> {
            ecole.setAgreement(newV);
        });
    }

    private void adresse() {
        this.tfAdresse = new TextField();
        this.tfAdresse.setPromptText("QUARTIER/AVENUE/No");

        tfAdresse.textProperty().addListener((obs, oldV, newV) -> {
            ecole.setAdresse(newV);
        });
    }

    private void mail() {
        this.tfMail = new TextField();
        this.tfMail.setPromptText("complexescolairexxxxx@yyy.com");

        tfMail.textProperty().addListener((obs, oldV, newV) -> {
            ecole.setE_mail(newV);
        });
    }

    private void siteweb() {
        this.tfWebsite = new TextField();
        this.tfWebsite.setPromptText("complexescolairexxxxx.com");

        tfWebsite.textProperty().addListener((obs, oldV, newV) -> {
            ecole.setWebSite(newV);
        });
    }

    private void telephone() {
        this.tfTele = new TextField();
        this.tfTele.setPromptText("+243 ___ ___ ___");

        tfTele.textProperty().addListener((obs, oldV, newV) -> {
            ecole.setTele(newV);
        });
    }

    private void saveButton() {
        this.save = new MyButton("Enregistrer");

        this.save.setOnAction(e -> {
            this.computeSaveStatus();

            if(!this.saveStateProperty) {
                SaveLogic saveLogic = new SaveLogic();
                saveLogic.setNomEcole(this.isNomEcoleValid);
                saveLogic.setAnneeScolaire(this.isAnneeScolaireValid);
                saveLogic.setProvince(this.isProvinceValid);
                saveLogic.setVille(this.isVilleValid);
                saveLogic.handleSave();
                saveLogic.getDialog().showAndWait();

                if(!this.isNomEcoleValid)
                    this.wNomEcole.setText2();
                else this.wNomEcole.setText1();

                if(!this.isAnneeScolaireValid)
                    this.wAnneeScolaire.setText2();
                else this.wAnneeScolaire.setText1();

                if(!this.isProvinceValid)
                    this.wProvince.setText2();
                else this.wProvince.setText1();

                if(!this.isVilleValid)
                    this.wVille.setText2();
                else this.wVille.setText1();

                e.consume();
                return;
            }

            else{
                this.tfNomEcole.setEditable(false);
                this.cbAnneeScolaire.setDisable(true);
                this.cbProvince.setDisable(true);
                this.tfVille.setEditable(false);
                this.tfCommune.setEditable(false);
                this.tfAdresse.setEditable(false);
                this.tfMail.setEditable(false);
                this.tfWebsite.setEditable(false);
                this.tfTele.setEditable(false);

                try {
                    ecole.update();
                    ProgressionMonitor.get().setEcole(true);
                    ProgressionMonitor.get().update();
                } catch (DatabaseAccessException dae) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.INSERT, dae.getSource());
                } catch (TriggerException te) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                }

                this.wNomEcole.setVisible(false);
                this.wAnneeScolaire.setVisible(false);
                this.wProvince.setVisible(false);
                this.wVille.setVisible(false);

                this.save.setDisable(true);
                this.cancel.setDisable(true);
                this.owner.close();
            }
        });
    }

    private void cancelButton() {
        this.cancel = new MyButton("Annuler");
        this.cancel.setOnAction(e -> {
            this.tfNomEcole.setText(null);
            this.cbAnneeScolaire.getSelectionModel().select(-1);
            this.cbProvince.getSelectionModel().select(-1);
            this.tfVille.setText(null);
            this.tfCommune.setText(null);
            this.tfAdresse.setText(null);
            this.tfMail.setText(null);
            this.tfWebsite.setText(null);
            this.tfTele.setText(null);

            this.tfNomEcole.setEditable(true);
            this.cbAnneeScolaire.setDisable(false);
            this.cbProvince.setDisable(false);
            this.tfVille.setEditable(true);
            this.tfCommune.setEditable(true);
            this.tfAdresse.setEditable(true);
            this.tfMail.setEditable(true);
            this.tfWebsite.setEditable(true);
            this.tfTele.setEditable(true);

            if(owner != null) {
                owner.close();
            }
        });
    }

    private void buttonBox() {
        this.buttonBox = new HBox();
        this.buttonBox.getChildren().addAll(cancel, save);
        this.buttonBox.setAlignment(Pos.BASELINE_CENTER);
        this.buttonBox.setSpacing(50);
    }

    private void computeSaveStatus() {
        this.validateData();

        this.saveStateProperty = this.isNomEcoleValid & this.isAnneeScolaireValid &
                this.isProvinceValid & this.isVilleValid;
    }

    private void layingoutNodes() {
        ScrollPane spAnneeScolaire = new ScrollPane(this.cbAnneeScolaire);
        spAnneeScolaire.setPrefHeight(30);
        spAnneeScolaire.setMaxHeight(30);
        spAnneeScolaire.setMinHeight(30);
        this.getChildren().addAll(this.title, this.lNomEcole, this.lAnneeScolaire, this.lProvince,
                this.lVille, this.lCommune, this.lAdresse, this.lMail, this.lWebsite,
                this.lTele, this.tfNomEcole, this.cbAnneeScolaire, this.cbProvince, this.tfVille,
                this.tfCommune, this.tfAdresse, this.tfMail, this.tfWebsite, this.tfTele
                , this.wNomEcole, this.wAnneeScolaire, this.wProvince, this.wVille, this.buttonBox);

        this.setVgap(10);
        this.setHgap(20);

        ColumnConstraints col0 = new ColumnConstraints();
        col0.setHalignment(HPos.LEFT);
        col0.setHgrow(Priority.NEVER);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setHalignment(HPos.CENTER);
        col1.setHgrow(Priority.NEVER);

        ColumnConstraints col2 = new ColumnConstraints();
        col2.setHalignment(HPos.CENTER);
        col2.setHgrow(Priority.SOMETIMES);

        this.getColumnConstraints().addAll(col0, col1, col2);

        GridPane.setConstraints(this.title, 0, 0, 2, 1);
        GridPane.setHalignment(this.title, HPos.CENTER);
        GridPane.setMargin(this.title, new Insets(0, 0, 40, 0));

        GridPane.setConstraints(lNomEcole, 0, 1);
        GridPane.setConstraints(tfNomEcole, 1, 1);
        GridPane.setConstraints(wNomEcole, 2, 1);
        GridPane.setConstraints(lAnneeScolaire, 0, 2);
        GridPane.setConstraints(cbAnneeScolaire, 1, 2);
        GridPane.setConstraints(wAnneeScolaire, 2, 2);
        GridPane.setConstraints(lProvince, 0, 3);
        GridPane.setConstraints(cbProvince, 1, 3);
        GridPane.setConstraints(wProvince, 2, 3);
        GridPane.setConstraints(lVille, 0, 4);
        GridPane.setConstraints(tfVille, 1, 4);
        GridPane.setConstraints(wVille, 2, 4);
        GridPane.setConstraints(lCommune, 0, 5);
        GridPane.setConstraints(tfCommune, 1, 5);
        GridPane.setConstraints(lAdresse, 0, 6);
        GridPane.setConstraints(tfAdresse, 1, 6);
        GridPane.setConstraints(lMail, 0, 7);
        GridPane.setConstraints(tfMail, 1, 7);
        GridPane.setConstraints(lWebsite, 0, 8);
        GridPane.setConstraints(tfWebsite, 1, 8);
        GridPane.setConstraints(lTele, 0, 9);
        GridPane.setConstraints(tfTele, 1, 9);
        GridPane.setConstraints(buttonBox, 0, 10, 2, 1);
    }

    private void validateData(){
        this.isNomEcoleValid = this.tfNomEcole.getText() != null && !Objects.equals(this.tfNomEcole.getText(), "");

        this.isAnneeScolaireValid = this.cbAnneeScolaire.getSelectionModel().getSelectedItem() != null;

        this.isProvinceValid = this.cbProvince.getSelectionModel().getSelectedItem() != null;

        this.isVilleValid = this.tfVille.getText() != null && !Objects.equals(this.tfVille.getText(), "");
    }

    public Button getSave(){
        return save;
    }

    public void setOwner(Stage owner) {
        this.owner = owner;
    }
}
