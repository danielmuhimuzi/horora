package dribblesoft.application.panes;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DataRepresntation.DataModel.Prof;
import dribblesoft.DataRepresntation.Horaire_Cours.HoraireProf;
import dribblesoft.DataRepresntation.horaireExamen.HoraireExamenProf;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.creationHoraireCours.HCAssChargeHorProfContent;
import dribblesoft.application.dialogBoxes.ErrorDialog;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.examScheduleView.ExamenScheduleView;
import dribblesoft.application.menuDocuments.HoraireCoursProfLeft;
import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.myControls.MyLabel;
import dribblesoft.application.panes.creation.CProf;
import dribblesoft.application.panes.update.MCours;
import dribblesoft.application.panes.update.MProf;
import dribblesoft.application.scheduleView.ScheduleView;
import dribblesoft.application.stages.MainStage;
import dribblesoft.application.tabulation.ListCoursParEnseignant;
import dribblesoft.application.tabulation.ListEnseignants;
import dribblesoft.application.tabulation.RowValue;
import dribblesoft.application.tabulation.TabulationExcelLoader;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.application.utilities.Fonts;
import dribblesoft.application.utilities.ProcessingOverlay;
import dribblesoft.flyWeight.FlyWeight;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ProfPane extends VBox {

    private final MyLabel centerTitle;
    private final VBox centerContent;
    private final MyButton btnCreer;
    private Prof selectedProf;
    private final HoraireCoursProfLeft leftPane;

    public ProfPane() {
        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.setSpacing(10);

        centerTitle = new MyLabel("Aucun enseignant");
        centerTitle.setFont(Fonts.getFont(Fonts.SUBTITLE));

        centerContent = new VBox();
        centerContent.setAlignment(Pos.CENTER);
        centerContent.getChildren().add(new MyLabel("Aucun enseignant sélectionné pour le moment."));

        SplitPane splitPane = new SplitPane();
        splitPane.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.leftPane = new HoraireCoursProfLeft("Veuillez sélectionner un enseignant pour voir ses détails", this::afficherAuCentre);
        splitPane.setDividerPositions(0.25, 0.8);

        VBox centerBox = new VBox(10);
        centerBox.setPadding(new Insets(20));
        centerBox.setAlignment(Pos.TOP_CENTER);
        centerBox.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));

        ScrollPane centerScrollPane = new ScrollPane(centerBox);
        centerScrollPane.setFitToWidth(true);
        centerScrollPane.setFitToHeight(true);
        centerScrollPane.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));

        centerBox.getChildren().addAll(centerTitle, centerContent);

        VBox rightBox = new VBox(10);
        rightBox.setPadding(new Insets(15));
        rightBox.setAlignment(Pos.TOP_CENTER);
        rightBox.getChildren().addAll(
                createButton("Cours", "cours_de_classe.png", this::afficherCours),
                createButton("Horaire \ndes cours", "hor_cours_par_classe.png", this::afficherHoraireCours),
                createButton("Horaire \nexamens / S1", "hor_cours_par_classe.png", () -> afficherExam(1)),
                createButton("Horaire \nexamens / S2", "hor_cours_par_classe.png", () -> afficherExam(2))
        );

        splitPane.getItems().addAll(this.leftPane, centerScrollPane, rightBox);

        btnCreer = new MyButton("Créer un enseignant");
        btnCreer.setOnAction(e -> {
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Créer un enseignant");
            stage.getIcons().add(new Image("/application/icons/logo_horora_titlebar.png"));
            CProf form = new CProf();
            form.setOwner(stage);
            stage.setScene(new Scene(form));
            form.getSave().addEventHandler(ActionEvent.ACTION, ae -> stage.close());
            stage.showAndWait();
            try {
                FlyWeight.getFlyWeight(FlyWeight.PROF).refresh();
                leftPane.refresh();
            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
            }
        });

        MyButton btnImporter = new MyButton("Importer depuis Excel");
        btnImporter.setOnAction(e -> {
            TabulationExcelLoader<Prof> loader = new TabulationExcelLoader<>(new ListEnseignants());
            List<Prof> imported = new ArrayList<>();

            loader.promptAndLoad(this.getScene().getWindow(), (headers, row) -> {
                try {
                    List<String> lowerHeaders = new ArrayList<>();
                    for (String h : headers) lowerHeaders.add(h.toLowerCase());

                    int nomIndex = lowerHeaders.indexOf("nom");
                    int postNomIndex = lowerHeaders.indexOf("post-nom");
                    int prenomIndex = lowerHeaders.indexOf("prenom");

                    if (nomIndex != -1 && postNomIndex != -1 && prenomIndex != -1) {
                        Prof prof = new Prof();
                        prof.setNom(row.getCell(nomIndex).trim());
                        prof.setPostNom(row.getCell(postNomIndex).trim());
                        prof.setPrenom(row.getCell(prenomIndex).trim());
                        imported.add(prof);
                        return prof;
                    }

                    for (int i = 0; i < headers.size(); i++) {
                        String h1 = headers.get(i).toUpperCase();
                        if (h1.contains("NOM") && !h1.contains("POST-NOM")) {
                            for (int j = 0; j < headers.size(); j++) {
                                if (headers.get(j).toUpperCase().contains("PRENOM")) {
                                    String[] parts = row.getCell(i).trim().split(" +");
                                    if (parts.length >= 2) {
                                        Prof prof = new Prof();
                                        prof.setNom(parts[0]);
                                        prof.setPostNom(parts[1]);
                                        prof.setPrenom(row.getCell(j).trim());
                                        imported.add(prof);
                                        return prof;
                                    }
                                }
                            }
                        }
                    }

                    for (int i = 0; i < headers.size(); i++) {
                        if (headers.get(i).toUpperCase().contains("NOM")) {
                            String[] parts = row.getCell(i).trim().split(" +");
                            if (parts.length >= 3) {
                                Prof prof = new Prof();
                                prof.setNom(parts[0]);
                                prof.setPostNom(parts[1]);
                                prof.setPrenom(parts[2]);
                                imported.add(prof);
                                return prof;
                            }
                        }
                    }
                } catch (Exception ex) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, ex);
                }
                return null;
            });

            if (imported.isEmpty()) {
                new ErrorDialog(
                        "Erreur import Excel",
                        "Impossible d'importer la liste des enseignants",
                        "Veuillez vous assurer que votre table contient les colonnes : 'Nom', 'Post-nom' et 'Prenom', ou bien 'Nom Post-nom' et 'Prenom', ou encore 'Nom complet'."
                ).showAndWait();
            } else {
                for (Prof prof : imported) {
                    try {
                        prof.insert();
                    } catch (DatabaseAccessException dae) {
                        HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.INSERT, dae.getSource());
                    } catch (TriggerException te) {
                        HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                    }
                }

                try {
                    FlyWeight.getFlyWeight(FlyWeight.PROF).refresh();
                } catch (DatabaseAccessException dae) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
                } catch (TriggerException te) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                }
                leftPane.refresh();
            }
        });

        MyButton btnAssigner = new MyButton("Assigner les cours");
        btnAssigner.setOnAction(e -> {
            HCAssChargeHorProfContent content = new HCAssChargeHorProfContent();
            VBox box = new VBox(10);
            box.setAlignment(Pos.CENTER);
            box.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
            box.setPadding(new Insets(0, 0, 10, 0));
            Stage stage = new Stage();
            Button save = new MyButton("Enregistrer");
            save.addEventHandler(ActionEvent.ACTION, event -> {
                ProcessingOverlay overlay = new ProcessingOverlay();
                overlay.initOwner(stage);
                overlay.show("Sauvegarde des attributions de cours...");

                // Exécuter la sauvegarde directement dans le thread JavaFX Application
                try {
                    for (BaseDataModel base : FlyWeight.getFlyWeight(1).getValues()) {
                        Cours cours = (Cours) base;
                        try {
                            cours.update();
                        } catch (DatabaseAccessException dbae) {
                            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.UPDATE, dbae.getSource());
                        } catch (TriggerException te) {
                            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                        }

                        // Utilisation d'un court délai pour permettre à l'UI de rester responsive
                        try {
                            Thread.sleep(10L);
                        } catch (InterruptedException ie) {
                            Thread.currentThread().interrupt();
                            break;
                        }
                    }
                } catch (DatabaseAccessException dbae) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dbae.getSource());
                } catch (TriggerException te) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                } finally {
                    // Fermer l'overlay
                    overlay.hide();
                    overlay.close();
                }
            });
            box.getChildren().addAll(content, save);
            save.addEventHandler(ActionEvent.ACTION, event -> stage.close());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(MainStage.getInstance());
            stage.setTitle("Assignation des cours aux enseignants");
            stage.getIcons().add(new Image("/application/icons/logo_horora_titlebar.png"));
            stage.setScene(new Scene(box));
            stage.showAndWait();
        });

        HBox bottomBox = new HBox(10, btnCreer, btnImporter, btnAssigner);
        bottomBox.setAlignment(Pos.CENTER);
        bottomBox.setPadding(new Insets(10));

        this.getChildren().addAll(splitPane, bottomBox);
    }

    private Button createButton(String text, String iconFile, Runnable action) {
        ImageView iconView = new ImageView(new Image(
                Objects.requireNonNull(getClass().getResource("/application/icons/" + iconFile)).toExternalForm()
        ));
        iconView.setFitWidth(48);
        iconView.setFitHeight(48);

        MyButton button = new MyButton(text);
        button.setGraphic(iconView);
        button.setContentDisplay(ContentDisplay.TOP);
        button.setPrefSize(100, 100);
        button.setFont(Fonts.getFont(5));
        button.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15, 0, 5, 5));

        button.setOnAction(event -> {
            if (selectedProf == null) {
                new ErrorDialog(
                        "Erreur",
                        "Aucun enseignant sélectionné.",
                        "Veuillez d'abord en sélectionner un enseignant."
                ).showAndWait();
                event.consume();
            } else {
                action.run();
            }
        });

        return button;
    }

    private void afficherAuCentre(Prof prof) {
        this.selectedProf = prof;
        centerTitle.setText(prof.getNom().getValeur() + " " + prof.getPostNom().getValeur() + " " + prof.getPrenom().getValeur());

        MyButton btnModifier = new MyButton("Modifier");
        btnModifier.setOnAction(e -> {
            Stage stage = new Stage();
            stage.initOwner(this.getScene().getWindow());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Modifier enseignant");
            stage.getIcons().add(new Image("/application/icons/logo_horora_titlebar.png"));

            MProf panneau = new MProf(selectedProf);
            panneau.setOwner(stage);
            Scene scene = new Scene(panneau);
            stage.setScene(scene);
            stage.showAndWait();

            try {
                FlyWeight.getFlyWeight(FlyWeight.PROF).refresh();
                afficherAuCentre(selectedProf);
                leftPane.refresh();
            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
            }
        });

        MyButton btnSupprimer = new MyButton("Supprimer");
        btnSupprimer.setOnAction(event -> {
            openDeleteDialog(selectedProf);
            leftPane.refresh();
        });

        VBox container = new VBox(10,
                new MyLabel("Nom : " + prof.getNom().getValeur()),
                new MyLabel("Post-nom : " + prof.getPostNom().getValeur()),
                new MyLabel("Prénom : " + prof.getPrenom().getValeur()),
                btnModifier,
                btnSupprimer
        );
        container.setAlignment(Pos.CENTER);

        centerContent.getChildren().setAll(container);
    }

    private void afficherCours() {
        ListCoursParEnseignant liste = new ListCoursParEnseignant(selectedProf);
        liste.enableSelection();

        ScrollPane scrollPane = new ScrollPane(liste);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);

        centerContent.getChildren().setAll(scrollPane);

        if (liste.getTabContextMenu() != null) {
            liste.getTabContextMenu().setOnAddAction(e -> {});
            liste.getTabContextMenu().setOnEditAction(e -> {
                RowValue<Cours> selected = liste.getSelector().getSelectedRows().stream().findFirst().orElse(null);
                if (selected == null) return;

                Stage stage = new Stage();
                stage.initOwner(this.getScene().getWindow());
                stage.initModality(Modality.APPLICATION_MODAL);
                stage.setTitle("Modifier cours");
                stage.getIcons().add(new Image("/application/icons/logo_horora_titlebar.png"));

                MCours panneau = new MCours(selected.getValue(), null);
                panneau.setOwner(stage);
                Scene scene = new Scene(panneau);
                stage.setScene(scene);
                stage.showAndWait();

                liste.refresh();
            });
        }
    }

    private void afficherHoraireCours() {
        HoraireProf horaire = null;
        try {
            if (FlyWeight.getFlyWeight(FlyWeight.STRUCT_HORAIRE_COURS).getValues().isEmpty()) {
                new ErrorDialog(
                    "Structure horaire manquante",
                    "Cette classe n'a pas encore reçu de structure d'horaire.",
                    "Veuillez d'abord configurer une structure d'horaire pour les enseignants."
                ).showAndWait();
                return;
            }

            horaire = new HoraireProf(selectedProf.getId());
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }

        ScheduleView view = new ScheduleView(horaire);
        view.populate();
        centerContent.getChildren().setAll(view);
    }

    private void afficherExam(int session) {
        try {
            ExamenScheduleView view = new ExamenScheduleView(new HoraireExamenProf(selectedProf.getId(), session));
            centerContent.getChildren().setAll(view);
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }

    private static void openDeleteDialog(Prof prof) {
        VBox box = new VBox(20);
        box.setPadding(new Insets(20));
        box.setAlignment(Pos.CENTER);
        box.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));

        Label deleteTitle = new Label("Supprimer l'enseignant");
        deleteTitle.setFont(Fonts.getFont(Fonts.MAIN_TITLE));

        Label warning = new Label("""
            Supprimer cet enseignant entraînera :
            - Suppression de son horaire des cours.
            - Suppression des horaires d'examens (si existants).
            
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
        stage.setTitle("Suppression de l'enseignant'");
        stage.getIcons().add(new Image("/application/icons/logo_horora_titlebar.png"));
        stage.setScene(scene);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setResizable(false);

        btnDelete.setOnAction(event -> {
            try {
                prof.delete();
                FlyWeight.getFlyWeight(FlyWeight.PROF).refresh();
                FlyWeight.getFlyWeight(FlyWeight.COURS);
                stage.close();
            } catch (DatabaseAccessException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
            } catch (TriggerException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
            }
        });

        btnCancel.setOnAction(event -> stage.close());
        stage.showAndWait();
    }

    /*private static ProfPane instance;

    public static ProfPane getInstance() {
        if (instance == null) {
            instance = new ProfPane();
        }
        return instance;
    }*/

    public MyButton getBtnCreer() {
        return btnCreer;
    }
}