package dribblesoft.application.panes.creation;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Classe.Degre;
import dribblesoft.DataRepresntation.DataModel.Option;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.myControls.MyLabel;
import dribblesoft.application.myControls.WarningLabel;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.application.utilities.Fonts;
import dribblesoft.flyWeight.FlyWeight;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.ArrayList;

public class CClasse extends GridPane {
    private final Label lTitle;

    private Label lOption;
    private Label lDegre;
    private Label lNbrCl;

    private ComboBox<Option> cbOption;
    private ComboBox<Degre> cbDegre;
    private ComboBox<Integer> cbNbrCl;

    private WarningLabel wOption;
    private WarningLabel wDegre;

    private Button save;
    private Button cancel;

    private ObjectProperty<Option> option;
    private ObjectProperty<Degre> degre;
    private IntegerProperty nbrCl;

    private boolean dataValidity;
    private boolean isOptionValid;
    private boolean isDegreValid;

    private ArrayList<Classe> listClasses;

    private Stage owner;

    public CClasse() {
        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.setPadding(new Insets(30, 30, 30, 200));

        this.lTitle = new Label("Création des nouvelles classes");
        this.lTitle.setFont(Fonts.getFont(Fonts.MAIN_TITLE));

        createLabel();
        createWarningLabels();
        createOption();
        createDegre();
        createNbrClasses();
        createProperties();
        saveButton();
        cancelButton();
        layingOutNodes();
    }

    private void createProperties() {
        this.option = new SimpleObjectProperty<>();
        this.degre = new SimpleObjectProperty<>();
        this.nbrCl = new SimpleIntegerProperty();

        this.option.bind(cbOption.getSelectionModel().selectedItemProperty());
        this.degre.bind(cbDegre.getSelectionModel().selectedItemProperty());
        this.nbrCl.bind(cbNbrCl.getSelectionModel().selectedItemProperty());
    }

    private void createLabel() {
        this.lOption = new MyLabel("Option");
        this.lDegre = new MyLabel("Degré");
        this.lNbrCl = new MyLabel("Nombre de classes");
    }

    private void createWarningLabels() {
        String text = "                                    ";
        this.wOption = new WarningLabel(text, "Veuillez sélectionner l'option");
        this.wDegre = new WarningLabel(text, "Veuillez sélectionner le degré");
    }

