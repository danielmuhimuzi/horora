package dribblesoft.application.panes.creation;

import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Option;
import dribblesoft.DataRepresntation.Utility.Paire;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.*;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.myControls.MyLabel;
import dribblesoft.application.myControls.WarningLabel;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.application.utilities.Fonts;
import javafx.beans.property.*;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Objects;

public class COption extends GridPane {
    private Label lTitle;
    private Label lNom;
    private Label lAbreg;
    private Label lCycle;
    private Label lClasse;
    private Label lPremiere;
    private Label lDeuxieme;
    private Label lTroisieme;
    private Label lQuatrieme;

    private TextField tfNom;
    private TextField tfAbreg;
    private ComboBox<String> cbCycle;
    private ComboBox<Integer> cbPremiere;
    private ComboBox<Integer> cbDeuxieme;
    private ComboBox<Integer> cbTroisieme;
    private ComboBox<Integer> cbQuatrieme;

    private Button save;
    private Button cancel;

    private WarningLabel wNom;
    private WarningLabel wAbreg;
    private WarningLabel wCycle;

    private TableView<Paire<Label, ComboBox<Integer>>> classes;

    private Option option;
    private final ArrayList<Classe> listClasses;

    private StringProperty nom;
    private StringProperty abreg;
    private StringProperty cycle;
    private IntegerProperty premiere;
    private IntegerProperty deuxieme;
    private IntegerProperty troisieme;
    private IntegerProperty quatrieme;

    private final BooleanProperty dataValidity;
    private boolean isNomValid;
    private boolean isAbregValid;
    private boolean isCycleValid;

    public COption() {
        try {
            this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
            this.setPadding(new Insets(0, 0, 0, 200));
            this.option = new Option();
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }

        this.dataValidity = new SimpleBooleanProperty(false);
        this.listClasses = new ArrayList<>();

        this.createTitle();
        this.createLabels();
        this.createWarningLabels();
        this.createTextFields();
        this.createComboBoxes();
        this.createProperties();
        this.createTableView();
        this.saveButton();
        this.cancelButton();
        this.LayingOutNodes();
    }

    private void createTitle() {
        this.lTitle = new Label("Création d'une nouvelle option");
        this.lTitle.setFont(Fonts.getFont(Fonts.MAIN_TITLE)); // Use your title font
    }

    private void createLabels() {
        this.lNom = new MyLabel("Nom de l'option");
        this.lAbreg = new MyLabel("Abreviation");
        this.lCycle = new MyLabel("Type d'option");
        this.lClasse = new MyLabel("Classes : ");
        this.lPremiere = new MyLabel("1ère");
        this.lDeuxieme = new Label("2ème");
        this.lTroisieme = new MyLabel("3ème");
        this.lQuatrieme = new MyLabel("4ème");
    }

    private void createTextFields() {
        this.tfNom = new TextField();
        this.tfNom.setPromptText("Mécanique générale");

        this.tfAbreg = new TextField();
        this.tfAbreg.setPromptText("MG");
    }

    private void createComboBoxes() {
        this.cbCycle = new ComboBox<>();
        this.cbCycle.getItems().add("Humanités (H)");
        this.cbCycle.getItems().add("Humanités Techniques (HT)");

        this.cbPremiere = new ComboBox<>();
        this.cbPremiere.getItems().addAll(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26);
        this.cbPremiere.setValue(1);
        this.cbPremiere.setVisibleRowCount(5);

        this.cbDeuxieme = new ComboBox<>();
        this.cbDeuxieme.getItems().addAll(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26);
        this.cbDeuxieme.setValue(1);
        this.cbDeuxieme.setVisibleRowCount(5);

        this.cbTroisieme = new ComboBox<>();
        this.cbTroisieme.getItems().addAll(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26);
        this.cbTroisieme.setValue(1);
        this.cbTroisieme.setVisibleRowCount(5);

        this.cbQuatrieme = new ComboBox<>();
        this.cbQuatrieme.getItems().addAll(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26);
        this.cbQuatrieme.setValue(1);
        this.cbQuatrieme.setVisibleRowCount(6);
    }

    private void createWarningLabels() {
        this.wNom = new WarningLabel("                                         ", "Ce champ est obligatoire");
        this.wAbreg = new WarningLabel("                                       ", "Ce champ est obligatoire");
        this.wCycle = new WarningLabel("                                       ", "Veuillez sélectionner le type d'option");
    }

    private void createProperties() {
        this.nom = new SimpleStringProperty();
        this.nom.bind(this.tfNom.textProperty());

        this.abreg = new SimpleStringProperty();
        this.abreg.bind(this.tfAbreg.textProperty());

        this.cycle = new SimpleStringProperty();
        this.cycle.bind(this.cbCycle.getSelectionModel().selectedItemProperty());

        this.premiere = new SimpleIntegerProperty();
        this.premiere.bind(this.cbPremiere.getSelectionModel().selectedItemProperty());

        this.deuxieme = new SimpleIntegerProperty();
        this.deuxieme.bind(this.cbDeuxieme.getSelectionModel().selectedItemProperty());

        this.troisieme = new SimpleIntegerProperty();
        this.troisieme.bind(this.cbTroisieme.getSelectionModel().selectedItemProperty());

        this.quatrieme = new SimpleIntegerProperty();
        this.quatrieme.bind(this.cbQuatrieme.getSelectionModel().selectedItemProperty());
    }

