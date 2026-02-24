package dribblesoft.application.panes;

import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Option;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.myControls.MyLabel;
import dribblesoft.application.panes.creation.COption;
import dribblesoft.application.panes.update.MOption;
import dribblesoft.application.stages.MainStage;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.application.utilities.Fonts;
import dribblesoft.flyWeight.FlyWeight;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.Background;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.List;
import java.util.Objects;

public class OptionPane extends SplitPane {
    private TreeView<Option> treeView;
    private Label lNom;
    private Label lAbreviation;
    private Label lCycle;
    private ListView<Classe> lvClasses;
    private TreeItem<Option> root;
    private final BorderPane rightPane;
    //private static OptionPane instance;

    public OptionPane() {
        setDividerPositions(0.3);
        Node left = createLeftPane();
        rightPane = createRightPane();
        this.getItems().addAll(left, rightPane);
        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
    }

    private Node createLeftPane() {
        VBox box = new VBox(20);
        box.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/application/cssFiles/horaire-classe.css")).toExternalForm());
        box.setPadding(new Insets(20));
        //box.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));

        Label instruction = new Label("Veuillez sélectionner une option :");
        instruction.setFont(Fonts.getFont(3));
        instruction.setWrapText(true);

        this.treeView = new TreeView<>();
        this.treeView.setStyle("-fx-background-color: transparent;");
        this.treeView.setCellFactory(tv -> new TreeCell<Option>() {
            @Override
            protected void updateItem(Option item, boolean empty) {
                super.updateItem(item, empty);
                setText((empty || item == null) ? null : item.getNom().getValeur() + " (" + item.getAbreviation().getValeur() + ")");
            }
        });

        this.root = new TreeItem<>();
        this.root.setExpanded(true);
        this.treeView.setRoot(this.root);
        this.treeView.setShowRoot(false);

        try {
            List<Option> options = FlyWeight.getFlyWeight(22).getValues().stream()
                    .map(base -> (Option) base).toList();

            if (options.size() <= 0) {
                Label empty = new Label("Aucune option enregistrée pour le moment.");
                box.getChildren().addAll(instruction, empty);
                return box;
            }

            for (Option opt : options) {
                if (!opt.getAbreviation().getValeur().equals("EB")) {
                    root.getChildren().add(new TreeItem<>(opt));
                }
            }
        } catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
        } catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }

        box.getChildren().addAll(instruction, treeView);
        return box;
    }

    private BorderPane createRightPane() {
        BorderPane rightPane = new BorderPane();
        rightPane.setPadding(new Insets(20));
        VBox detailsBox = new VBox(10);
        detailsBox.setAlignment(Pos.TOP_LEFT);

        this.lNom = new MyLabel("Nom :");
        this.lAbreviation = new MyLabel("Abréviation :");
        this.lCycle = new MyLabel("Cycle :");
        Label lClasses = new MyLabel("Classes associées :");

        this.lvClasses = new ListView<>();
        this.lvClasses.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/application/cssFiles/my-list-view.css")).toExternalForm());
        this.lvClasses.setPrefHeight(100);
        this.lvClasses.setPlaceholder(new Label("Aucune classe associée à cette option."));
        this.lvClasses.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Classe classe, boolean empty) {
                super.updateItem(classe, empty);
                if (classe != null && !empty) {
                    StringBuilder text = new StringBuilder();
                    if (classe.getId() != 0) {
                        text.append(classe.getDegre().getValeur().chiffre()).append("e ");
                        try {
                            Option opt = (Option) FlyWeight.getFlyWeight(22).get(classe.getOption().getValeur());
                            text.append(opt.getAbreviation().getValeur()).append(" ");
                        } catch (DatabaseAccessException e) {
                            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
                        } catch (TriggerException e) {
                            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
                        }
                        if (classe.getOrdre().getValeur() != null) {
                            text.append(classe.getOrdre().getValeur());
                        }
                        setText(text.toString());
                    } else {
                        setText("Sans classe");
                    }
                } else {
                    setText(null);
                }
            }
        });

        MyButton btnModifier = new MyButton("Modifier l'option");
        btnModifier.setOnAction(event -> openUpdateDialog(treeView.getSelectionModel().getSelectedItem().getValue()));

        MyButton btnSupprimer = new MyButton("Supprimer l'option");
        btnSupprimer.setOnAction(event -> {
            Option option = treeView.getSelectionModel().getSelectedItem().getValue();
            openDeleteDialog(option);
            refreshTree();
        });

        VBox buttonsBox = new VBox(10, btnModifier, btnSupprimer);
        buttonsBox.setAlignment(Pos.CENTER_LEFT);
        buttonsBox.setPadding(new Insets(20, 0, 0, 0));

        detailsBox.getChildren().addAll(lNom, lAbreviation, lCycle, lClasses, lvClasses, buttonsBox);
        rightPane.setCenter(detailsBox);

        MyButton btnCreer = new MyButton("Créer une option");
        btnCreer.setOnAction(event -> {
            openCreationDialog();
            refreshTree();
        });

        BorderPane.setMargin(btnCreer, new Insets(10));
        BorderPane.setAlignment(btnCreer, Pos.CENTER);
        rightPane.setBottom(btnCreer);

        try {
            if (FlyWeight.getFlyWeight(22).getValues().isEmpty()) {
                Text emptyText = new Text("Veuillez d'abord créer les options.");
                emptyText.setFont(Fonts.getFont(3));
                emptyText.setTextAlignment(TextAlignment.CENTER);
                VBox emptyBox = new VBox(emptyText);
                emptyBox.setAlignment(Pos.CENTER);
                rightPane.setCenter(emptyBox);
            }
        } catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
        } catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }

        treeView.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null && newV.getValue() != null) {
                updateDetails(newV.getValue());
                rightPane.setCenter(detailsBox);
            }
        });
        treeView.getSelectionModel().selectFirst();

        return rightPane;
    }

    private void updateDetails(Option option) {
        if(option == null) {
            try {
                if (FlyWeight.getFlyWeight(22).getValues().isEmpty()) {
                    Text emptyText = new Text("Veuillez d'abord créer les options.");
                    emptyText.setFont(Fonts.getFont(3));
                    emptyText.setTextAlignment(TextAlignment.CENTER);
                    VBox emptyBox = new VBox(emptyText);
                    emptyBox.setAlignment(Pos.CENTER);
                    rightPane.setCenter(emptyBox);
                }
            } catch (DatabaseAccessException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
            } catch (TriggerException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
            }

            return;
        }

        lNom.setText("Nom : " + option.getNom().getValeur());
        lAbreviation.setText("Abréviation : " + option.getAbreviation().getValeur());
        lCycle.setText("Cycle : " + option.getCycle().getValeur());
        lvClasses.getItems().clear();
        try {
            for (int idClasse : option.getClasses()) {
                Classe classe = (Classe) FlyWeight.getFlyWeight(2).get(idClasse);
                lvClasses.getItems().add(classe);
            }
        } catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
        } catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }
    }

    private void openCreationDialog() {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initOwner(MainStage.getInstance());
        COption root = new COption();
        root.setOwner(dialog);
        root.getSave().addEventHandler(ActionEvent.ACTION, event -> {
            refreshTree();
        });
        Scene scene = new Scene(root);
        dialog.setScene(scene);
        dialog.setTitle("Créer une option");
        dialog.getIcons().add(new Image("/application/icons/logo_horora_titlebar.png"));
        dialog.setWidth(800);
        dialog.setHeight(600);
        dialog.centerOnScreen();
        dialog.showAndWait();
    }

    private void openUpdateDialog(Option option) {
        Stage stage = new Stage();
        stage.setTitle("Modification de l'option");
        stage.getIcons().add(new Image("/application/icons/logo_horora_titlebar.png"));
        MOption content = new MOption(option);
        content.setOwner(stage);
        Scene scene = new Scene(content, 800, 600);
        stage.setScene(scene);
        content.getSave().addEventHandler(ActionEvent.ACTION, event -> {
            stage.close();
            this.updateDetails(option);
        });
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setResizable(false);
        stage.showAndWait();
    }

    private void openDeleteDialog(Option option) {
        VBox box = new VBox(20);
        box.setPadding(new Insets(20));
        box.setAlignment(Pos.CENTER);
        box.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));

        Label deleteTitle = new Label("Supprimer l'option");
        deleteTitle.setFont(Fonts.getFont(Fonts.MAIN_TITLE));

        Label warning = new Label("""
            Supprimer cette option entraînera :
            - Suppression des classes associées.
            - Suppression des élèves de ces classes.
            - Suppression des cours de ces classes.
            - Suppression des horaires des cours.
            - Suppression des horaires d'examen (si existants).
            
            Êtes-vous sûr de vouloir continuer ?""");
        warning.setWrapText(true);
        warning.setFont(Fonts.getFont(3));
        warning.setTextAlignment(TextAlignment.CENTER);

        MyButton btnDelete = new MyButton("Supprimer définitivement");
        MyButton btnCancel = new MyButton("Annuler");

        HBox buttons = new HBox(20, btnDelete, btnCancel);
        buttons.setAlignment(Pos.CENTER);

        box.getChildren().addAll(deleteTitle ,warning, buttons);

        Scene scene = new Scene(box, 800, 600);
        Stage stage = new Stage();
        stage.setTitle("Suppression de l'option");
        stage.getIcons().add(new Image("/application/icons/logo_horora_titlebar.png"));
        stage.setScene(scene);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setResizable(false);

        btnDelete.setOnAction(event -> {
            try {
                option.delete();
                FlyWeight.getFlyWeight(FlyWeight.OPTION).refresh();
                FlyWeight.getFlyWeight(FlyWeight.CLASSE).refresh();
                FlyWeight.getFlyWeight(FlyWeight.COURS);
                stage.close();
                this.updateDetails(null);
            } catch (DatabaseAccessException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
            } catch (TriggerException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
            }
        });

        btnCancel.setOnAction(event -> stage.close());
        stage.showAndWait();
    }

    private void refreshTree() {
        try {
            treeView.setRoot(null);
            root.getChildren().clear();
            FlyWeight.getFlyWeight(FlyWeight.OPTION).refresh();
            FlyWeight.getFlyWeight(FlyWeight.CLASSE).refresh();
            List<Option> options = FlyWeight.getFlyWeight(22).getValues().stream()
                    .map(base -> (Option) base).toList();
            for (Option opt : options) {
                if (!opt.getAbreviation().getValeur().equals("EB")) {
                    root.getChildren().add(new TreeItem<>(opt));
                }
            }

            treeView.setRoot(this.root);
            treeView.refresh();
            treeView.getSelectionModel().clearSelection();
            treeView.getSelectionModel().selectFirst();
        } catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
        } catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }
    }

    /*public static OptionPane getInstance() {
        if (instance == null) {
            instance = new OptionPane();
        }
        return instance;
    }*/
}