    private void createOption() {
        this.cbOption = new ComboBox<>();

        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.OPTION).getValues()) {
                Option opt = (Option) base;
                cbOption.getItems().add(opt);
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }

        cbOption.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Option item, boolean empty) {
                super.updateItem(item, empty);
                if (!empty && item != null) {
                    setText(item.getNom().getValeur() + " (" + item.getAbreviation().getValeur() + ")");
                } else {
                    setText(null);
                }
            }
        });

        cbOption.setButtonCell(new ListCell<>(){
            @Override
            protected void updateItem(Option item, boolean empty) {
                super.updateItem(item, empty);
                if (!empty && item != null) {
                    setText(item.getNom().getValeur() + " (" + item.getAbreviation().getValeur() + ")");
                } else {
                    setText("Sélectionner une option");
                }
            }
        });

        cbOption.setVisibleRowCount(5);

        cbOption.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            cbDegre.getItems().clear();
            cbDegre.getSelectionModel().select(-1);
            cbDegre.setDisable(false);

            if (newV != null && "EDUCATION DE BASE".equalsIgnoreCase(newV.getNom().getValeur())) {
                cbDegre.getItems().addAll(Degre.SEPTIEME, Degre.HUITIEME);
            } else if (newV != null) {
                cbDegre.getItems().addAll(Degre.PREMIERE, Degre.DEUXIEME, Degre.TROISIEME, Degre.QUATRIEME);
            }
        });
    }

    private void createDegre() {
        this.cbDegre = new ComboBox<>();
        cbDegre.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Degre item, boolean empty) {
                super.updateItem(item, empty);
                if (!empty && item != null) {
                    switch (item) {
                        case SEPTIEME -> setText("7ème");
                        case HUITIEME -> setText("8ème");
                        case PREMIERE -> setText("1ère");
                        case DEUXIEME -> setText("2ème");
                        case TROISIEME -> setText("3ème");
                        case QUATRIEME -> setText("4ème");
                    }
                } else {
                    setText(null);
                }
            }
        });

        cbDegre.setDisable(true);
    }

    private void createNbrClasses() {
        cbNbrCl = new ComboBox<>();
        for (int i = 1; i <= 26; i++) {
            cbNbrCl.getItems().add(i);
        }
        cbNbrCl.setValue(1);
        cbNbrCl.setVisibleRowCount(5);
    }

    private void validateData() {
        isOptionValid = option.get() != null;
        isDegreValid = degre.get() != null;
        dataValidity = isOptionValid && isDegreValid;
    }

    private void createListClasses() {
        listClasses = new ArrayList<>();
        ArrayList<Classe> listProv = new ArrayList<>();
        Option opt = option.get();

        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.CLASSE).getForEach(opt.getClasses())) {
                Classe cl = (Classe) base;
                if (cl.getDegre().getValeur().equals(degre.get())) {
                    listProv.add(cl);
                }
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }

        try {
            char ord = 'A';
            if (!listProv.isEmpty()) {
                if (listProv.size() == 1) {
                    Classe cl = listProv.get(0);
                    cl.setOrdre("A");
                    cl.update();
                    ord = 'B';
                } else {
                    ord = (char) (ord + listProv.size());
                }
            }

            for (int i = 1; i <= nbrCl.get(); i++) {
                Classe classe = new Classe();
                classe.setOption(option.get().getId());
                classe.setDegre(degre.get().chiffre());
                classe.setOrdre(nbrCl.get() == 1 && listProv.isEmpty() ? null : String.valueOf(ord++));
                listClasses.add(classe);
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }

    private void saveButton() {
        save = new MyButton("Enregistrer");
        save.setOnAction(e -> {
            validateData();
            if (!dataValidity) {
                SaveLogicClasse logic = new SaveLogicClasse();
                logic.setOption(isOptionValid);
                logic.setDegre(isDegreValid);
                logic.handleSave();
                logic.getDialog().show();

                if (!isOptionValid) wOption.setText2(); else wOption.setText1();
                if (!isDegreValid) wDegre.setText2(); else wDegre.setText1();

                e.consume();
                return;
            }

            cbOption.setDisable(true);
            cbDegre.setDisable(true);
            cbNbrCl.setDisable(true);

            try {
                createListClasses();
                for (Classe cl : listClasses) cl.insert();
            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.INSERT, dae.getSource());
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
            }

            wOption.setVisible(false);
            wDegre.setVisible(false);
            save.setDisable(true);
            cancel.setDisable(true);
            owner.close();
        });
    }

    private void cancelButton() {
        cancel = new MyButton("Annuler");
        cancel.setOnAction(e -> {
            cbOption.getSelectionModel().select(-1);
            cbDegre.getSelectionModel().select(-1);
            cbNbrCl.getSelectionModel().select(-1);
            cbOption.setDisable(false);
            cbDegre.setDisable(false);
            cbNbrCl.setDisable(false);

            if(owner != null) {
                owner.close();
            }
        });
    }

    private void layingOutNodes() {
        HBox buttonsBox = new HBox(save, cancel);
        buttonsBox.setSpacing(30.0);
        buttonsBox.setAlignment(Pos.CENTER);

        getChildren().addAll(lTitle, lOption, lDegre, lNbrCl, cbOption, cbDegre, cbNbrCl, wOption, wDegre, buttonsBox);

        this.setVgap(10);
        this.setHgap(20);

        ColumnConstraints col0 = new ColumnConstraints();
        col0.setHalignment(HPos.LEFT);
        col0.setHgrow(Priority.NEVER);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setHalignment(HPos.LEFT); // Align cbCycle to left
        col1.setHgrow(Priority.SOMETIMES);

        this.getColumnConstraints().addAll(col0, col1);

        for (int i = 0; i < 4; i++) {
            RowConstraints row = new RowConstraints();
            row.setValignment(VPos.CENTER);
            row.setVgrow(Priority.NEVER);
            this.getRowConstraints().add(row);
        }

        GridPane.setConstraints(this.lTitle, 0, 0, 2, 1);
        GridPane.setHalignment(this.lTitle, HPos.CENTER);
        GridPane.setMargin(this.lTitle, new Insets(0, 0, 40, 0));

        GridPane.setConstraints(lOption, 0, 1);
        GridPane.setConstraints(cbOption, 1, 1);
        GridPane.setConstraints(wOption, 3, 1);
        GridPane.setConstraints(lDegre, 0, 2);
        GridPane.setConstraints(cbDegre, 1, 2);
        GridPane.setConstraints(wDegre, 3, 2);
        GridPane.setConstraints(lNbrCl, 0, 3);
        GridPane.setConstraints(cbNbrCl, 1, 3);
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


