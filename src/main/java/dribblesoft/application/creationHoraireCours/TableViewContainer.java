package dribblesoft.application.creationHoraireCours;

import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.ContrainteClasse;
import dribblesoft.DataRepresntation.DataModel.ContrainteCours;
import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.dialogBoxes.NotOneCourseInTCDialog;
import dribblesoft.application.dialogBoxes.TroncCommnunError;
import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.myControls.MyLabel;
import dribblesoft.flyWeight.FlyWeight;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleListProperty;
import javafx.beans.value.WritableStringValue;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import java.util.HashSet;
import java.util.Objects;

public class TableViewContainer extends VBox {
    private final HBox buttonsBox;
    private final TableView<Cours> table;
    private final Button save;
    private final Button cancel;
    private final HashSet<Integer> listClasses;
    private final HashSet<Cours> listCours;
    private final ContrainteClasse ctrCl;

    public TableViewContainer() {
        ContrainteClasse tempCtr = null;
        try {
            tempCtr = new ContrainteClasse(ContrainteClasse.TypeContrCl.TRONC_COMMUN);
        } catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
        } catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }
        this.ctrCl = tempCtr;
        this.setAlignment(Pos.CENTER);
        this.setSpacing(10.0);
        this.setBackground(Background.EMPTY);

        this.buttonsBox = new HBox();
        this.buttonsBox.setAlignment(Pos.BASELINE_RIGHT);
        this.buttonsBox.setSpacing(15.0);
        this.buttonsBox.setPadding(new Insets(10.0, 20.0, 10.0, 20.0));

        this.listClasses = new HashSet<>();
        this.listCours = new HashSet<>();
        this.save = new MyButton("Enregistrer");
        this.cancel = new MyButton("Supprimer");

        this.table = new TableView<>();
        this.createTableView();

        DropShadow effect = new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15.0, 0.0, 5.0, 5.0);
        this.table.setEffect(effect);
        this.table.setId("cours-table");

        this.createSaveButton();
        this.createCancelButton();

        this.buttonsBox.getChildren().addAll(this.save, this.cancel);
        this.getChildren().addAll(this.table, this.buttonsBox);

        HCTroncCommunDnDManager.configureAsTarget(this);
        this.createBorder();

        this.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/application/cssFiles/my-table-view-style.css")).toExternalForm());
    }

    private void createTableView() {
        this.table.setEditable(false);
        this.table.setSortPolicy(null);
        this.table.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        TableColumn<Cours, String> nom = new TableColumn<>("Cours");
        nom.setCellValueFactory(cellData -> {
            Cours cours = cellData.getValue();
            String nomCours = cours.getNom().getValeur() + " (" + cours.getAbrege().getValeur() + ")";
            ReadOnlyStringWrapper retour = new ReadOnlyStringWrapper();
            ((WritableStringValue) retour).set(nomCours);
            return retour.getReadOnlyProperty();
        });
        nom.setPrefWidth(200.0);
        this.table.getColumns().add(nom);

        TableColumn<Cours, String> classe = new TableColumn<>("Classe");
        classe.setCellValueFactory(cellData -> {
            Cours cours = cellData.getValue();
            ReadOnlyStringWrapper retour = new ReadOnlyStringWrapper();
            try {
                Classe cl = (Classe) FlyWeight.getFlyWeight(2).get(cours.getClasse().getValeur());
                var op = (dribblesoft.DataRepresntation.DataModel.Option) FlyWeight.getFlyWeight(22).get(cl.getOption().getValeur());

                StringBuilder text = new StringBuilder();
                text.append(cl.getDegre().getValeur().chiffre()).append("e ").append(op.getAbreviation().getValeur());

                String ordre = cl.getOrdre().getValeur();
                if (ordre != null && !ordre.isEmpty()) {
                    text.append(" ").append(ordre);
                }

                ((WritableStringValue) retour).set(text.toString());
            } catch (DatabaseAccessException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
            } catch (TriggerException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
            }
            return retour.getReadOnlyProperty();
        });
        this.table.getColumns().add(classe);

        this.table.setMaxHeight(150.0);
        this.table.setPlaceholder(new MyLabel("Glissez les cours ici"));
    }

    private void createBorder() {
        BorderStroke stroke = new BorderStroke(Color.rgb(106, 173, 232), BorderStrokeStyle.SOLID, new CornerRadii(6.0), new BorderWidths(2.0));
        this.setBorder(new Border(new BorderStroke[]{stroke}));
    }

    private void createSaveButton() {
        this.save.addEventFilter(ActionEvent.ACTION, event -> {
            HashSet<Integer> volH = new HashSet<>();
            HashSet<Integer> nbrHC = new HashSet<>();
            for (Cours cours : this.table.getItems()) {
                try {
                    ContrainteCours cc = cours.getContrCours();
                    volH.add(cc.getNbrHeures().getValeur());
                    nbrHC.add(cc.getNbrHeuresCons().getValeur());
                } catch (DatabaseAccessException e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
                } catch (TriggerException e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
                }
            }
            if (volH.size() > 1 || nbrHC.size() > 1) {
                new TroncCommnunError(this.table.getItems()).showAndWait();
                this.cancel.fire();
                event.consume();
            }
        });

        this.save.addEventFilter(ActionEvent.ACTION, event -> {
            if (this.table.getItems().size() < 2) {
                new NotOneCourseInTCDialog().showAndWait();
                event.consume();
            }
        });

        this.save.addEventHandler(ActionEvent.ACTION, event -> {
            String nom = this.table.getItems().get(0).getNom().getValeur();
            String abrege = this.table.getItems().get(0).getAbrege().getValeur();
            try {
                for (Cours cours : this.table.getItems()) {
                    cours.setNom(nom);
                    cours.setAbrege(abrege);
                    cours.update();
                }
            } catch (DatabaseAccessException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.UPDATE, e.getSource());
            } catch (TriggerException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
            }
        });

        this.save.addEventHandler(ActionEvent.ACTION, event -> {
            try {
                for (Cours cours : this.table.getItems()) {
                    this.ctrCl.addCours_Classe(cours.getId(), cours.getClasse().getValeur());
                }
                this.ctrCl.insert();
            } catch (DatabaseAccessException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.INSERT, e.getSource());
            } catch (TriggerException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
            }
        });

        this.save.addEventHandler(ActionEvent.ACTION, event -> {
            HCTroncCommunDnDManager.removeAsTarget(this);
            this.save.setDisable(true);
        });
    }

    private void createCancelButton() {
        this.cancel.disableProperty().bind(new SimpleListProperty<>(this.table.getItems()).emptyProperty());

        this.cancel.addEventHandler(ActionEvent.ACTION, event -> {
            try {
                this.ctrCl.delete();
            } catch (DatabaseAccessException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.DELETE, e.getSource());
            } catch (TriggerException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
            }
        });

        this.cancel.addEventHandler(ActionEvent.ACTION, event -> {
            for (Cours cours : this.listCours) {
                HCTroncCommunDnDManager.removeDataInTarget(cours.getId());
            }
        });
    }

    public HBox getButtonBox() {
        return this.buttonsBox;
    }

    public TableView<Cours> getTable() {
        return this.table;
    }

    public Button getSave() {
        return this.save;
    }

    public Button getCancel() {
        return this.cancel;
    }

    public HashSet<Integer> getListClasses() {
        return this.listClasses;
    }

    public HashSet<Cours> getListCours() {
        return this.listCours;
    }

    public ContrainteClasse getContrainteClasse() {
        return this.ctrCl;
    }
}