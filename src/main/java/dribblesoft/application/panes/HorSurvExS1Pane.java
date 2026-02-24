package dribblesoft.application.panes;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.Utility.SessionExamen;
import dribblesoft.DataRepresntation.horaireExamen.HoraireExamenClasse;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.ErrorDialog;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.stages.MainStage;
import dribblesoft.application.stages.SurveillanceExamenConceptionStage;
import dribblesoft.application.surveillanceScheduleViewNew.SurvScheduleView;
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
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import java.util.Objects;

public class HorSurvExS1Pane extends VBox {
    private final int session;
    private final MyButton btnCreation;
    private final MyButton btnVisualiser;

    public HorSurvExS1Pane() {
        this.session = 1;

        setSpacing(80.0);
        setPadding(new Insets(70.0));
        setAlignment(Pos.CENTER);
        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15.0, 0.0, 5.0, 5.0));

        Label title = new Label("Horaire de surveillance des examens / Premier semestre");
        title.setFont(Fonts.getFont(1));
        getChildren().add(title);

        HBox buttonBox = new HBox(60.0);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setBackground(Background.EMPTY);
        getChildren().add(buttonBox);

        this.btnCreation = createTileButton("Création des surveillants\net de l'horaire", "/application/icons/surv_creation.png");
        this.btnVisualiser = createTileButton("Voir l'horaire\nde surveillance", "/application/icons/surv_voir.png");

        btnCreationHandler();
        btnVisualiserHandler();

        buttonBox.getChildren().addAll(btnCreation, btnVisualiser);
    }

    private MyButton createTileButton(String label, String iconPath) {
        Image icon = new Image(Objects.requireNonNull(getClass().getResourceAsStream(iconPath)));
        ImageView iconView = new ImageView(icon);
        iconView.setFitWidth(48.0);
        iconView.setFitHeight(48.0);

        MyButton button = new MyButton(label);
        button.setGraphic(iconView);
        button.setContentDisplay(ContentDisplay.TOP);
        button.setPrefSize(180.0, 120.0);
        button.setFont(Fonts.getFont(5));
        button.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15.0, 0.0, 5.0, 5.0));

        return button;
    }

    private void btnCreationHandler() {
        this.btnCreation.setOnAction(event -> {
            SurveillanceExamenConceptionStage instance = SurveillanceExamenConceptionStage.getInstanceS1();
            instance.initialiseSteps();
        });
    }

    private void btnVisualiserHandler() {
        this.btnVisualiser.setOnAction(event -> {
            try {
                if (FlyWeight.getFlyWeight(24).getValues().isEmpty()) {
                    new ErrorDialog("Aucun surveillant disponible",
                            "Aucun surveillant n'a encore été enregistré.",
                            "Veuillez enregistrer des surveillants avant de consulter l'horaire de surveillance.").showAndWait();
                    event.consume();
                    return;
                }

                if (FlyWeight.getFlyWeight(12).getValues().isEmpty()) {
                    new ErrorDialog("Aucune salle d'examens disponible",
                            "Aucune salle d'examen n'a encore été créée.",
                            "Veuillez créer des salles d'examen avant de consulter l'horaire de surveillance.").showAndWait();
                    event.consume();
                    return;
                }

                int flyweightKey = (session == SessionExamen.PREMIER_SEMESTRE) ? FlyWeight.HORAIRE_EX_CL_S1 : FlyWeight.HORAIRE_EX_CL_S2;
                boolean noStructHoraire = true;

                for (BaseDataModel base : FlyWeight.getFlyWeight(flyweightKey).getValues()) {
                    HoraireExamenClasse horaire = (HoraireExamenClasse) base;
                    if (horaire.getStruct() != null && horaire.getStruct().getId() != 0) {
                        noStructHoraire = false;
                        break;
                    }
                }

                if (noStructHoraire) {
                    new ErrorDialog("Aucun horaire d'examens disponible",
                            "Aucune structure pour l'horaire des examens n'a encore été définie.",
                            "Veuillez générer les horaires des examens avant de consulter l'horaire de surveillance.").showAndWait();
                    event.consume();
                    return;
                }

                SurvScheduleView survPane = new SurvScheduleView(this.session);
                survPane.setBackground(new Background(new BackgroundFill(Color.WHITE, CornerRadii.EMPTY, Insets.EMPTY)));

                ScrollPane scroll = new ScrollPane(survPane);
                scroll.setFitToWidth(true);
                scroll.setFitToHeight(true);
                scroll.setPannable(true);
                scroll.setBackground(new Background(new BackgroundFill(Color.WHITE, CornerRadii.EMPTY, Insets.EMPTY)));
                scroll.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15.0, 0.0, 5.0, 5.0));

                MainStage.getInstance().setLeft(null);
                MainStage.getInstance().setCenter(scroll);

            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
            }
        });
    }

    public MyButton getBtnCreation() {
        return btnCreation;
    }

    public MyButton getBtnVisualiser() {
        return btnVisualiser;
    }

    public int getSession() {
        return session;
    }
}