package dribblesoft.application.panes;

import dribblesoft.DataRepresntation.DataModel.*;
import dribblesoft.DataRepresntation.Horaire_Cours.HoraireClasse;
import dribblesoft.DataRepresntation.horaireExamen.HoraireExamenClasse;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.ErrorDialog;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.examScheduleView.ExamenScheduleView;
import dribblesoft.application.menuDocuments.HoraireCoursClasseLeft;
import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.myControls.MyLabel;
import dribblesoft.application.panes.creation.CClasse;
import dribblesoft.application.panes.creation.CCours;
import dribblesoft.application.panes.creation.CEleve;
import dribblesoft.application.panes.update.MCours;
import dribblesoft.application.panes.update.MEleve;
import dribblesoft.application.scheduleView.ScheduleView;
import dribblesoft.application.tabulation.ListCoursParClasse;
import dribblesoft.application.tabulation.ListElevesParClasse;
import dribblesoft.application.tabulation.RowValue;
import dribblesoft.application.tabulation.TabulationExcelLoader;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.application.utilities.Fonts;
import dribblesoft.flyWeight.FlyWeight;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SplitPane;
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

import java.util.*;

public class ClassePane extends VBox {

    private final MyLabel centerTitle;
    private final VBox centerContent;
    private final MyButton btnCreer;
    private final HoraireCoursClasseLeft leftPane;
    private Classe selectedClasse;

    public ClassePane() {
        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.setSpacing(10);

        // Initialisation anticipée pour éviter NullPointerException
        centerTitle = new MyLabel("Aucune classe");
        centerTitle.setFont(Fonts.getFont(Fonts.SUBTITLE));

        centerContent = new VBox();
        centerContent.setAlignment(Pos.CENTER);
        centerContent.getChildren().add(new MyLabel("Aucune classe pour le moment"));

        VBox centerBox = new VBox(10);
        centerBox.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        centerBox.setPadding(new Insets(20));
        centerBox.setAlignment(Pos.TOP_CENTER);
        centerBox.getChildren().addAll(centerTitle, centerContent);

        ScrollPane centerScrollPane = new ScrollPane();
        centerScrollPane.setFitToWidth(true);
        centerScrollPane.setFitToHeight(true);
        centerScrollPane.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        centerScrollPane.setContent(centerBox);

        // Cette ligne doit venir après l'initialisation de centerTitle et centerContent
        this.leftPane = new HoraireCoursClasseLeft(
                "Veuillez sélectionner une classe pour voir ses détails", this::afficherAuCentre);

        VBox rightBox = new VBox(10);
        rightBox.setPadding(new Insets(15));
        rightBox.setAlignment(Pos.TOP_CENTER);
        rightBox.getChildren().addAll(
                createButton("Élèves", "eleves_en_classe.png", this::afficherEleves),
                createButton("Cours", "cours_de_classe.png", this::afficherCours),
                createButton("Horaire \ndes cours", "hor_cours_par_classe.png", this::afficherHoraireCours),
                createButton("Horaire \nexamens / S1", "hor_cours_par_classe.png", this::afficherExam1),
                createButton("Horaire \nexamens / S2", "hor_cours_par_classe.png", this::afficherExam2)
        );

        SplitPane splitPane = new SplitPane();
        splitPane.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        splitPane.setDividerPositions(0.25, 0.85);
        splitPane.getItems().addAll(leftPane, centerScrollPane, rightBox);

        btnCreer = new MyButton("Ajouter une nouvelle classe");
        HBox bottomBox = new HBox(btnCreer);
        bottomBox.setAlignment(Pos.CENTER);
        bottomBox.setPadding(new Insets(10));

        btnCreer.addEventHandler(ActionEvent.ACTION,e -> {
            Stage stage = new Stage();
            stage.initOwner(this.getScene().getWindow());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Nouvelles classes");
            stage.getIcons().add(new Image("/application/icons/logo_horora_titlebar.png"));

            CClasse panneau = new CClasse();
            panneau.setOwner(stage);
            Scene scene = new Scene(panneau);
            stage.setScene(scene);
            stage.showAndWait();

            this.leftPane.refresh();
        });

        this.getChildren().addAll(splitPane, bottomBox);
    }

