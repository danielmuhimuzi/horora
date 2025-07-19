package dribblesoft.application.panes;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.horaireExamen.HoraireExamenClasse;
import dribblesoft.DataRepresntation.horaireExamen.HoraireExamenProf;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.ErrorDialog;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.examScheduleView.ExamenScheduleView;
import dribblesoft.application.menuDocuments.HoraireCoursClasseLeft;
import dribblesoft.application.menuDocuments.HoraireCoursProfLeft;
import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.stages.HoraireExamenConceptionStage;
import dribblesoft.application.stages.MainStage;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.application.utilities.Fonts;
import dribblesoft.flyWeight.FlyWeight;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import java.util.Objects;

public class HoraireExamS2MenuPane extends VBox {
    private final int session;
    private final MyButton btnConception;
    private final MyButton btnAllClasse;
    private final MyButton btnAllProf;
    private final MyButton btnPerClasse;
    private final MyButton btnPerProf;

    public HoraireExamS2MenuPane() {
        this.session = 2;
        this.setSpacing(80.0);
        this.setPadding(new Insets(70.0));
        this.setAlignment(Pos.CENTER);
        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15, 0, 5, 5));

        Label title = new Label("Horaire des examens du deuxième semestre");
        title.setFont(Fonts.getFont(1));
        this.getChildren().add(title);

        HBox buttonBox = new HBox(60.0);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setBackground(Background.EMPTY);
        this.getChildren().add(buttonBox);

        this.btnConception = createTileButton("Conception de l'horaire", "/application/icons/conception_hor_cours.png");
        this.btnAllClasse = createTileButton("Vue globale de tous les\nhoraires des classes", "/application/icons/hor_cours_tous_classes.png");
        this.btnAllProf = createTileButton("Vue globale de tous les\nhoraires des enseignants", "/application/icons/hor_cours_tous_classes.png");
        this.btnPerClasse = createTileButton("Afficher classe par classe", "/application/icons/hor_cours_par_classe.png");
        this.btnPerProf = createTileButton("Afficher enseignant\npar enseignant", "/application/icons/hor_cours_par_prof.png");

        buttonBox.getChildren().addAll(btnConception, btnPerClasse, btnPerProf, btnAllClasse, btnAllProf);

        setupHandlers();
    }

    private MyButton createTileButton(String label, String iconPath) {
        Image icon = new Image(Objects.requireNonNull(getClass().getResourceAsStream(iconPath)));
        ImageView iconView = new ImageView(icon);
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

    private void setupHandlers() {
        btnConception.setOnAction(e -> HoraireExamenConceptionStage.getInstanceS2().initialiseSteps());

        btnPerClasse.setOnAction(e -> {
            if (isEmpty(2, "classe", "classes", e)) return;
            if (noHoraireStructure(session == 1 ? 8 : 9, "classes", e)) return;
            HoraireCoursClasseLeft left = new HoraireCoursClasseLeft("Sélectionnez une classe pour voir son horaire d'examen", classe -> {
                try {
                    ExamenScheduleView view = new ExamenScheduleView(new HoraireExamenClasse(classe.getId(), session));
                    MainStage.getInstance().setCenter(wrap(view));
                } catch (Exception ex) {
                    handle(ex);
                }
            });
            setLeft(left);
        });

        btnPerProf.setOnAction(e -> {
            if (isEmpty(3, "enseignant", "enseignants", e)) return;
            if (noHoraireStructure(session == 1 ? 10 : 11, "enseignants", e)) return;
            HoraireCoursProfLeft left = new HoraireCoursProfLeft("Sélectionnez un enseignant pour voir son horaire d'examen", prof -> {
                try {
                    ExamenScheduleView view = new ExamenScheduleView(new HoraireExamenProf(prof.getId(), session));
                    MainStage.getInstance().setCenter(wrap(view));
                } catch (Exception ex) {
                    handle(ex);
                }
            });
            setLeft(left);
        });

        btnAllClasse.setOnAction(e -> {
            if (isEmpty(2, "classe", "classes", e)) return;
            if (noHoraireStructure(session == 1 ? 8 : 9, "classes", e)) return;
            VBox box = new VBox(30);
            box.setAlignment(Pos.CENTER);
            box.setPadding(new Insets(20));
            box.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
            try {
                for (BaseDataModel base : FlyWeight.getFlyWeight(session == 1 ? 8 : 9).getValues()) {
                    HoraireExamenClasse h = (HoraireExamenClasse) base;
                    if (h.getStruct() != null && h.getStruct().getId() != 0) {
                        box.getChildren().add(new ExamenScheduleView(h));
                    }
                }
                MainStage.getInstance().setLeft(null);
                MainStage.getInstance().setCenter(wrap(box));
            } catch (Exception ex) {
                handle(ex);
            }
        });

        btnAllProf.setOnAction(e -> {
            if (isEmpty(3, "enseignant", "enseignants", e)) return;
            if (noHoraireStructure(session == 1 ? 10 : 11, "enseignants", e)) return;
            VBox box = new VBox(30);
            box.setAlignment(Pos.CENTER);
            box.setPadding(new Insets(20));
            box.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
            try {
                for (BaseDataModel base : FlyWeight.getFlyWeight(session == 1 ? 10 : 11).getValues()) {
                    HoraireExamenProf h = (HoraireExamenProf) base;
                    if (h.getStruct() != null && h.getStruct().getId() != 0) {
                        box.getChildren().add(new ExamenScheduleView(h));
                    }
                }
                MainStage.getInstance().setLeft(null);
                MainStage.getInstance().setCenter(wrap(box));
            } catch (Exception ex) {
                handle(ex);
            }
        });
    }

    private boolean isEmpty(int flyKey, String singular, String plural, javafx.event.Event e) {
        try {
            if (FlyWeight.getFlyWeight(flyKey).getValues().isEmpty()) {
                new ErrorDialog("Aucun " + singular + " disponible",
                        "Aucun " + singular + " n'a encore été enregistré.",
                        "Veuillez enregistrer les " + plural + " avant de consulter les horaires.").showAndWait();
                e.consume();
                return true;
            }
        } catch (Exception ex) {
            handle(ex);
            return true;
        }
        return false;
    }

    private boolean noHoraireStructure(int flyKey, String type, javafx.event.Event e) {
        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(flyKey).getValues()) {
                if ((base instanceof HoraireExamenClasse h && h.getStruct() != null && h.getStruct().getId() != 0) ||
                        (base instanceof HoraireExamenProf p && p.getStruct() != null && p.getStruct().getId() != 0)) {
                    return false;
                }
            }
        } catch (Exception ex) {
            handle(ex);
            return true;
        }
        new ErrorDialog("Aucun horaire d'examen disponible",
                "Aucune structure d'horaire d'examen n'a encore été définie pour les " + type + ".",
                "Veuillez créer la structure d'horaire d'examen avant de consulter les horaires.").showAndWait();
        e.consume();
        return true;
    }

    private void setLeft(Region left) {
        left.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15, 0, 5, 5));
        left.setMaxWidth(MainStage.getInstance().getWidth() * 0.25);
        MainStage.getInstance().setLeft(left);
    }

    private ScrollPane wrap(Node node) {
        ScrollPane scroll = new ScrollPane(node);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.setPadding(new Insets(20));
        scroll.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        scroll.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15, 0, 5, 5));
        return scroll;
    }

    private void handle(Exception e) {
        if (e instanceof DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } else if (e instanceof TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        } else {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
        }
    }

    public MyButton getBtnConception() {
        return btnConception;
    }

    public MyButton getBtnAllClasse() {
        return btnAllClasse;
    }

    public MyButton getBtnPerClasse() {
        return btnPerClasse;
    }

    public MyButton getBtnPerProf() {
        return btnPerProf;
    }

    public int getSession() {
        return session;
    }
}