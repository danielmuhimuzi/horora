/*
 * Decompiled with CFR 0.152.
 *
 * Could not load the following classes:
 *  javafx.beans.Observable
 *  javafx.beans.binding.Bindings
 *  javafx.beans.property.IntegerProperty
 *  javafx.beans.property.ObjectProperty
 *  javafx.beans.property.ReadOnlyObjectWrapper
 *  javafx.beans.property.ReadOnlyStringWrapper
 *  javafx.beans.property.SimpleIntegerProperty
 *  javafx.beans.property.SimpleObjectProperty
 *  javafx.beans.value.ObservableValue
 *  javafx.beans.value.WritableIntegerValue
 *  javafx.beans.value.WritableObjectValue
 *  javafx.beans.value.WritableStringValue
 *  javafx.geometry.Insets
 *  javafx.geometry.Pos
 *  javafx.scene.Node
 *  javafx.scene.control.Button
 *  javafx.scene.control.Label
 *  javafx.scene.control.SelectionMode
 *  javafx.scene.control.TableColumn
 *  javafx.scene.control.TableColumn$CellDataFeatures
 *  javafx.scene.control.TableView
 *  javafx.scene.layout.Background
 *  javafx.scene.layout.BackgroundFill
 *  javafx.scene.layout.HBox
 *  javafx.scene.layout.VBox
 *  javafx.scene.paint.Color
 *  javafx.scene.paint.Paint
 *  javafx.scene.shape.Rectangle
 *  javafx.util.Callback
 */
package dribblesoft.application.creationHoraireCours;

import dribblesoft.DataRepresntation.DataModel.*;
import dribblesoft.DataRepresntation.Horaire_Cours.Day;
import dribblesoft.DataRepresntation.Horaire_Cours.HoraireProf;
import dribblesoft.DataRepresntation.Horaire_Cours.Hour;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.ErrorDialog;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.myControls.MyLabel;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.application.utilities.Fonts;
import dribblesoft.flyWeight.FlyWeight;
import javafx.beans.binding.Bindings;
import javafx.beans.property.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.Background;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Objects;

public class HCAssChargeHorProfCenter extends VBox {

    private final Prof prof;
    private final IntegerProperty charge;
    private final ObjectProperty<Charge> etat;
    private final ObjectProperty<Color> color;
    private TableView<Cours> table;
    private int nbrHDispo;
    private final HashSet<Integer> listCours;

    public HCAssChargeHorProfCenter(Prof prof) {
        this.setPadding(new Insets(30.0));
        this.setSpacing(25.0);
        this.setAlignment(Pos.CENTER);
        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/application/cssFiles/my-table-view-style.css")).toExternalForm());

        this.prof = prof;
        this.charge = new SimpleIntegerProperty();
        this.etat = new SimpleObjectProperty<>();
        this.color = new SimpleObjectProperty<>();
        this.listCours = new HashSet<>();

        computeNbrHeures();
        createChargeBinding();
        createColorBinding();
        createLProf();
        createTableView();
        createStateBox();
        createLNbrHDispo();

        HCAssChargeHorProf6DnDManager.ConfigureAsTarget(this);
        initialize();
    }

    private void createLProf() {
        String text = prof.getNom().getValeur() + " " + prof.getPostNom().getValeur() + " " + prof.getPrenom().getValeur();
        Label lProf = new Label(text);
        lProf.setFont(Fonts.getFont(4));
        this.getChildren().add(lProf);
    }

