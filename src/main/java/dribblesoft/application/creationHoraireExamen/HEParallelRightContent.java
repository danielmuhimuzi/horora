package dribblesoft.application.creationHoraireExamen;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.ContrainteClasse;
import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.flyWeight.FlyWeight;
import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Background;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Objects;

public class HEParallelRightContent extends VBox {
    private Button creer;
    private final HBox buttonBox;
    private final ScrollPane mainPane;
    private final VBox tcBox;
    private final ObservableList<TableViewContainer> parallelList;
    private final ObjectProperty<TableViewContainer> current;
    private final Classe.Degre degre;
    private ReadOnlyBooleanWrapper lastTCSavedProperty = new ReadOnlyBooleanWrapper(true);

    public HEParallelRightContent(Classe.Degre degre) {
        this.degre = degre;
        this.lastTCSavedProperty = new ReadOnlyBooleanWrapper(true);
        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));

        this.buttonBox = new HBox();
        this.mainPane = new ScrollPane();
        this.tcBox = new VBox();
        this.parallelList = FXCollections.observableList(new ArrayList<>());
        this.current = new SimpleObjectProperty<>();

        createBoxes();
        createMainPane();
        createCurrent();
        createTCList();
        System.out.println(">>> Avant initialize");
        initialize();
        System.out.println(">>> Après initialize");

        this.setSpacing(20.0);
        this.setAlignment(Pos.TOP_CENTER);
        this.setPadding(new Insets(20.0));
        this.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/application/cssFiles/my-table-view-style.css")).toExternalForm());
    }

    public ObservableList<TableViewContainer> getParallelList() {
        return FXCollections.unmodifiableObservableList(this.parallelList);
    }

    private void createTCList() {
        this.parallelList.addListener((ListChangeListener<TableViewContainer>) change -> {
            while (change.next()) {
                if (change.wasAdded()) {
                    this.tcBox.getChildren().addAll(change.getAddedSubList());
                    this.tcBox.layout();
                    this.mainPane.applyCss();
                    this.mainPane.layout();
                    this.mainPane.setVvalue(1.0);
                }
                if (change.wasRemoved()) {
                    if(this.current.get() != null && change.getRemoved().contains(this.current.get()))
                        this.current.set(null);

                    this.tcBox.getChildren().removeAll(change.getRemoved());
                }
            }
        });

        this.parallelList.addListener((ListChangeListener<TableViewContainer>) change -> {
            while (change.next()) {
                if ((change.wasAdded() || change.wasRemoved()) && !this.parallelList.isEmpty()) {
                    TableViewContainer last = this.parallelList.get(this.parallelList.size() - 1);
                    this.current.set(last);
                    this.creer.disableProperty().unbind();
                    this.creer.setDisable(false);
                }
            }
        });
    }

    private void createCurrent() {
        this.current.addListener((obs, oldV, newV) -> {
            if(newV != null) {
                this.creer.setDisable(true);
                this.lastTCSavedProperty.set(false);

                newV.getSave().setOnAction(event -> {
                    this.creer.setDisable(false);
                    this.lastTCSavedProperty.set(true);
                });

                newV.getCancel().setOnAction(event -> {
                    this.creer.setDisable(false);
                    this.lastTCSavedProperty.set(true);
                });
            } else {
                this.creer.setDisable(false);
                this.lastTCSavedProperty.set(true);
            }
        });
    }

    private void createMainPane() {
        this.mainPane.setBackground(Background.EMPTY);
        this.mainPane.setFitToWidth(true);
        this.tcBox.setAlignment(Pos.CENTER);
        this.tcBox.setPadding(new Insets(4.0, 10.0, 4.0, 4.0));
        this.tcBox.setSpacing(20.0);
        this.tcBox.setPrefWidth(300.0);
        this.tcBox.setBackground(Background.EMPTY);
        this.mainPane.setContent(this.tcBox);
        this.getChildren().add(this.mainPane);
    }

    private void createBoxes() {
        this.buttonBox.setAlignment(Pos.BASELINE_CENTER);
        this.buttonBox.setPadding(new Insets(0.0, 20.0, 0.0, 0.0));
        this.getChildren().add(this.buttonBox);

        this.creer = new MyButton("Nouveau bloc tronc-commun");
        this.buttonBox.getChildren().add(this.creer);
        this.creer.setOnAction(event -> {
            TableViewContainer container = new TableViewContainer();
            container.getCancel().addEventHandler(ActionEvent.ACTION, e -> this.parallelList.remove(container));
            this.parallelList.add(container);
            Platform.runLater(() -> {
                this.mainPane.layout();
                this.mainPane.setVvalue(1.0);
            });
        });
    }

    private void initialize() {
        try {
            for(BaseDataModel base : new HashSet<BaseDataModel>(FlyWeight.getFlyWeight(FlyWeight.PARALLELE).getValues())) {
                ContrainteClasse ctrCl = (ContrainteClasse) base;

                if(ctrCl != null) {
                    int cl = ctrCl.getListClasse().get(0);
                    Classe cla = (Classe) FlyWeight.getFlyWeight(FlyWeight.CLASSE).get(cl);
                    if(!cla.getDegre().getValeur().equals(this.degre))
                        continue;

                    TableViewContainer container  = new TableViewContainer();
                    boolean flag = true;

                    for(int idCours : ctrCl.getListCours()) {
                        Cours cours = (Cours)FlyWeight.getFlyWeight(FlyWeight.COURS).get(idCours);
                        container.getTable().getItems().add(cours);
                        container.getListCours().add(cours);
                        container.getListClasses().add(cours.getClasse().getValeur());
                        container.getContrainteClasse().setId(ctrCl.getId());

                        if(!HEParallelDnDManager.addDataInTarget(idCours)){
                            flag = false;
                            break;
                        }
                    }

                    if(flag) {
                        container.getSave().setDisable(true);
                        HEParallelDnDManager.removeAsTarget(container);

                        container.getCancel().addEventHandler(ActionEvent.ACTION, e -> {
                            parallelList.remove(container);
                        });

                        parallelList.add(container);
                    }
                }
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }

        this.current.set(null);
    }

    public ReadOnlyBooleanProperty wasLastTCSaved() {
        return this.lastTCSavedProperty.getReadOnlyProperty();
    }

    public ObservableList<TableViewContainer> getTroncCommunListProperty() {
        return FXCollections.unmodifiableObservableList(parallelList);
    }
}