    private MyButton createButton(String text, String iconFile, Runnable action) {
        ImageView iconView = new ImageView(new Image(
                Objects.requireNonNull(getClass().getResourceAsStream("/application/icons/" + iconFile))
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
            if (selectedClasse == null) {
                new ErrorDialog(
                        "Erreur de sélection",
                        "Aucune classe n'est sélectionnée.",
                        "Veuillez d'abord sélectionner une classe."
                ).showAndWait();
                event.consume();
            } else {
                action.run();
            }
        });

        return button;
    }

    private void afficherAuCentre(Classe classe) {
        this.selectedClasse = classe;

        Option op = null;
        try {
            op = (Option) FlyWeight.getFlyWeight(22).get(classe.getOption().getValeur());
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }

        StringBuilder sb = new StringBuilder();
        sb.append(classe.getDegre().getValeur().chiffre()).append("e ");
        if (op != null) {
            sb.append(op.getAbreviation().getValeur());
        }

        String ordre = classe.getOrdre().getValeur();
        if (ordre != null && !ordre.isEmpty()) {
            sb.append(" ").append(ordre);
        }

        centerTitle.setText(sb.toString());

        assert op != null;
        centerContent.getChildren().setAll(
                new MyLabel("Option : " + op.getNom().getValeur()),
                new MyLabel("Degré : " + classe.getDegre().getValeur().lettres()),
                new MyLabel("Ordre : " + (classe.getOrdre().getValeur() != null && !classe.getOrdre().getValeur().isEmpty() ?
                        classe.getOrdre().getValeur() : "-"))
        );

        MyButton btnSupprimer = new MyButton("Supprimer la classe");
        btnSupprimer.setOnAction(event -> {
            openDeleteDialog(selectedClasse);
            leftPane.refresh();
        });

        VBox buttonsBox = new VBox(btnSupprimer);
        buttonsBox.setAlignment(Pos.CENTER);
        buttonsBox.setPadding(new Insets(20, 0, 0, 0));
        centerContent.getChildren().add(buttonsBox);
    }