    private void computeNbrHeures() {
        try {
            HoraireProf hp = (HoraireProf) FlyWeight.getFlyWeight(5).get(prof.getId());

            if (hp.getKernel() == null) {
                nbrHDispo = Integer.MAX_VALUE;
            } else for (Day day : hp.getKernel().getChildren()) {
                if (day.isDisponible()) {
                    for (Hour hour : day.getChildren()) {
                        if (hour.isDisponible()) {
                            nbrHDispo++;
                        }
                    }
                }
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }

    private void createChargeBinding() {
        etat.bind(Bindings.createObjectBinding(() -> {
            int value = charge.get();
            if (value < 16) return Charge.FAIBLE;
            if (value < 25) return Charge.NORMAL;
            if (value < 31) return Charge.SURCHARGE;
            return Charge.SATURE;
        }, charge));
    }

    private void createColorBinding() {
        color.bind(Bindings.createObjectBinding(() -> {
            int value = charge.get();
            if (value < 16) return Color.GREEN;
            if (value < 25) return Color.YELLOW;
            if (value < 31) return Color.CHOCOLATE;
            return Color.RED;
        }, charge));
    }

    private void createTableView() {
        this.table = new TableView<>();
        this.table.setEditable(false);
        this.table.setSortPolicy(null);
        this.table.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        TableColumn<Cours, String> nom = new TableColumn<>("Cours");
        nom.setCellValueFactory(cellData -> {
            Cours cours = cellData.getValue();
            String nomCours = cours.getNom().getValeur() + " (" + cours.getAbrege().getValeur() + ")";
            return new ReadOnlyStringWrapper(nomCours);
        });

        TableColumn<Cours, String> classes = new TableColumn<>("Classes");
        classes.setCellValueFactory(cellData -> {
            Cours cours = cellData.getValue();
            ArrayList<Classe> listClasses = new ArrayList<>();
            StringBuilder text = new StringBuilder();
            try {
                ContrainteClasse tc = (ContrainteClasse) FlyWeight.getFlyWeight(6).get(cours.getId());
                if (tc == null) {
                    listClasses.add((Classe) FlyWeight.getFlyWeight(2).get(cours.getClasse().getValeur()));
                } else {
                    for (int idCl : tc.getListClasse()) {
                        listClasses.add((Classe) FlyWeight.getFlyWeight(2).get(idCl));
                    }
                }
                int i = 0;
                for (Classe cl : listClasses) {
                    Option op = (Option) FlyWeight.getFlyWeight(22).get(cl.getOption().getValeur());
                    if (i++ > 0) text.append(", ");
                    text.append(cl.getDegre().getValeur().chiffre()).append("e ");
                    text.append(op.getAbreviation().getValeur());
                    String ordre = cl.getOrdre().getValeur();
                    if (ordre != null && !ordre.isEmpty()) {
                        text.append(" ").append(ordre);
                    }
                }
            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
            }
            return new ReadOnlyStringWrapper(text.toString());
        });

        TableColumn<Cours, Button> cancel = new TableColumn<>("Annuler");
        cancel.setPrefWidth(100);
        cancel.setCellValueFactory(cellData -> {
            Cours cours = cellData.getValue();
            MyButton cancelButton = new MyButton("Annuler");
            cancelButton.setOnAction(event -> {
                try {
                    ContrainteClasse tc = (ContrainteClasse) FlyWeight.getFlyWeight(6).get(cours.getId());
                    ContrainteCours cc = cours.getContrCours();
                    if (tc == null) {
                        listCours.remove(cours.getId());
                        HCAssChargeHorProf6DnDManager.removeDataInTarget(cours.getId());
                    } else {
                        for (int idCours : tc.getCoursClasseMap().values()) {
                            listCours.remove(idCours);
                            HCAssChargeHorProf6DnDManager.removeDataInTarget(idCours);
                        }
                    }
                    charge.set(charge.get() - cc.getNbrHeures().getValeur());
                    table.getItems().remove(cours);
                } catch (DatabaseAccessException dae) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
                } catch (TriggerException te) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                }
            });
            return new ReadOnlyObjectWrapper<>(cancelButton);
        });

        TableColumn<Cours, Number> nbrHCol = new TableColumn<>("Volume horaire");
        nbrHCol.setPrefWidth(120);
        nbrHCol.setEditable(true);
        nbrHCol.setCellValueFactory(cellData -> {
            try {
                ContrainteCours cc = cellData.getValue().getContrCours();
                return new SimpleIntegerProperty(cc.getNbrHeures().getValeur());
            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
            }
            return new SimpleIntegerProperty(0);
        });

        this.table.getColumns().addAll(nom, classes, cancel, nbrHCol);
        this.table.setMaxHeight(200.0);
        this.table.setPlaceholder(new MyLabel("Glissez les cours ici"));
        this.getChildren().add(this.table);
    }

