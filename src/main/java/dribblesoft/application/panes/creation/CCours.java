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

import dribblesoft.DataRepresntation.DataModel.*;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.DatabaseObjects;
import dribblesoft.DatabaseAccess.RootAccess.Query;
import dribblesoft.DatabaseAccess.RootAccess.QueryBuilderDirector;
import dribblesoft.DatabaseAccess.RootAccess.QueryTypes;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.myControls.InfoButton;
import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.myControls.MyLabel;
import dribblesoft.application.myControls.WarningLabel;
import dribblesoft.application.tabulation.ListCoursParClasse;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.application.utilities.Fonts;
import dribblesoft.flyWeight.FlyWeight;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class CCours
        extends GridPane {
    private final Classe classe;
    private Option option;
    private final Map<Integer, Cours> classeAndCourses = new HashMap<>();

    private Label lTitle;
    private Label genInfo;
    private Label horCours;

    private Label lNom;
    private Label lAbreg;
    private Label lNbrHeures;
    private Label lNbrHCons;

    private TextField tfNom;
    private TextField tfAbreg;

    private ComboBox<Integer> cbNbrHeures;
    private ComboBox<Integer> cbNbrHeuresCons;

    private WarningLabel wNom;
    private WarningLabel wAbreg;

    private InfoButton nbrHeuresConsInfo;

    private boolean dataValidity;
    private boolean isNomValid;
    private boolean isAbregValid;

    private StringProperty pNom;
    private StringProperty pAbreg;
    private IntegerProperty pNbrheures;
    private IntegerProperty pNbrheuresCons;

    private Button save;
    private Button cancel;

    private Stage owner;
    ListCoursParClasse tabCours;


    public CCours(Classe classe, ListCoursParClasse tabCours) {
        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.setPadding(new Insets(0, 0, 0, 200));

        this.tabCours = tabCours;

        this.classe = classe;

        try {
            this.option = (Option) FlyWeight.getFlyWeight(FlyWeight.OPTION).get(classe.getOption().getValeur());
            String className = " - " + classe.getDegre().getValeur().chiffre();
            className += option.getAbreviation().getValeur();
            this.lTitle = new Label("Création d'un nouveau cours" + className);

            for(BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.CLASSE).getValues()) {
                Classe cl = (Classe) base;
                if(cl.getOption().getValeur() == option.getId() && cl.getDegre().getValeur().equals(classe.getDegre().getValeur())) {
                    this.classeAndCourses.put(cl.getId(), new Cours());
                }
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }

        this.createTitles();
        this.createLabels();
        this.createWarningLabels();
        this.createTextFields();
        this.createComboBoxes();
        this.createInfoButtons();
        this.createProperties();
        this.saveButton();
        this.cancelButton();
        this.LayingOutNodes();
    }


    private void createTitles() {
        this.lTitle.setFont(Fonts.getFont(Fonts.MAIN_TITLE));

        this.genInfo = new Label("1.   Informations générales");
        this.genInfo.setPadding(new Insets(0, 0, 0, 30));
        this.genInfo.setFont(Fonts.getFont(Fonts.SUBTITLE));

        this.horCours = new Label("2.   Informations relatives à l'horaire");
        this.horCours.setPadding(new Insets(0, 0, 0, 30));
        this.horCours.setFont(Fonts.getFont(Fonts.SUBTITLE));
    }


    private void createLabels() {
        this.lNom = new MyLabel("Nom");
        this.lAbreg = new MyLabel("Abréviation");
        this.lNbrHeures = new MyLabel("Volume horaire");
        this.lNbrHCons = new MyLabel("Nombre d'heures par séance");
    }

    private void createWarningLabels() {
        String text1 = "                                    ";
        String text2 = "Ce champ est obligatoire";

        this.wNom = new WarningLabel(text1, text2);
        this.wAbreg = new WarningLabel(text1, text2);
    }

    private void createTextFields() {
        this.tfNom = new TextField();
        this.tfNom.setPromptText("Résistance des matériaux");

        this.tfAbreg = new TextField();
        this.tfAbreg.setPromptText("RDM");
    }

    private void createComboBoxes() {
        this.cbNbrHeures = new ComboBox<>();
        this.cbNbrHeures.getItems().addAll(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15);
        this.cbNbrHeures.setValue(1);
        this.cbNbrHeures.setVisibleRowCount(5);

        this.cbNbrHeuresCons = new ComboBox<>();
        this.cbNbrHeuresCons.getItems().addAll(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15);
        this.cbNbrHeuresCons.setValue(1);
        this.cbNbrHeuresCons.setVisibleRowCount(5);

        this.cbNbrHeures.setCellFactory(list ->{
            return new ListCell<Integer>() {
                @Override
                public void updateItem(Integer item, boolean empty) {
                    super.updateItem(item, empty);
                    if(!(item == null | empty)) {
                        if(item == 1)
                            this.setText("1 heure par semaine");
                        else this.setText(item + " heures par semaine");
                    }
                }
            };
        });

        this.cbNbrHeuresCons.setCellFactory(list ->{
            return new ListCell<Integer>() {
                @Override
                public void updateItem(Integer item, boolean empty) {
                    super.updateItem(item, empty);
                    if(!(item == null | empty)) {
                        if(item == 1)
                            this.setText("1 heure par séance");
                        else this.setText(item + " heures par séance");
                    }
                }
            };
        });
    }


    private void createInfoButtons() {
        String title = "Nombre d'heures par séance";

        String text = """
                Il y a des cours qui ne peuvent être dispensés en séances d’une heure \
                isolée. Ces cours nécessitent un certain nombre d’heures alignées de manière \
                consécutive pour chaque séance.
                Par exemple, un cours de dessin industriel \
                dans les options techniques se dispense toujours en deux à quatre heures \
                d’affilée pour chaque séance. Pour certaines options, les séances pratiques \
                prennent même une journée entière.
                L'algorithme qui crée l'horaire alignera \
                pour chaque séance le nombre d'heures que vous aurez spécifié.
                Supposons un \
                cours ayant un volume horaire de six heures par semaine avec une spécification \
                de deux heures par séance, alors ce cours apparaitra à l'horaire en trois \
                séances de deux heures consécutives chacune.""";

        this.nbrHeuresConsInfo = new InfoButton(title, text);
    }

    private void createProperties() {
        this.pNom = new SimpleStringProperty();
        this.pNom.bind(this.tfNom.textProperty());

        this.pAbreg = new SimpleStringProperty();
        this.pAbreg.bind(this.tfAbreg.textProperty());

        this.pNbrheures = new SimpleIntegerProperty();
        this.pNbrheures.bind(this.cbNbrHeures.getSelectionModel().selectedItemProperty());

        this.pNbrheuresCons = new SimpleIntegerProperty();
        this.pNbrheuresCons.bind(this.cbNbrHeuresCons.getSelectionModel().selectedItemProperty());
    }


    private void createCours() throws DatabaseAccessException, TriggerException, SQLException {
        for(Map.Entry<Integer, Cours> entry : this.classeAndCourses.entrySet()) {
            Cours cours = entry.getValue();
            cours.setNom(this.pNom.get());
            cours.setAbrege(this.pAbreg.get());
            cours.setClasse(entry.getKey());

            cours.insert();

            Query query = new Query();
            query.setQueryType(QueryTypes.SELECT);
            query.setSelectAll();
            query.setTableName(DatabaseObjects.COURS);
            query.setWhereClause("WHERE NOM = '" + cours.getNom().getValeur().toUpperCase() + "' "
                    + "AND CLASSE = " + entry.getKey());
            QueryBuilderDirector.execute(query);

            ResultSet rs = query.getResultatSet();
            if (rs.next()) {
                cours.setId(rs.getInt("ID"));
                cours.setNom(rs.getString("NOM"));
                cours.setAbrege(rs.getString("ABREVIATION"));
            }

        }

        FlyWeight.getFlyWeight(FlyWeight.COURS).refresh();
    }


    private void createContrainteCours() throws DatabaseAccessException, TriggerException {
        for(Map.Entry<Integer, Cours> entry : this.classeAndCourses.entrySet()) {
            Cours cours = entry.getValue();
            ContrainteCours contrCours = cours.getContrCours();
            contrCours.setCours(cours.getId());
            contrCours.setNbrHeures(this.pNbrheures.get());
            contrCours.setNbrHeuresCons(this.pNbrheuresCons.get());
            contrCours.insert();
        }
    }

    private void createContrainteExamen() throws DatabaseAccessException, TriggerException {
        for(Map.Entry<Integer, Cours> entry : this.classeAndCourses.entrySet()) {
            Cours cours = entry.getValue();
            ContrainteExamen contrEx = cours.getContrEx();
            contrEx.setCours(cours.getId());
            contrEx.insert();
        }
    }

    private void createContrainteParallel() throws TriggerException, DatabaseAccessException {
        if(option.getNom().getValeur().equals("EDUCATION DE BASE")){
            if(this.classeAndCourses.size() > 1) {
                ContrainteClasse ctrCl = new ContrainteClasse(ContrainteClasse.TypeContrCl.PARALLELE);
                for (Map.Entry<Integer, Cours> entry : this.classeAndCourses.entrySet()) {
                    ctrCl.addCours_Classe(entry.getValue().getId(), entry.getKey());
                }

                ctrCl.insert();
            }
        }
    }


    private void updateTabCours() {
        if(this.tabCours != null) {
            tabCours.addRow(this.classeAndCourses.get(this.classe.getId()));
            tabCours.refresh();
        }
    }


    private void computeDataValidity() {
        this.isNomValid = !(this.pNom.get() == null || Objects.equals(this.pNom.get(), ""));
        this.isAbregValid = !(this.pAbreg.get() == null | Objects.equals(this.pAbreg.get(), ""));

        this.dataValidity = this.isNomValid && this.isAbregValid;
    }


    private void saveButton() {
        this.save = new MyButton("Enregistrer");

        this.save.setOnAction(e -> {
            this.computeDataValidity();

            if(!this.dataValidity) {
                SaveLogicCours saveLogic = new SaveLogicCours();
                saveLogic.setNom(this.isNomValid);
                saveLogic.setAbreg(this.isAbregValid);
                saveLogic.handleSave();
                saveLogic.getDialog().showAndWait();

                if(!this.isNomValid)
                    this.wNom.setText2();
                else this.wNom.setText1();

                if(!this.isAbregValid)
                    this.wAbreg.setText2();
                else this.wAbreg.setText1();

                e.consume();
                return;
            }

            else{
                this.tfNom.setEditable(false);
                this.tfAbreg.setEditable(false);
                this.cbNbrHeures.setDisable(true);
                this.cbNbrHeuresCons.setDisable(true);

                try {
                    this.createCours();
                    this.createContrainteCours();
                    this.createContrainteExamen();
                    this.createContrainteParallel();

                    FlyWeight.getFlyWeight(FlyWeight.COURS).refresh();
                } catch (DatabaseAccessException dae) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
                } catch (TriggerException te) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                } catch (SQLException ex) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, ex);
                }

                this.wNom.setVisible(false);
                this.wAbreg.setVisible(false);

                this.save.setDisable(true);
                this.cancel.setDisable(true);

                this.owner.close();
                this.updateTabCours();
            }
        });
    }

    private void cancelButton() {
        this.cancel = new MyButton("Annuler");
        this.cancel.setOnAction(e -> {
            this.tfNom.setText(null);
            this.tfAbreg.setText(null);
            this.cbNbrHeures.getSelectionModel().select(Integer.valueOf(1));
            this.cbNbrHeuresCons.getSelectionModel().select(Integer.valueOf(1));

            if(owner != null) {
                owner.close();
            }
        });
    }

    private void LayingOutNodes() {
        HBox buttonsBox = new HBox(this.save, this.cancel);
        buttonsBox.setSpacing(30.0);
        buttonsBox.setAlignment(Pos.CENTER);

        this.getChildren().addAll(this.lTitle, this.genInfo, this.horCours,
                this.lNom, this.lAbreg, this.lNbrHeures,this.lNbrHCons, this.tfNom, this.tfAbreg,
                this.cbNbrHeures, this.cbNbrHeuresCons, this.wNom, this.wAbreg, buttonsBox, this.nbrHeuresConsInfo);

        this.setVgap(15);
        this.setHgap(30);
        this.setPadding(new Insets(25));

        ColumnConstraints col0 = new ColumnConstraints();
        col0.setHalignment(HPos.LEFT);
        col0.setHgrow(Priority.NEVER);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setHalignment(HPos.LEFT);
        col1.setHgrow(Priority.NEVER);

        ColumnConstraints col2 = new ColumnConstraints();
        col2.setHalignment(HPos.LEFT);
        col2.setHgrow(Priority.SOMETIMES);

        this.getColumnConstraints().addAll(col0, col1, col2);

        GridPane.setConstraints(this.lTitle, 0, 0, 2, 1);
        GridPane.setHalignment(this.lTitle, HPos.CENTER);
        GridPane.setMargin(this.lTitle, new Insets(0, 0, 40, 0));

        GridPane.setConstraints(this.genInfo, 0, 1, 2, 1);
        this.genInfo.setAlignment(Pos.CENTER);
        GridPane.setConstraints(this.lNom, 0, 2);
        GridPane.setConstraints(this.tfNom, 1, 2);
        GridPane.setConstraints(this.lAbreg, 0, 3);
        GridPane.setConstraints(this.tfAbreg, 1, 3);

        GridPane.setConstraints(this.horCours, 0, 4, 2, 1);
        this.horCours.setAlignment(Pos.CENTER);
        GridPane.setConstraints(this.lNbrHeures, 0, 5);
        GridPane.setConstraints(this.cbNbrHeures, 1, 5);
        GridPane.setConstraints(this.lNbrHCons, 0, 6);
        GridPane.setConstraints(this.cbNbrHeuresCons, 1, 6);

        GridPane.setConstraints(this.wNom, 3, 2);
        GridPane.setConstraints(this.wAbreg, 3, 3);

        GridPane.setConstraints(this.nbrHeuresConsInfo, 2, 6);

        GridPane.setConstraints(buttonsBox, 0, 7, 2, 1);
    }

    public Button getSave(){
        return save;
    }

    public List<Cours> getlistCours() {
        return this.classeAndCourses.values().stream().toList();
    }

    public Stage getOwner() {
        return owner;
    }

    public void setOwner(Stage owner) {
        this.owner = owner;
    }
}