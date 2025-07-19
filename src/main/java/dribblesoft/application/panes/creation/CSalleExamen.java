/*
 * Decompiled with CFR 0.152.
 *
 * Could not load the following classes:
 *  javafx.beans.property.IntegerProperty
 *  javafx.beans.property.StringProperty
 *  javafx.scene.control.Button
 *  javafx.scene.control.ComboBox
 *  javafx.scene.control.Label
 *  javafx.scene.control.ListView
 *  javafx.scene.control.ScrollPane
 *  javafx.scene.control.TextField
 *  javafx.scene.layout.GridPane
 *  javafx.scene.layout.HBox
 *  javafx.scene.layout.VBox
 */
package dribblesoft.application.panes.creation;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Option;
import dribblesoft.DataRepresntation.DataModel.SalleExamen;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.dialogBoxes.SaveMessageDialog;
import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.myControls.MyLabel;
import dribblesoft.application.myControls.WarningLabel;
import dribblesoft.application.sallesExamens.SalleGraphic;
import dribblesoft.application.stages.MainStage;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.flyWeight.FlyWeight;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import java.util.Objects;

public class CSalleExamen extends ScrollPane {
    private Label lNom, lAbreviation, lClasse, lNbrPlacesParBanc, lNbrBancsParRangee, lNbrRangees, lNbrSurv;
    private TextField tfNom, tfAbreviation;
    private ListView<Classe> lvClasse;
    private ComboBox<Integer> cbNbrPlacesParBanc, cbNbrBancsParRangee, cbNbrRangees, cbNbrSurv;
    private WarningLabel wNom, wAbreviation;
    private StringProperty nom, abreviation;
    private IntegerProperty classe, nbrPlacesParBanc, nbrBancsParRangee, nbrRangees, nbrSurv;
    private boolean dataValidity, isNomValid, isAbreviationValid;
    private Button save, cancel;
    private SalleExamen salle;
    private GridPane form;
    private VBox rootVBox;
    private SalleGraphic graphicView;

    private boolean saved = false;

    public CSalleExamen() {
        createLabels();
        createListView();
        createComboBoxes();
        createWarningLabels();
        createTextFields();
        createProperties();
        saveButton();
        cancelButton();
        createForm();
        assembleVBox();
    }

    private void createLabels() {
        lNom = new MyLabel("Nom");
        lAbreviation = new MyLabel("Abréviation");
        lClasse = new MyLabel("Classe");
        lNbrPlacesParBanc = new MyLabel("Nombre de places par banc");
        lNbrBancsParRangee = new MyLabel("Nombre de bancs par rangée");
        lNbrRangees = new MyLabel("Nombre de rangées");
        lNbrSurv = new MyLabel("Nombre de surveillants");
    }

    private void createTextFields() {
        tfNom = new TextField();
        tfNom.setPromptText("SALLE 1");
        tfAbreviation = new TextField();
        tfAbreviation.setPromptText("S1");
    }

    private void createWarningLabels() {
        String text1 = "                                    ";
        String text2 = "Ce champ est obligatoire";
        wNom = new WarningLabel(text1, text2);
        wAbreviation = new WarningLabel(text1, text2);
    }

    private void createComboBoxes() {
        cbNbrPlacesParBanc = new ComboBox<>();
        for (int i = 1; i <= 5; i++) cbNbrPlacesParBanc.getItems().add(i);
        cbNbrPlacesParBanc.setValue(2);

        cbNbrBancsParRangee = new ComboBox<>();
        for (int i = 1; i <= 20; i++) cbNbrBancsParRangee.getItems().add(i);
        cbNbrBancsParRangee.setValue(5);

        cbNbrRangees = new ComboBox<>();
        for (int i = 1; i <= 10; i++) cbNbrRangees.getItems().add(i);
        cbNbrRangees.setValue(3);

        cbNbrSurv = new ComboBox<>();
        for (int i = 1; i <= 5; i++) cbNbrSurv.getItems().add(i);
        cbNbrSurv.setValue(1);
    }