    private void validateData() {
        String vNom = this.nom.get();
        String vAbreg = this.abreg.get();
        String vCycle = this.cycle.get();

        this.isNomValid = vNom != null && !vNom.isEmpty();
        this.isAbregValid = vAbreg != null && !vAbreg.isEmpty();
        this.isCycleValid = vCycle != null && !vCycle.isEmpty();

        this.dataValidity.set(this.isNomValid && this.isAbregValid && this.isCycleValid);
    }

    private void createClasses() {
        int idOption = 0;

        try {
            Query query = new Query();
            query.setTableName(DatabaseObjects.OPTION);
            query.setQueryType(QueryTypes.SELECT);
            query.putData(new Data<Integer>("ID"));
            query.setWhereClause("WHERE NOM = '" + this.nom.get() + "'");

            QueryBuilderDirector.execute(query);

            ResultSet rs = query.getResultatSet();

            if(rs.next())
                idOption = rs.getInt("ID");

            if(this.premiere.get() > 1) {
                char ordre = 'A';
                for(int i = 1; i <= this.premiere.get(); i++) {
                    Classe cl = new Classe();
                    cl.setOption(idOption);
                    cl.setDegre(Classe.Degre.PREMIERE.chiffre());
                    cl.setOrdre("" + ordre);
                    this.listClasses.add(cl);
                    ordre = (char) (ordre + 1);
                }
            } else {
                Classe cl = new Classe();
                cl.setOption(idOption);
                cl.setDegre(Classe.Degre.PREMIERE.chiffre());
                this.listClasses.add(cl);
            }

            if(this.deuxieme.get() > 1) {
                char ordre = 'A';
                for(int i = 1; i <= this.deuxieme.get(); i++) {
                    Classe cl = new Classe();
                    cl.setOption(idOption);
                    cl.setDegre(Classe.Degre.DEUXIEME.chiffre());
                    cl.setOrdre("" + ordre);
                    this.listClasses.add(cl);
                    ordre = (char) (ordre + 1);
                }
            } else {
                Classe cl = new Classe();
                cl.setOption(idOption);
                cl.setDegre(Classe.Degre.DEUXIEME.chiffre());
                this.listClasses.add(cl);
            }

            if(this.troisieme.get() > 1) {
                char ordre = 'A';
                for(int i = 1; i <= this.troisieme.get(); i++) {
                    Classe cl = new Classe();
                    cl.setOption(idOption);
                    cl.setDegre(Classe.Degre.TROISIEME.chiffre());
                    cl.setOrdre("" + ordre);
                    this.listClasses.add(cl);
                    ordre = (char) (ordre + 1);
                }
            } else {
                Classe cl = new Classe();
                cl.setOption(idOption);
                cl.setDegre(Classe.Degre.TROISIEME.chiffre());
                this.listClasses.add(cl);
            }

            if(this.quatrieme.get() > 1) {
                char ordre = 'A';
                for(int i = 1; i <= this.quatrieme.get(); i++) {
                    Classe cl = new Classe();
                    cl.setOption(idOption);
                    cl.setDegre(Classe.Degre.QUATRIEME.chiffre());
                    cl.setOrdre("" + ordre);
                    this.listClasses.add(cl);
                    ordre = (char) (ordre + 1);
                }
            } else {
                Classe cl = new Classe();
                cl.setOption(idOption);
                cl.setDegre(Classe.Degre.QUATRIEME.chiffre());
                this.listClasses.add(cl);
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        } catch (SQLException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
        }
    }

    private void saveButton(){
        this.save = new MyButton("Enregistrer");

        this.save.setOnAction(e -> {
            this.validateData();

            if(!this.dataValidity.get()) {
                SaveLogicOption saveLogic = new SaveLogicOption();
                saveLogic.setNom(this.isNomValid);
                saveLogic.setAbreg(this.isAbregValid);
                saveLogic.setCycle(this.isCycleValid);
                saveLogic.handleSave();
                saveLogic.getDialog().show();

                if(!this.isNomValid)
                    this.wNom.setText2();
                else this.wNom.setText1();

                if(!this.isAbregValid)
                    this.wAbreg.setText2();
                else this.wAbreg.setText1();

                if(!this.isCycleValid)
                    this.wCycle.setText2();
                else this.wCycle.setText1();

                e.consume();
                return;
            }

            else{
                this.tfNom.setEditable(false);
                this.tfAbreg.setEditable(false);
                this.cbCycle.setDisable(true);
                this.cbPremiere.setDisable(true);
                this.cbDeuxieme.setDisable(true);
                this.cbTroisieme.setDisable(true);
                this.cbQuatrieme.setDisable(true);

                try {
                    this.option.setNom(this.nom.get());
                    this.option.setAbreviation(this.abreg.get());
                    this.option.setCycle(this.cycle.get().equals("Humanités (H)") ? "H" : "HT");
                    this.option.insert();

                    this.createClasses();
                    for(Classe cl : this.listClasses) {
                        System.out.println("cl option : " + cl.getOption().getValeur());
                        cl.insert();
                    }
                } catch (DatabaseAccessException dae) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.INSERT, dae.getSource());
                } catch (TriggerException te) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                }

                this.wNom.setVisible(false);
                this.wAbreg.setVisible(false);
                this.wCycle.setVisible(false);

                this.save.setDisable(true);
                this.cancel.setDisable(true);
            }
        });
    }

    private void cancelButton() {
        this.cancel = new MyButton("Annuler");
        this.cancel.setOnAction(e -> {
            this.tfNom.setText(null);
            this.tfAbreg.setText(null);
            this.cbCycle.getSelectionModel().select(-1);
            this.cbPremiere.getSelectionModel().select(-1);
            this.cbDeuxieme.getSelectionModel().select(-1);
            this.cbTroisieme.getSelectionModel().select(-1);
            this.cbQuatrieme.getSelectionModel().select(-1);

            this.tfNom.setEditable(true);
            this.tfAbreg.setEditable(true);
            this.cbCycle.setDisable(false);
            this.cbPremiere.setDisable(false);
            this.cbDeuxieme.setDisable(false);
            this.cbTroisieme.setDisable(false);
            this.cbQuatrieme.setDisable(false);
        });
    }

    @SuppressWarnings("unchecked")
    private void createTableView() {
        this.classes = new TableView<>();
        this.classes.getStylesheets().add(Objects.requireNonNull(this.getClass().getResource("/application/cssFiles/my-table-view-style.css")).toExternalForm());

        this.classes.getItems().addAll(new Paire<>(this.lPremiere, this.cbPremiere),
                new Paire<>(this.lDeuxieme, this.cbDeuxieme), new Paire<>(this.lTroisieme, this.cbTroisieme),
                new Paire<>(this.lQuatrieme, this.cbQuatrieme));

        TableColumn<Paire<Label, ComboBox<Integer>>, String> degre =
                new TableColumn<>("Degré");

        TableColumn<Paire<Label, ComboBox<Integer>>, ComboBox<Integer>> nbrCl =
                new TableColumn<>("Nombre de classes");

        degre.setCellValueFactory(cellData -> {
            Paire<Label, ComboBox<Integer>> paire = cellData.getValue();
            String retour = paire.getFirst().getText();
            return new ReadOnlyStringWrapper(retour);
        });

        nbrCl.setCellValueFactory(cellData -> {
            Paire<Label, ComboBox<Integer>> paire = cellData.getValue();
            ComboBox<Integer> retour = paire.getLast();
            return new SimpleObjectProperty<ComboBox<Integer>>(retour);
        });

        this.classes.getColumns().addAll(degre, nbrCl);

        this.classes.setFixedCellSize(35.0);
        this.classes.setPrefHeight(178.0);
        this.classes.setPrefWidth(200);
    }

    private void LayingOutNodes() {
        HBox buttonsBox = new HBox(this.save, this.cancel);
        buttonsBox.setSpacing(30.0);
        buttonsBox.setAlignment(Pos.CENTER);

        this.getChildren().addAll(this.lTitle, this.lNom, this.lAbreg, this.lCycle, this.lClasse,
                this.tfNom,this.tfAbreg,this.cbCycle, this.classes, buttonsBox,
                this.wNom, this.wAbreg, this.wCycle);

        this.setVgap(10);
        this.setHgap(20);

        ColumnConstraints col0 = new ColumnConstraints();
        col0.setHalignment(HPos.LEFT);
        col0.setHgrow(Priority.NEVER);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setHalignment(HPos.LEFT); // Align cbCycle to left
        col1.setHgrow(Priority.SOMETIMES);

        ColumnConstraints col2 = new ColumnConstraints();
        col2.setHalignment(HPos.LEFT);
        col2.setHgrow(Priority.SOMETIMES);

        this.getColumnConstraints().addAll(col0, col1, col2);

        for (int i = 0; i < 6; i++) {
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

        GridPane.setConstraints(this.lAbreg, 0, 2);
        GridPane.setConstraints(this.tfAbreg, 1, 2);
        GridPane.setConstraints(this.wAbreg, 2, 2);

        GridPane.setConstraints(this.lCycle, 0, 3);
        GridPane.setConstraints(this.cbCycle, 1, 3);
        GridPane.setConstraints(this.wCycle, 2, 3);

        GridPane.setConstraints(this.lClasse, 0, 4);
        GridPane.setConstraints(this.classes, 1, 4, 1, 2);

        GridPane.setConstraints(buttonsBox, 0, 6, 2, 1);
    }

    public Button getSave(){
        return save;
    }
}