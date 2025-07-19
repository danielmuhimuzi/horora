package dribblesoft.application.creationHoraireExamen;

import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.ContrainteClasse;
import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.dialogBoxes.NotOneCourseInPRDialog;
import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.myControls.MyLabel;
import dribblesoft.flyWeight.FlyWeight;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleListProperty;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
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
        try {
            this.ctrCl = new ContrainteClasse(ContrainteClasse.TypeContrCl.PARALLELE);
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
            throw new RuntimeException(dae);
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
            throw new RuntimeException(te);
        }

        this.setAlignment(Pos.CENTER);
        this.setSpacing(10);
        this.setBackground(Background.EMPTY);

        this.buttonsBox = new HBox();
        this.buttonsBox.setAlignment(Pos.BASELINE_RIGHT);
        this.buttonsBox.setSpacing(15);
        this.buttonsBox.setPadding(new Insets(10, 20, 10, 20));

        this.listClasses = new HashSet<>();
        this.listCours = new HashSet<>();

        this.save = new MyButton("Enregistrer");
        this.cancel = new MyButton("Supprimer");

        this.table = new TableView<>();
        createTableView();

        DropShadow effect = new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15, 0, 5, 5);
        this.table.setEffect(effect);
        this.table.setId("cours-table");

        createSaveButton();
        createCancelButton();

        this.buttonsBox.getChildren().addAll(this.save, this.cancel);
        this.getChildren().addAll(this.table, this.buttonsBox);

        HEParallelDnDManager.configureAsTarget(this);
        createBorder();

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
            return new ReadOnlyStringWrapper(nomCours).getReadOnlyProperty();
        });
        nom.setPrefWidth(200);
        this.table.getColumns().add(nom);

        TableColumn<Cours, String> classe = new TableColumn<>("Classe");
        classe.setCellValueFactory(cellData -> {
            Cours cours = cellData.getValue();
            try {
                Classe cl = (Classe) FlyWeight.getFlyWeight(2).get(cours.getClasse().getValeur());
                dribblesoft.DataRepresntation.DataModel.Option op =
                        (dribblesoft.DataRepresntation.DataModel.Option) FlyWeight.getFlyWeight(22).get(cl.getOption().getValeur());

                StringBuilder text = new StringBuilder();
                text.append(cl.getDegre().getValeur().chiffre()).append("e ");
                text.append(op.getAbreviation().getValeur());

                String ordre = cl.getOrdre().getValeur();
                if (ordre != null && !ordre.isEmpty()) {
                    text.append(" ").append(ordre);
                }

                return new ReadOnlyStringWrapper(text.toString()).getReadOnlyProperty();

            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
            }
            return new ReadOnlyStringWrapper("Erreur").getReadOnlyProperty();
        });
        this.table.getColumns().add(classe);

        this.table.setMaxHeight(150);
        this.table.setPlaceholder(new MyLabel("Glissez les cours ici"));
    }

    private void createBorder() {
        BorderStroke stroke = new BorderStroke(
                Color.rgb(106, 173, 232),
                BorderStrokeStyle.SOLID,
                new CornerRadii(6),
                new BorderWidths(2),
                new Insets(0)
        );
        this.setBorder(new Border(stroke));
    }

    private void createSaveButton() {
        this.save.addEventFilter(ActionEvent.ACTION, event -> {
            if (this.table.getItems().size() < 2) {
                new NotOneCourseInPRDialog().showAndWait();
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
            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.UPDATE, dae.getSource());
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
            }
        });

        this.save.addEventHandler(ActionEvent.ACTION, event -> {
            try {
                for (Cours cours : this.table.getItems()) {
                    this.ctrCl.addCours_Classe(cours.getId(), cours.getClasse().getValeur());
                }
                this.ctrCl.insert();
            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.INSERT, dae.getSource());
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
            }
        });

        this.save.addEventHandler(ActionEvent.ACTION, event -> {
            HEParallelDnDManager.removeAsTarget(this);
            this.save.setDisable(true);
        });
    }

    private void createCancelButton() {
        SimpleListProperty<Cours> slp = new SimpleListProperty<>(this.table.getItems());
        this.cancel.disableProperty().bind(slp.emptyProperty());

        this.cancel.addEventHandler(ActionEvent.ACTION, event -> {
            try {
                this.ctrCl.delete();
            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.DELETE, dae.getSource());
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
            }
        });

        this.cancel.addEventHandler(ActionEvent.ACTION, event -> {
            for (Cours cours : this.listCours) {
                HEParallelDnDManager.removeDataInTarget(cours.getId());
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