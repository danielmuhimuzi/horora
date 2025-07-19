package dribblesoft.application.panes;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Prof;
import dribblesoft.DataRepresntation.Horaire_Cours.HoraireCours;
import dribblesoft.DataRepresntation.Horaire_Cours.StructHoraireCours;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.ErrorDialog;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.menuDocuments.HoraireCoursClasseCenter;
import dribblesoft.application.menuDocuments.HoraireCoursClasseLeft;
import dribblesoft.application.menuDocuments.HoraireCoursProfLeft;
import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.scheduleView.ScheduleView;
import dribblesoft.application.stages.HoraireConceptionStage;
import dribblesoft.application.stages.MainStage;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.application.utilities.Fonts;
import dribblesoft.flyWeight.FlyWeight;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class HoraireMenuPane extends VBox {
    private final MyButton btnConception;
    private final MyButton btnAllClasse;
    private final MyButton btnAllProf;
    private final MyButton btnPerClasse;
    private final MyButton btnPerProf;
    private final Map<Integer, ScheduleView> scheduleCachePerClasse = new HashMap<>();
    private final Map<Integer, ScheduleView> scheduleCachePerProf = new HashMap<>();

    public HoraireMenuPane() {
        this.setSpacing(60.0);
        this.setPadding(new Insets(70.0));
        this.setAlignment(Pos.CENTER);
        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15, 0, 5, 5));

        Label title = new Label("Horaire des cours");
        title.setFont(Fonts.getFont(1));
        this.getChildren().add(title);

        HBox buttonBox = new HBox(60);
        buttonBox.setAlignment(Pos.CENTER);
        this.getChildren().add(buttonBox);

        this.btnConception = createTileButton("Conception de l'horaire", "/application/icons/conception_hor_cours.png");
        this.btnAllClasse = createTileButton("Afficher tous les\nhoraires des classes", "/application/icons/hor_cours_tous_classes.png");
        this.btnAllProf = createTileButton("Afficher tous les\nhoraires des enseignants", "/application/icons/hor_cours_tous_profs.png");
        this.btnPerClasse = createTileButton("Afficher classe par classe", "/application/icons/hor_cours_par_classe.png");
        this.btnPerProf = createTileButton("Afficher enseignant\npar enseignant", "/application/icons/hor_cours_par_prof.png");

        buttonBox.getChildren().addAll(btnConception, btnPerClasse, btnPerProf, btnAllClasse, btnAllProf);

        conceptionButtonHandler();
        perClasseButtonHandler();
        perProfButtonHandler();
        allClasseButtonHandler();
        allProfButtonHandler();
    }

    private MyButton createTileButton(String label, String iconPath) {
        ImageView iconView = new ImageView(new Image(Objects.requireNonNull(getClass().getResourceAsStream(iconPath))));
        iconView.setFitWidth(48);
        iconView.setFitHeight(48);

        MyButton button = new MyButton(label);
        button.setGraphic(iconView);
        button.setContentDisplay(ContentDisplay.TOP);
        button.setPrefSize(180, 120);
        button.setFont(Fonts.getFont(5));
        button.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15, 0, 5, 5));

        return button;
    }

    private void conceptionButtonHandler() {
        btnConception.setOnAction(event -> HoraireConceptionStage.getInstance().initialiseSteps());
    }

    private void perClasseButtonHandler() {
        btnPerClasse.setOnAction(event -> {
            try {
                if (FlyWeight.getFlyWeight(2).getValues().isEmpty()) {
                    new ErrorDialog("Aucune classe disponible", "Aucune classe n'a encore été enregistrée.", "Veuillez enregistrer les classes avant de consulter les horaires.").showAndWait();
                    event.consume();
                    return;
                }
                boolean hasStruct = FlyWeight.getFlyWeight(2).getValues().stream()
                        .map(Classe.class::cast)
                        .anyMatch(c -> c.getStruct_horaire().getValeur() != null && c.getStruct_horaire().getValeur() != 0);

                if (!hasStruct) {
                    new ErrorDialog("Aucun horaire disponible", "Aucune structure horaire n'a encore été définie pour les classes.", "Veuillez créer la structure horaire avant de consulter les horaires.").showAndWait();
                    event.consume();
                    return;
                }

                HoraireCoursClasseLeft leftPane = new HoraireCoursClasseLeft("Sélectionnez une classe pour voir son horaire", classe -> {
                    int id = classe.getId();
                    ScheduleView scheduleView = scheduleCachePerClasse.computeIfAbsent(id, key -> {
                        try {
                            HoraireCours horaire = (HoraireCours) FlyWeight.getFlyWeight(4).get(id);
                            ScheduleView sv = new ScheduleView(horaire);
                            sv.populate();
                            return sv;
                        } catch (DatabaseAccessException dae) {
                            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
                        } catch (TriggerException te) {
                            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                        }
                        return null;
                    });

                    if (scheduleView != null) {
                        ScrollPane scrollPane = new ScrollPane(new HoraireCoursClasseCenter(scheduleView));
                        scrollPane.setFitToWidth(true);
                        scrollPane.setFitToHeight(true);
                        scrollPane.setPadding(new Insets(20));
                        scrollPane.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
                        scrollPane.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15, 0, 5, 5));
                        MainStage.getInstance().setCenter(scrollPane);
                    }
                });

                leftPane.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15, 0, 5, 5));
                leftPane.setMaxWidth(MainStage.getInstance().getWidth() * 0.25);
                MainStage.getInstance().setLeft(leftPane);
            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
            }
        });
    }

    private void perProfButtonHandler() {
        btnPerProf.setOnAction(event -> {
            try {
                if (FlyWeight.getFlyWeight(3).getValues().isEmpty()) {
                    new ErrorDialog("Aucun enseignant disponible", "Aucun enseignant n'a encore été enregistré.", "Veuillez enregistrer les enseignants avant de consulter leurs horaires.").showAndWait();
                    event.consume();
                    return;
                }

                boolean hasStruct = FlyWeight.getFlyWeight(23).getValues().stream()
                        .map(StructHoraireCours.class::cast)
                        .anyMatch(s -> s.getProf().getValeur() != null && s.getProf().getValeur());

                if (!hasStruct) {
                    new ErrorDialog("Aucun horaire disponible", "Aucune structure horaire n'a encore été définie pour les enseignants.", "Veuillez créer la structure horaire avant de consulter les horaires.").showAndWait();
                    event.consume();
                    return;
                }

                HoraireCoursProfLeft leftPane = new HoraireCoursProfLeft("Sélectionnez un enseignant pour voir son horaire", prof -> {
                    int id = prof.getId();
                    ScheduleView scheduleView = scheduleCachePerProf.computeIfAbsent(id, key -> {
                        try {
                            HoraireCours horaire = (HoraireCours) FlyWeight.getFlyWeight(5).get(id);
                            ScheduleView sv = new ScheduleView(horaire);
                            sv.populate();
                            return sv;
                        } catch (DatabaseAccessException dae) {
                            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
                        } catch (TriggerException te) {
                            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                        }
                        return null;
                    });

                    if (scheduleView != null) {
                        ScrollPane scrollPane = new ScrollPane(new HoraireCoursClasseCenter(scheduleView));
                        scrollPane.setFitToWidth(true);
                        scrollPane.setFitToHeight(true);
                        scrollPane.setPadding(new Insets(20));
                        scrollPane.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
                        scrollPane.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15, 0, 5, 5));
                        MainStage.getInstance().setCenter(scrollPane);
                    }
                });

                leftPane.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15, 0, 5, 5));
                leftPane.setMaxWidth(MainStage.getInstance().getWidth() * 0.25);
                MainStage.getInstance().setLeft(leftPane);
            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
            }
        });
    }

    private void allClasseButtonHandler() {
        btnAllClasse.setOnAction(event -> {
            try {
                // Vérifier s'il y a des classes disponibles
                if (FlyWeight.getFlyWeight(FlyWeight.CLASSE).getValues().isEmpty()) {
                    ErrorDialog dialog = new ErrorDialog(
                            "Aucune classe disponible",
                            "Aucune classe n'a encore été créée.",
                            "Veuillez créer les classes avant de consulter les horaires."
                    );

                    dialog.showAndWait();
                    event.consume();
                    return;
                }
            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
                event.consume();
                return;
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                event.consume();
                return;
            }

            // Vérifier si au moins une classe a une structure horaire définie
            boolean noStructHoraire = true;
            try {
                for (BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.CLASSE).getValues()) {
                    Classe classe = (Classe) base;
                    Integer struct = classe.getStruct_horaire().getValeur();
                    if (struct != null && struct != 0) {
                        noStructHoraire = false;
                        break;
                    }
                }
            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
                event.consume();
                return;
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                event.consume();
                return;
            }

            if (noStructHoraire) {
                ErrorDialog dialog = new ErrorDialog(
                        "Aucun horaire disponible",
                        "Aucune structure horaire n'a encore été définie pour les classes.",
                        "Veuillez créer la structure horaire avant de consulter les horaires."
                );

                dialog.showAndWait();
                event.consume();
                return;
            }

            // Tout est bon : construire la vue globale
            VBox container = new VBox(30);
            container.setPadding(new Insets(20));
            container.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));

            try {
                for (BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.CLASSE).getValues()) {
                    Classe classe = (Classe) base;
                    Integer struct = classe.getStruct_horaire().getValeur();
                    if (struct != null && struct != 0) {
                        HoraireCours horaire = (HoraireCours) FlyWeight.getFlyWeight(FlyWeight.HORAIRE_CLASSE).get(classe.getId());
                        if (horaire != null) {
                            ScheduleView view = new ScheduleView(horaire);
                            view.populate();

                            container.getChildren().add(view);
                        }
                    }
                }
            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
            }

            ScrollPane scrollPane = new ScrollPane(container);
            scrollPane.setFitToWidth(true);
            scrollPane.setPadding(new Insets(10));
            scrollPane.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
            scrollPane.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15.0, 0.0, 5.0, 5.0));

            MainStage.getInstance().setLeft(null); // pas de leftPane ici
            MainStage.getInstance().setCenter(scrollPane);
        });
    }

    private void allProfButtonHandler() {
        btnAllProf.setOnAction(event -> {
            try {
                // Vérifier s'il y a des professeurs disponibles
                if (FlyWeight.getFlyWeight(FlyWeight.PROF).getValues().isEmpty()) {
                    ErrorDialog dialog = new ErrorDialog(
                            "Aucun professeur disponible",
                            "Aucun enseignant n'a encore été créé.",
                            "Veuillez créer les enseignants avant de consulter les horaires."
                    );

                    dialog.showAndWait();
                    event.consume();
                    return;
                }
            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
                event.consume();
                return;
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                event.consume();
                return;
            }

            // Vérifier s'il y a une structure horaire pour les professeurs
            boolean noStructHoraire = true;
            try {
                for (BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.STRUCT_HORAIRE_COURS).getValues()) {
                    StructHoraireCours struct = (StructHoraireCours) base;
                    if (struct.getProf().getValeur() != null && struct.getProf().getValeur()) {
                        noStructHoraire = false;
                        break;
                    }
                }
            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
                event.consume();
                return;
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                event.consume();
                return;
            }

            if (noStructHoraire) {
                ErrorDialog dialog = new ErrorDialog(
                        "Aucun horaire disponible",
                        "Aucune structure horaire n'a encore été définie pour les enseignants.",
                        "Veuillez créer la structure horaire avant de consulter les horaires."
                );

                dialog.showAndWait();
                event.consume();
                return;
            }

            // Tout est bon : construire la vue globale
            VBox container = new VBox(30);
            container.setPadding(new Insets(20));
            container.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));

            try {
                for (BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.PROF).getValues()) {
                    Prof prof = (Prof) base;
                    HoraireCours horaire = (HoraireCours) FlyWeight.getFlyWeight(FlyWeight.HORAIRE_PROF).get(prof.getId());

                    if (horaire != null) {
                        ScheduleView view = new ScheduleView(horaire);
                        view.populate();

                        container.getChildren().add(view);
                    }
                }
            } catch (DatabaseAccessException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
                return;
            } catch (TriggerException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
                return;
            }

            ScrollPane scrollPane = new ScrollPane(container);
            scrollPane.setFitToWidth(true);
            scrollPane.setPadding(new Insets(10));
            scrollPane.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
            scrollPane.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15.0, 0.0, 5.0, 5.0));

            MainStage.getInstance().setLeft(null); // pas de leftPane ici
            MainStage.getInstance().setCenter(scrollPane);
        });
    }

    public MyButton getBtnConception() {
        return btnConception;
    }

    public MyButton getBtnAllClasse() {
        return btnAllClasse;
    }

    public MyButton getBtnAllProf() {
        return btnAllProf;
    }

    public MyButton getBtnPerClasse() {
        return btnPerClasse;
    }

    public MyButton getBtnPerProf() {
        return btnPerProf;
    }
}