    private void createStateBox() {
        VBox stateBox = new VBox();
        stateBox.setAlignment(Pos.CENTER);
        stateBox.setPadding(new Insets(5.0));
        stateBox.setSpacing(10.0);

        Label lState = new MyLabel("État de la charge horaire : ");
        stateBox.getChildren().add(lState);

        HBox monitorBox = new HBox();
        monitorBox.setAlignment(Pos.CENTER);
        monitorBox.setSpacing(40.0);

        Rectangle monitor = new Rectangle(80.0, 30.0);
        monitor.setStroke(Color.GRAY);
        monitor.setStrokeWidth(2.0);
        monitor.setArcHeight(4.0);
        monitor.setArcWidth(4.0);
        monitor.fillProperty().bind(color);

        Label lMonitor = new MyLabel();
        lMonitor.textProperty().bind(Bindings.createStringBinding(
                () -> etat.get() + "\t(" + charge.get() + " heures par semaine)",
                etat, charge));
        lMonitor.textFillProperty().bind(color);

        monitorBox.getChildren().addAll(monitor, lMonitor);
        stateBox.getChildren().add(monitorBox);
        this.getChildren().add(stateBox);
    }

    private void createLNbrHDispo() {
        Label lNbrHDispo = new MyLabel("Nombre d'heures disponibles à l'horaire : " + this.nbrHDispo);

        if (this.nbrHDispo < Integer.MAX_VALUE)
            this.getChildren().add(lNbrHDispo);
    }

    public void addCours(Cours cours) {
        if (listCours.contains(cours.getId())) return;

        try {
            ContrainteClasse tc = (ContrainteClasse) FlyWeight.getFlyWeight(6).get(cours.getId());
            ContrainteCours cc = cours.getContrCours();
            int heuresDispo = nbrHDispo - charge.get();

            if (cc.getNbrHeures().getValeur() > heuresDispo) {
                String message = "Il ne reste que " + heuresDispo + " heures disponibles à l'horaire de l'enseignant, mais vous cherchez à lui assigner un cours ayant un volume horaire de " + cc.getNbrHeures().getValeur() + " heures par semaine.";
                new ErrorDialog(message).showAndWait();
                return;
            }

            if (tc == null) {
                listCours.add(cours.getId());
                cours.setProf(prof.getId());
                HCAssChargeHorProf6DnDManager.addDataInTarget(cours.getId());
            } else {
                for (int idCours : tc.getCoursClasseMap().values()) {
                    Cours coursBis = (Cours) FlyWeight.getFlyWeight(FlyWeight.COURS).get(idCours);
                    listCours.add(idCours);
                    coursBis.setProf(prof.getId());
                    HCAssChargeHorProf6DnDManager.addDataInTarget(idCours);
                }
            }

            this.table.getItems().add(cours);
            charge.set(charge.get() + cc.getNbrHeures().getValeur());
            HCAssChargeHorProf6DnDManager.refresh();

        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }

    private void initialize() {
        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(1).getForEach(prof.getListeCours())) {
                this.addCours((Cours) base);
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }

    public HashSet<Integer> getListCours() {
        return this.listCours;
    }

    public TableView<Cours> getTable() {
        return this.table;
    }

    public Prof getProf() {return this.prof;}

    private enum Charge {
        FAIBLE,
        NORMAL,
        SURCHARGE,
        SATURE
    }
}