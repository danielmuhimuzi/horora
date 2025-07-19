package dribblesoft.application.panes.creation;

import dribblesoft.DataRepresntation.DataModel.Surveillant;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.dialogBoxes.HororaErrorAlert.HororaErrorType;
import dribblesoft.application.dialogBoxes.SaveMessageDialog;
import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.myControls.MyLabel;
import dribblesoft.application.myControls.WarningLabel;
import dribblesoft.application.stages.MainStage;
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

public class CSurveillantNew extends GridPane {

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

    private StringProperty nom;
    private StringProperty postNom;
    private StringProperty prenom;

    private boolean dataValidity;
    private boolean isNomValid;
    private boolean isPostNomValid;
    private boolean isPrenomValid;

    private Button save;
    private Button cancel;

    private Surveillant surv;

    public CSurveillantNew() {
        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.setPadding(new Insets(0, 0, 0, 200));

        createTitle();
        createLabels();
        createTextFields();
        createWarningLabels();
        createProperties();
        saveButton();
        cancelButton();
        layingOutNodes();
    }

    private void createTitle() {
        this.lTitle = new MyLabel("Création d’un surveillant");
        this.lTitle.setFont(Fonts.getFont(Fonts.MAIN_TITLE));
    }

    private void createLabels() {
        this.lNom = new MyLabel("Nom");
        this.lPostNom = new MyLabel("Post-nom");
        this.lPrenom = new MyLabel("Prénom");
    }

    private void createTextFields() {
        this.tfNom = new TextField();
        this.tfPostNom = new TextField();
        this.tfPrenom = new TextField();
    }

    private void createWarningLabels() {
        this.wNom = new WarningLabel(" ", "Veuillez saisir le nom.");
        this.wPostNom = new WarningLabel(" ", "Veuillez saisir le post-nom.");
        this.wPrenom = new WarningLabel(" ", "Veuillez saisir le prénom.");
    }

    private void createProperties() {
        this.nom = new SimpleStringProperty();
        this.postNom = new SimpleStringProperty();
        this.prenom = new SimpleStringProperty();

        nom.bind(tfNom.textProperty());
        postNom.bind(tfPostNom.textProperty());
        prenom.bind(tfPrenom.textProperty());
    }

    private void computeDataValidity() {
        isNomValid = nom.get() != null && !nom.get().isBlank();
        isPostNomValid = postNom.get() != null && !postNom.get().isBlank();
        isPrenomValid = prenom.get() != null && !prenom.get().isBlank();

        dataValidity = isNomValid && isPostNomValid && isPrenomValid;
    }

    private void createSurveillant() throws TriggerException, DatabaseAccessException {
        surv = new Surveillant();
        surv.setNom(nom.get().trim());
        surv.setPostNom(postNom.get().trim());
        surv.setPrenom(prenom.get().trim());
    }

    private void saveButton() {
        this.save = new MyButton("Enregistrer");
        this.save.setOnAction(e -> {
            computeDataValidity();
            if (!dataValidity) {
                SaveLogicSurveillant saveLogic = new SaveLogicSurveillant();
                saveLogic.setNom(isNomValid);
                saveLogic.setPostNom(isPostNomValid);
                saveLogic.setPrenom(isPrenomValid);
                saveLogic.handleSave();
                saveLogic.getDialog().show();

                if (!isNomValid) wNom.setText2(); else wNom.setText1();
                if (!isPostNomValid) wPostNom.setText2(); else wPostNom.setText1();
                if (!isPrenomValid) wPrenom.setText2(); else wPrenom.setText1();
                return;
            }

            try {
                createSurveillant();
                surv.insert();
                save.setDisable(true);
                cancel.setDisable(true);
                wNom.setVisible(false);
                wPostNom.setVisible(false);
                wPrenom.setVisible(false);

                SaveMessageDialog dialog = new SaveMessageDialog(MainStage.getInstance());
                dialog.show();
            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorType.INSERT, dae.getSource());
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorType.TRIGGER, te);
            }
        });
    }

    private void cancelButton() {
        this.cancel = new MyButton("Annuler");
        this.cancel.setOnAction(e -> {
            tfNom.clear();
            tfPostNom.clear();
            tfPrenom.clear();

            wNom.setVisible(false);
            wPostNom.setVisible(false);
            wPrenom.setVisible(false);
        });
    }

    private void layingOutNodes() {
        setHgap(15);
        setVgap(10);
        setAlignment(Pos.CENTER);

        getChildren().addAll(
                lTitle, lNom, tfNom, wNom,
                lPostNom, tfPostNom, wPostNom,
                lPrenom, tfPrenom, wPrenom,
                save, cancel
        );

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setHgrow(Priority.NEVER);
        col1.setHalignment(HPos.LEFT);

        ColumnConstraints col2 = new ColumnConstraints();
        col2.setHgrow(Priority.ALWAYS);
        col2.setHalignment(HPos.LEFT);

        ColumnConstraints col3 = new ColumnConstraints();
        col3.setHgrow(Priority.SOMETIMES);
        col3.setHalignment(HPos.CENTER);

        getColumnConstraints().addAll(col1, col2, col3);

        RowConstraints row = new RowConstraints();
        row.setVgrow(Priority.NEVER);
        row.setValignment(VPos.CENTER);
        for (int i = 0; i < 5; i++) {
            getRowConstraints().add(new RowConstraints());
        }

        GridPane.setConstraints(lTitle, 0, 0, 2, 1);
        GridPane.setMargin(lTitle, new Insets(0, 0, 40, 0) );
        GridPane.setConstraints(lNom, 0, 1);
        GridPane.setConstraints(tfNom, 1, 1);
        GridPane.setConstraints(wNom, 2, 1);

        GridPane.setConstraints(lPostNom, 0, 2);
        GridPane.setConstraints(tfPostNom, 1, 2);
        GridPane.setConstraints(wPostNom, 2, 2);

        GridPane.setConstraints(lPrenom, 0, 3);
        GridPane.setConstraints(tfPrenom, 1, 3);
        GridPane.setConstraints(wPrenom, 2, 3);

        GridPane.setConstraints(save, 0, 4);
        GridPane.setConstraints(cancel, 1, 4);
    }

    public Surveillant getSurveillant() {
        return surv;
    }

    public Button getSaveButton() {
        return save;
    }

    public Button getCancelButton() {
        return cancel;
    }

    public Button getSave(){
        return save;
    }
}