    private void afficherEleves() {
        VBox container = new VBox(15);
        container.setPadding(new Insets(20));

        ListElevesParClasse liste = new ListElevesParClasse(selectedClasse);
        liste.enableSelection();

        MyButton btnAjouter = new MyButton("+ Ajouter un élève");
        MyButton btnImporter = new MyButton("Importer depuis Excel");

        btnAjouter.setOnAction(e -> {
            Stage stage = new Stage();
            stage.initOwner(this.getScene().getWindow());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Nouvel élève");
            stage.getIcons().add(new Image("/application/icons/logo_horora_titlebar.png"));

            CEleve panneau = new CEleve(selectedClasse);
            panneau.setOwner(stage);
            Scene scene = new Scene(panneau);
            stage.setScene(scene);
            stage.showAndWait();

            try {
                FlyWeight.getFlyWeight(FlyWeight.ELEVE).refresh();
                liste.addRow(panneau.getEleve());
                liste.refresh();
            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
            }
        });

        btnImporter.setOnAction(e -> {
                    TabulationExcelLoader<Eleve> loader = new TabulationExcelLoader<>(liste);
                    List<Eleve> imported = new ArrayList<>();

                    loader.promptAndLoad(this.getScene().getWindow(), (headers, row) -> {
                        try {
                            List<String> lowerHeaders = new ArrayList<>();
                            for (String h : headers) lowerHeaders.add(h.toLowerCase());

                            int nomIndex = lowerHeaders.indexOf("nom");
                            int postNomIndex = lowerHeaders.indexOf("post-nom");
                            int prenomIndex = lowerHeaders.indexOf("prenom");

                            if (nomIndex != -1 && postNomIndex != -1 && prenomIndex != -1) {
                                Eleve eleve = new Eleve();
                                eleve.setNom(row.getCell(nomIndex).trim());
                                eleve.setPostNom(row.getCell(postNomIndex).trim());
                                eleve.setPrenom(row.getCell(prenomIndex).trim());
                                imported.add(eleve);
                                return eleve;
                            }

                            // Cas 2 : une colonne nom+postnom, une autre prénom
                            for (int i = 0; i < headers.size(); i++) {
                                String h1 = headers.get(i).toUpperCase();
                                if (h1.contains("NOM") && !h1.contains("POST-NOM")) {
                                    for (int j = 0; j < headers.size(); j++) {
                                        if (headers.get(j).toUpperCase().contains("PRENOM")) {
                                            String[] parts = row.getCell(i).trim().split(" +");
                                            if (parts.length >= 2) {
                                                Eleve eleve = new Eleve();
                                                eleve.setNom(parts[0]);
                                                eleve.setPostNom(parts[1]);
                                                eleve.setPrenom(row.getCell(j).trim());
                                                imported.add(eleve);
                                                return eleve;
                                            }
                                        }
                                    }
                                }
                            }

                            // Cas 3 : une seule colonne contenant le nom complet
                            for (int i = 0; i < headers.size(); i++) {
                                if (headers.get(i).toUpperCase().contains("NOM")) {
                                    String[] parts = row.getCell(i).trim().split(" +");
                                    if (parts.length >= 3) {
                                        Eleve eleve = new Eleve();
                                        eleve.setNom(parts[0]);
                                        eleve.setPostNom(parts[1]);
                                        eleve.setPrenom(parts[2]);
                                        imported.add(eleve);
                                        return eleve;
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
                        "Impossible d'importer la liste d'élèves",
                        "Veuillez vous assurer que votre table contient les colonnes : 'Nom', 'Post-nom' et 'Prenom', ou bien 'Nom Post-nom' et 'Prenom', ou encore 'Nom complet'."
                ).showAndWait();
            } else {
                liste.refresh();
                try {
                    for (Eleve eleve : imported) {
                        eleve.setClasse(selectedClasse.getId());
                        eleve.insert();
                    }

                    FlyWeight.getFlyWeight(FlyWeight.ELEVE).refresh();
                } catch (DatabaseAccessException dae) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.INSERT, dae.getSource());
                } catch (TriggerException te) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                }
            }
        });

        if (liste.getTabContextMenu() != null) {
            liste.getTabContextMenu().setOnAddAction(e -> btnAjouter.fire());
            liste.getTabContextMenu().setOnLoadExcelAction(e -> btnImporter.fire());
            liste.getTabContextMenu().setOnEditAction(e -> {
                RowValue<Eleve> selected = liste.getSelector().getSelectedRows().stream().findFirst().orElse(null);
                if (selected == null) return;

                Stage stage = new Stage();
                stage.initOwner(this.getScene().getWindow());
                stage.initModality(Modality.APPLICATION_MODAL);
                stage.setTitle("Modifier élève");
                stage.getIcons().add(new Image("/application/icons/logo_horora_titlebar.png"));

                MEleve panneau = new MEleve(selected.getValue());
                panneau.setOwner(stage);
                Scene scene = new Scene(panneau);
                stage.setScene(scene);
                stage.showAndWait();
                liste.refresh();
            });
            liste.getTabContextMenu().setOnDeleteItemAction(e -> {
                for(RowValue<Eleve> row : liste.getSelector().getSelectedRows()) {
                    try {
                        row.getValue().delete();
                    } catch (DatabaseAccessException dae) {
                        HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.DELETE, dae.getSource());
                    } catch (TriggerException te) {
                        HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                    }
                }

                liste.getTabContextMenu().removeSelectedRows();
                liste.refresh();
            });

            liste.getTabContextMenu().setOnDeleteAllItemAction(e -> {
                for(RowValue<Eleve> row : liste.getRowsList()) {
                    try {
                        row.getValue().delete();
                    } catch (DatabaseAccessException dae) {
                        HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.DELETE, dae.getSource());
                    } catch (TriggerException te) {
                        HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                    }
                }

                liste.getTabContextMenu().removeAllRows();
                liste.refresh();
            });
        }

