package dribblesoft.application.panes.update;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.myControls.WarningLabel;
import dribblesoft.application.tabulation.ListCoursParClasse;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.flyWeight.FlyWeight;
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

import java.util.ArrayList;
import java.util.List;

public class MCours extends GridPane {
    private final Cours cours;
    private final List<Cours> listCourses = new ArrayList<>();

    private Label lTitle;
    private Label lNom;
    private Label lAbreg;

    private TextField tfNom;
    private TextField tfAbreg;

    private WarningLabel wNom;
    private WarningLabel wAbreg;

    private Button save;
    private Button cancel;

    private boolean dataValidity;
    private boolean isNomValid;
    private boolean isAbregValid;

    private StringProperty pNom;
    private StringProperty pAbreg;

    private Stage owner;
    private final ListCoursParClasse tabCourse;

    public MCours(Cours cours, ListCoursParClasse tabCourse) {
        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.setPadding(new Insets(0, 0, 0, 200));

        this.tabCourse = tabCourse;
        this.cours = cours;
        this.selectCourses();
        createLabels();
        createTextFields();
        createWarningLabels();
        createProperties();
        saveButton();
        cancelButton();
        layoutNodes();
    }

    private void selectCourses() {
        try {
            Classe classe = (Classe) FlyWeight.getFlyWeight(FlyWeight.CLASSE).get(cours.getClasse().getValeur());
            int option = classe.getOption().getValeur();
            Classe.Degre degre = classe.getDegre().getValeur();

            for(BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.CLASSE).getValues()){
                Classe cl = (Classe) base;

                if(cl.getOption().getValeur() == option && cl.getDegre().getValeur() == degre) {
                    for (BaseDataModel baseCours : FlyWeight.getFlyWeight(FlyWeight.COURS).getValues()) {
                        Cours c = (Cours) baseCours;

                        if (c.getClasse().getValeur().equals(cl.getId()) &&
                                c.getNom().getValeur().equals(this.cours.getNom().getValeur()) &&
                                    c.getAbrege().getValeur().equals(this.cours.getAbrege().getValeur())) {
                            listCourses.add(c);
                        }
                    }
                }
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
            return;
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
            return;
        }
    }

    private void createLabels() {
        this.lTitle = new Label("Modification d'un cours");
        this.lNom = new Label("Nom");
        this.lAbreg = new Label("Abréviation");
    }

    private void createTextFields() {
        this.tfNom = new TextField(cours.getNom().getValeur());
        this.tfAbreg = new TextField(cours.getAbrege().getValeur());
    }

    private void createWarningLabels() {
        this.wNom = new WarningLabel("                              ", "Ce champ est obligatoire");
        this.wAbreg = new WarningLabel("                              ", "Ce champ est obligatoire");
    }

    private void createProperties() {
        this.pNom = new SimpleStringProperty();
        this.pAbreg = new SimpleStringProperty();
        this.pNom.bind(this.tfNom.textProperty());
        this.pAbreg.bind(this.tfAbreg.textProperty());
    }

    public void updateTabCourse() {
        this.tabCourse.refresh();
    }

    private void computeDataValidity() {
        this.isNomValid = pNom.get() != null && !pNom.get().isBlank();
        this.isAbregValid = pAbreg.get() != null && !pAbreg.get().isBlank();
        this.dataValidity = isNomValid && isAbregValid;
    }

    private void saveButton() {
        this.save = new MyButton("Enregistrer");
        this.save.setOnAction(e -> {
            computeDataValidity();
            if (!dataValidity) {
                UpdateLogicCours logic = new UpdateLogicCours();
                logic.setNom(isNomValid);
                logic.setAbreg(isAbregValid);
                logic.handleSave();
                logic.getDialog().showAndWait();

                if (!isNomValid) wNom.setText2(); else wNom.setText1();
                if (!isAbregValid) wAbreg.setText2(); else wAbreg.setText1();

                e.consume();
                return;
            }

            tfNom.setEditable(false);
            tfAbreg.setEditable(false);

            for(Cours c : listCourses) {
                c.setNom(pNom.get());
                c.setAbrege(pAbreg.get());

                try {
                    c.update();
                } catch (DatabaseAccessException dae) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.UPDATE, dae.getSource());
                    return;
                } catch (TriggerException te) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                    return;
                }
            }

            save.setDisable(true);
            cancel.setDisable(true);
            this.updateTabCourse();

            this.owner.close();
        });
    }

    private void cancelButton() {
        this.cancel = new MyButton("Annuler");
        this.cancel.setOnAction(e -> {
            tfNom.setText(cours.getNom().getValeur());
            tfAbreg.setText(cours.getAbrege().getValeur());
            tfNom.setEditable(true);
            tfAbreg.setEditable(true);

            if(owner != null) {
                owner.close();
            }
        });
    }

    private void layoutNodes() {
        HBox buttonBox = new HBox(save, cancel);
        buttonBox.setSpacing(30);
        buttonBox.setAlignment(Pos.CENTER);

        getChildren().addAll(lTitle, lNom, tfNom, wNom, lAbreg, tfAbreg, wAbreg, buttonBox);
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

        GridPane.setConstraints(lAbreg, 0, 2);
        GridPane.setConstraints(tfAbreg, 1, 2);
        GridPane.setConstraints(wAbreg, 2, 2);

        GridPane.setConstraints(buttonBox, 0, 3, 2, 1);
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