    private void createListView() {
        lvClasse = new ListView<>();
        lvClasse.setPrefHeight(100);
        try {
            lvClasse.getItems().add(new Classe());

            for (BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.CLASSE).getValues())
                lvClasse.getItems().add((Classe) base);
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
        lvClasse.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Classe classe, boolean empty) {
                super.updateItem(classe, empty);
                if (classe != null && !empty) {
                    if (classe.getId() != 0) {
                        String text = classe.getDegre().getValeur().chiffre() + "e ";
                        try {
                            text += ((Option) FlyWeight.getFlyWeight(FlyWeight.OPTION).get(classe.getOption().getValeur())).getAbreviation().getValeur();
                        } catch (DatabaseAccessException dae) {
                            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
                        } catch (TriggerException te) {
                            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                        }
                        if (classe.getOrdre().getValeur() != null)
                            text += " " + classe.getOrdre().getValeur();
                        setText(text);
                    } else setText("Sans classe");
                } else setText(null);
            }
        });
        lvClasse.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        lvClasse.getSelectionModel().selectLast();
        lvClasse.setBorder(new Border(new BorderStroke(Color.rgb(106, 173, 232), BorderStrokeStyle.SOLID, CornerRadii.EMPTY, new BorderWidths(3))));
        lvClasse.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/application/cssFiles/my-list-view.css")).toExternalForm());
    }

    private void createProperties() {
        nom = new SimpleStringProperty();
        nom.bind(tfNom.textProperty());
        abreviation = new SimpleStringProperty();
        abreviation.bind(tfAbreviation.textProperty());
        classe = new SimpleIntegerProperty();
        lvClasse.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> classe.set(newV.getId()));
        nbrPlacesParBanc = new SimpleIntegerProperty();
        nbrPlacesParBanc.bind(cbNbrPlacesParBanc.valueProperty());
        nbrBancsParRangee = new SimpleIntegerProperty();
        nbrBancsParRangee.bind(cbNbrBancsParRangee.valueProperty());
        nbrRangees = new SimpleIntegerProperty();
        nbrRangees.bind(cbNbrRangees.valueProperty());
        nbrSurv = new SimpleIntegerProperty();
        nbrSurv.bind(cbNbrSurv.valueProperty());
    }

    private void computeDataValidity() {
        isNomValid = nom.get() != null && !nom.get().isEmpty();
        isAbreviationValid = abreviation.get() != null && !abreviation.get().isEmpty();
        dataValidity = isNomValid && isAbreviationValid;
    }

    private void createSalle() {
        try {
            salle = new SalleExamen();
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
        salle.setNom(nom.get());
        salle.setAbrege(abreviation.get());
        salle.setClasse(classe.get());
        salle.setNbrPlacesParBanc(nbrPlacesParBanc.get());
        salle.setNbrBancsParRangee(nbrBancsParRangee.get());
        salle.setNbrRangees(nbrRangees.get());
        salle.setNbrSurveillants(nbrSurv.get());
    }

    private void saveButton() {
        save = new MyButton("Enregistrer");
        save.setOnAction(e -> {
            computeDataValidity();
            if (!dataValidity) {
                SaveLogicSalle saveLogic = new SaveLogicSalle();
                saveLogic.setNom(isNomValid);
                saveLogic.setAbreviation(isAbreviationValid);
                saveLogic.handleSave();
                saveLogic.getDialog().show();

                wNom.setVisible(!isNomValid);
                wAbreviation.setVisible(!isAbreviationValid);
            } else {
                tfNom.setEditable(false);
                tfAbreviation.setEditable(false);
                lvClasse.setDisable(true);
                cbNbrPlacesParBanc.setDisable(true);
                cbNbrBancsParRangee.setDisable(true);
                cbNbrRangees.setDisable(true);
                cbNbrSurv.setDisable(true);
                try {
                    createSalle();
                    salle.insert();
                    this.saved = true;
                } catch (DatabaseAccessException dae) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.INSERT, dae.getSource());
                } catch (TriggerException te) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                }

                SaveMessageDialog dialog = new SaveMessageDialog(MainStage.getInstance());
                dialog.show();

                wNom.setVisible(false);
                wAbreviation.setVisible(false);
                save.setDisable(true);
                cancel.setDisable(true);
            }
        });
    }

    private void cancelButton() {
        cancel = new MyButton("Annuler");
        cancel.setOnAction(e -> {
            tfNom.setText(null);
            tfAbreviation.setText(null);
            lvClasse.getSelectionModel().selectLast();
            cbNbrPlacesParBanc.setValue(2);
            cbNbrBancsParRangee.setValue(5);
            cbNbrRangees.setValue(3);
            cbNbrSurv.setValue(1);
            tfNom.setEditable(true);
            tfAbreviation.setEditable(true);
            lvClasse.setDisable(false);
            cbNbrPlacesParBanc.setDisable(false);
            cbNbrBancsParRangee.setDisable(false);
            cbNbrRangees.setDisable(false);
            cbNbrSurv.setDisable(false);
        });
    }

    private void createForm() {
        form = new GridPane();
        form.setHgap(20);
        form.setVgap(10);
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setHgrow(Priority.NEVER);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setHgrow(Priority.ALWAYS);
        ColumnConstraints col3 = new ColumnConstraints();
        col3.setHgrow(Priority.SOMETIMES);
        form.getColumnConstraints().addAll(col1, col2, col3);

        Label title = new MyLabel("Création d'une salle d'examen");
        GridPane.setConstraints(title, 0, 0, 2, 1);
        GridPane.setMargin(title, new Insets(0, 0, 40, 0));

        GridPane.setConstraints(lNom, 0, 1);
        GridPane.setConstraints(tfNom, 1, 1);
        GridPane.setConstraints(wNom, 2, 1);
        GridPane.setConstraints(lAbreviation, 0, 2);
        GridPane.setConstraints(tfAbreviation, 1, 2);
        GridPane.setConstraints(wAbreviation, 2, 2);
        GridPane.setConstraints(lClasse, 0, 3);
        GridPane.setConstraints(lvClasse, 1, 3);
        GridPane.setConstraints(lNbrPlacesParBanc, 0, 4);
        GridPane.setConstraints(cbNbrPlacesParBanc, 1, 4);
        GridPane.setConstraints(lNbrBancsParRangee, 0, 5);
        GridPane.setConstraints(cbNbrBancsParRangee, 1, 5);
        GridPane.setConstraints(lNbrRangees, 0, 6);
        GridPane.setConstraints(cbNbrRangees, 1, 6);
        GridPane.setConstraints(lNbrSurv, 0, 7);
        GridPane.setConstraints(cbNbrSurv, 1, 7);
        form.getChildren().addAll(title, lNom, tfNom, wNom, lAbreviation, tfAbreviation, wAbreviation,
                lClasse, lvClasse, lNbrPlacesParBanc, cbNbrPlacesParBanc, lNbrBancsParRangee, cbNbrBancsParRangee,
                lNbrRangees, cbNbrRangees, lNbrSurv, cbNbrSurv);
    }

    private void assembleVBox() {
        rootVBox = new VBox();
        rootVBox.setSpacing(20);
        rootVBox.setPadding(new Insets(30));
        rootVBox.setAlignment(Pos.TOP_LEFT);
        rootVBox.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        DropShadow shadow = new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15.0, 0.0, 5.0, 5.0);
        rootVBox.setEffect(shadow);

        Button toggleGraphicBtn = new MyButton("Voir la représentation graphique");
        VBox toggleBox = new VBox(toggleGraphicBtn);
        toggleBox.setAlignment(Pos.CENTER);
        toggleGraphicBtn.setOnAction(e -> {
            if (graphicView == null) {
                createSalle();
                graphicView = new SalleGraphic(salle);
                rootVBox.getChildren().add(2, graphicView);
            } else {
                rootVBox.getChildren().remove(graphicView);
                graphicView = null;
            }
        });

        HBox buttonBox = new HBox(save, cancel);
        buttonBox.setSpacing(30);
        buttonBox.setAlignment(Pos.CENTER);
        rootVBox.getChildren().addAll(form, toggleBox, buttonBox);
        rootVBox.setPrefHeight(this.getMinViewportHeight());
        this.setContent(rootVBox);
        this.setFitToWidth(true);
    }

    public SalleExamen getSalle() {
        return salle;
    }

    public boolean isSaved() {
        return saved;
    }

    public Button getSave(){
        return save;
    }
}