        HBox buttonBox = new HBox(10, btnAjouter, btnImporter);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        container.getChildren().addAll(liste, buttonBox);

        ScrollPane scrollPane = new ScrollPane(container);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);

        centerContent.getChildren().setAll(scrollPane);
    }

    private void afficherCours() {
        VBox container = new VBox(15);
        container.setPadding(new Insets(20));

        ListCoursParClasse liste = new ListCoursParClasse(selectedClasse);
        liste.enableSelection();

        MyButton btnAjouter = new MyButton("+ Ajouter un cours");

        btnAjouter.setOnAction(e -> {
            Stage stage = new Stage();
            stage.initOwner(this.getScene().getWindow());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Nouveau cours");
            stage.getIcons().add(new Image("/application/icons/logo_horora_titlebar.png"));

            CCours panneau = new CCours(selectedClasse, liste);
            panneau.setOwner(stage);
            panneau.getSave().addEventHandler(ActionEvent.ACTION, ae -> {
                try {
                    FlyWeight.getFlyWeight(FlyWeight.COURS).refresh();
                } catch (DatabaseAccessException dae) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
                } catch (TriggerException te) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                }
            });
            Scene scene = new Scene(panneau);
            stage.setScene(scene);
            stage.showAndWait();
        });

        HBox buttonBox = new HBox(10, btnAjouter);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        container.getChildren().addAll(liste, buttonBox);

        ScrollPane scrollPane = new ScrollPane(container);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);

        centerContent.getChildren().setAll(scrollPane);

        if (liste.getTabContextMenu() != null) {
            liste.getTabContextMenu().setOnAddAction(e -> btnAjouter.fire());
            liste.getTabContextMenu().setOnDeleteItemAction(event -> {
                for (RowValue<Cours> row : liste.getSelector().getSelectedRows()) {
                        deleteCourse(row.getValue());
                }

                liste.getTabContextMenu().removeSelectedRows();
                liste.refresh();
            });

            liste.getTabContextMenu().setOnDeleteAllItemAction(event -> {
                for(RowValue<Cours> row : liste.getRowsList()) {
                    deleteCourse(row.getValue());
                }

                liste.getTabContextMenu().removeAllRows();
                liste.refresh();
            });

            liste.getTabContextMenu().setOnEditAction(e -> {
                RowValue<Cours> selected = liste.getSelector().getSelectedRows().stream().findFirst().orElse(null);
                if (selected == null) return;

                Stage stage = new Stage();
                stage.initOwner(this.getScene().getWindow());
                stage.initModality(Modality.APPLICATION_MODAL);
                stage.setTitle("Modifier cours");
                stage.getIcons().add(new Image("/application/icons/logo_horora_titlebar.png"));

                MCours panneau = new MCours(selected.getValue(), liste);
                panneau.setOwner(stage);
                Scene scene = new Scene(panneau);
                stage.setScene(scene);
                stage.showAndWait();
            });
        }
    }

    private void afficherHoraireCours() {
        if (selectedClasse.getStruct_horaire().getValeur() == 0) {
            new ErrorDialog(
                    "Structure horaire manquante",
                    "Cette classe n'a pas encore reçu de structure d'horaire.",
                    "Veuillez d'abord configurer une structure d'horaire pour cette classe."
            ).showAndWait();
            return;
        }

        HoraireClasse horaire = null;
        try {
            horaire = new HoraireClasse(selectedClasse.getId());
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }

        ScheduleView view = new ScheduleView(horaire);
        view.populate();

        centerContent.getChildren().setAll(view);
    }

    private void afficherExam1() {
        try {
            HoraireExamenClasse horaire = (HoraireExamenClasse) FlyWeight.getFlyWeight(FlyWeight.HORAIRE_EX_CL_S1).get(selectedClasse.getId());
            if (horaire.getStruct() == null || horaire.getStruct().getId() == 0) {
                new ErrorDialog(
                        "Structure horaire manquante",
                        "Cette classe n'a pas encore reçu de structure d'horaire.",
                        "Veuillez d'abord configurer une structure d'horaire des examens pour cette classe."
                ).showAndWait();
                return;
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }

        ExamenScheduleView view = null;
        try {
            view = new ExamenScheduleView(new HoraireExamenClasse(selectedClasse.getId(), 1));
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }

        centerContent.getChildren().setAll(view);
    }

    private void afficherExam2() {
        try {
            HoraireExamenClasse horaire = (HoraireExamenClasse) FlyWeight.getFlyWeight(FlyWeight.HORAIRE_EX_CL_S2).get(selectedClasse.getId());
            if (horaire.getStruct() == null || horaire.getStruct().getId() == 0) {
                new ErrorDialog(
                        "Structure horaire manquante",
                        "Cette classe n'a pas encore reçu de structure d'horaire.",
                        "Veuillez d'abord configurer une structure d'horaire des examens pour cette classe."
                ).showAndWait();
                return;
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }

        ExamenScheduleView view = null;
        try {
            view = new ExamenScheduleView(new HoraireExamenClasse(selectedClasse.getId(), 2));
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }

        centerContent.getChildren().setAll(view);
    }

    public MyButton getBtnCreer() {
        return btnCreer;
    }

    private static void openDeleteDialog(Classe classe) {
        VBox box = new VBox(20);
        box.setPadding(new Insets(20));
        box.setAlignment(Pos.CENTER);
        box.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));

        Label deleteTitle = new Label("Supprimer la classe");
        deleteTitle.setFont(Fonts.getFont(Fonts.MAIN_TITLE));

        Label warning = new Label("""
            Supprimer cette classe entraînera :
            - Suppression de tous les élèves de cette classe.
            - Suppression de tous les cours de cette classe.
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
        stage.setTitle("Suppression de la classe");
        stage.getIcons().add(new Image("/application/icons/logo_horora_titlebar.png"));
        stage.setScene(scene);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setResizable(false);

        btnDelete.setOnAction(event -> {
            try {
                classe.delete();
                FlyWeight.getFlyWeight(FlyWeight.OPTION).refresh();
                FlyWeight.getFlyWeight(FlyWeight.CLASSE).refresh();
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

    public void deleteCourse(Cours arg){
        try {
            Classe classe = (Classe)FlyWeight.getFlyWeight(FlyWeight.CLASSE).get(arg.getClasse().getValeur());
            List<Cours> listCours = new ArrayList<>();

            for(BaseDataModel baseClasse : FlyWeight.getFlyWeight(FlyWeight.CLASSE).getValues()){
                Classe cl = (Classe) baseClasse;

                if(cl.getOption().getValeur().equals(classe.getOption().getValeur()) &&
                        cl.getDegre().getValeur() == classe.getDegre().getValeur()){
                    for(BaseDataModel baseCourse : FlyWeight.getFlyWeight(FlyWeight.COURS).getValues()){
                        Cours course = (Cours) baseCourse;

                        if(course.getClasse().getValeur().equals(cl.getId()) && course.getNom().getValeur().equals(arg.getNom().getValeur())){
                            listCours.add(course);
                        }
                    }
                }
            }

            for(Cours c : listCours){
                c.delete();
            }

            FlyWeight.getFlyWeight(FlyWeight.COURS).refresh();
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.DELETE, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }

    public HoraireCoursClasseLeft getLeftPane() {
        return leftPane;
    }

    /*private static ClassePane instance = null;

    public static ClassePane getInstance() {
        if (instance == null) {
            instance = new ClassePane();
        }
        return instance;
    }*/
}