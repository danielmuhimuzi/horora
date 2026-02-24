package dribblesoft.application.stages;


import dribblesoft.application.creationHoraireSurveillance.*;
import dribblesoft.application.hsStepNavigationHandler.*;
import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.utilities.Backgrounds;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.layout.Background;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.util.Map;
import java.util.TreeMap;

public class SurveillanceExamenConceptionStage extends Stage {

    private final int session;
    private final BorderPane root;
    private final Map<Integer, HoraireConceptionStage.StepConfig> steps = new TreeMap<>();
    private int currentStepIndex = 1;

    private final MyButton btnPrecedent = new MyButton("Précédent");
    private final MyButton btnSuivant = new MyButton("Suivant");
    private final MyButton btnDemarrer = new MyButton("Démarrer");
    private final MyButton btnTerminer = new MyButton("Terminer");
    private final Label title = new Label();
    private final HBox buttonBox;
    private HoraireConceptionStage.StepConfig lastStepShown;

    private static SurveillanceExamenConceptionStage instanceS1;
    private static SurveillanceExamenConceptionStage instanceS2;

    private SurveillanceExamenConceptionStage(int session) {
        this.session = session;
        this.setTitle(session == 1 ? "Conception de l'horaire de surveillance du 1er semestre"
                : "Conception de l'horaire de surveillance du second semestre");
        this.getIcons().add(new Image("/application/icons/logo_horora_titlebar.png"));

        this.setOnCloseRequest(e -> {
            instanceS1 = null;
            instanceS2 = null;
        });

        this.root = new BorderPane();
        this.root.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.root.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15, 0, 5, 5));

        Scene scene = new Scene(this.root, getScreenWidth() * 0.85, getScreenHeight() * 0.85);
        this.setScene(scene);

        HBox titleBox = new HBox(title);
        titleBox.setAlignment(Pos.CENTER);
        titleBox.setPadding(new Insets(7, 0, 5, 0));
        this.title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        this.root.setTop(titleBox);

        this.initModality(Modality.APPLICATION_MODAL);
        this.centerOnScreen();

        this.buttonBox = new HBox(50);
        this.buttonBox.setPadding(new Insets(10));
        this.buttonBox.setAlignment(Pos.CENTER);
        this.root.setBottom(buttonBox);

        this.btnPrecedent.setOnAction(e -> this.goToPreviousStep());

        this.show();
        Platform.runLater(this::initializeFirstStep);
    }

    public static SurveillanceExamenConceptionStage getInstanceS1() {
        if (instanceS1 == null) {
            instanceS1 = new SurveillanceExamenConceptionStage(1);
        }
        return instanceS1;
    }

    public static SurveillanceExamenConceptionStage getInstanceS2() {
        if (instanceS2 == null) {
            instanceS2 = new SurveillanceExamenConceptionStage(2);
        }
        return instanceS2;
    }

    public void initialiseSteps() {
        initializeSecondStep();
        initializeThirdStep();
        initializeFourthStep();
        initializeFifthStep();
    }

    private double getScreenWidth() {
        return Screen.getPrimary().getVisualBounds().getWidth();
    }

    private double getScreenHeight() {
        return Screen.getPrimary().getVisualBounds().getHeight();
    }

    private void showStep(HoraireConceptionStage.StepConfig step) {
        this.root.setCenter(step.getContent());
        this.title.setText(step.getTitle() != null ? step.getTitle() : "");

        if (this.lastStepShown != null) {
            for (EventHandler<ActionEvent> f : lastStepShown.getEventFilters())
                btnSuivant.removeEventFilter(ActionEvent.ACTION, f);
            for (EventHandler<ActionEvent> h : lastStepShown.getEventHandlers())
                btnSuivant.removeEventHandler(ActionEvent.ACTION, h);
        }

        if (step.useDefaultButtons()) {
            for (EventHandler<ActionEvent> f : step.getEventFilters())
                btnSuivant.addEventFilter(ActionEvent.ACTION, f);
            for (EventHandler<ActionEvent> h : step.getEventHandlers())
                btnSuivant.addEventHandler(ActionEvent.ACTION, h);
        } else if (step.getCustomButton() != null) {
            for (EventHandler<ActionEvent> f : step.getEventFilters())
                step.getCustomButton().addEventFilter(ActionEvent.ACTION, f);
            for (EventHandler<ActionEvent> h : step.getEventHandlers())
                step.getCustomButton().addEventHandler(ActionEvent.ACTION, h);
        }

        lastStepShown = step;
        buttonBox.getChildren().clear();

        if (step.useDefaultButtons()) {
            buttonBox.getChildren().addAll(btnPrecedent, btnSuivant);
            HBox.setMargin(btnPrecedent, new Insets(0, 5, 0, 5));
            HBox.setMargin(btnSuivant, new Insets(0, 5, 0, 5));
        } else if (step.getCustomButton() != null) {
            buttonBox.getChildren().add(step.getCustomButton());
            HBox.setMargin(step.getCustomButton(), new Insets(0, 5, 0, 5));
        }
    }

    public void goToNextStep() {
        for (int i = currentStepIndex + 1; i <= steps.size(); i++) {
            if (steps.get(i).isToShow()) {
                currentStepIndex = i;
                showStep(steps.get(i));
                return;
            }
        }
    }

    public void goToPreviousStep() {
        for (int i = currentStepIndex - 1; i > 0; i--) {
            if (steps.get(i).isToShow()) {
                currentStepIndex = i;
                showStep(steps.get(i));
                return;
            }
        }
    }

    @Override
    public void close() {
        instanceS1 = null;
        instanceS2 = null;
        super.close();
    }

    private void initializeFirstStep() {
        SurvEAvertissement content = new SurvEAvertissement();
        HoraireConceptionStage.StepConfig step = new HoraireConceptionStage.StepConfig(content);
        step.setTitle("Étape 1 : Avertissement et instructions initiales");
        step.setToShow(true);
        step.setUseDefaultButtons(false);
        step.setCustomButton(btnSuivant);
        step.getEventHandlers().add(new HSGoToNextStepHandler(session));
        steps.put(1, step);
        showStep(step);
    }

    private void initializeSecondStep() {
        AssignerNbrSurvAuxSalles content = new AssignerNbrSurvAuxSalles();
        HoraireConceptionStage.StepConfig step = new HoraireConceptionStage.StepConfig(content);
        step.setTitle("Étape 2 : Nombre de surveillants par salle d'examen");
        step.setToShow(true);
        step.setUseDefaultButtons(true);
        step.getEventHandlers().add(new UpdateNbrSallesHandler(content));
        step.getEventHandlers().add(new HSGoToNextStepHandler(session));
        steps.put(2, step);
    }

    private void initializeThirdStep() {
        CSurveillantFull content = new CSurveillantFull();
        HoraireConceptionStage.StepConfig step = new HoraireConceptionStage.StepConfig(content);
        step.setTitle("Étape 3 : Enregistrement des surveillants d'examen");
        step.setToShow(true);
        step.setUseDefaultButtons(true);
        step.getEventFilters().add(new HSNbrSurveillantsFilter(content.getSurveillantsListProf()));
        step.getEventHandlers().add(new HSInsertionSurveillantsHandler(content.getSurveillantsListProf(), session));
        step.getEventHandlers().add(new HSGoToNextStepHandler(session));
        steps.put(3, step);
    }

    private void initializeFourthStep() {
        HSLancementHoraire content = new HSLancementHoraire();
        HoraireConceptionStage.StepConfig step = new HoraireConceptionStage.StepConfig(content);
        step.setTitle("Étape 4 : Lancement de la génération de l'horaire de surveillance");
        step.setToShow(true);
        step.setUseDefaultButtons(false);
        step.setCustomButton(btnDemarrer);
        step.getEventHandlers().add(new HSStepLaunchSurvHandler(content, session));
        step.getEventHandlers().add(new HSGoToNextStepHandler(session));
        steps.put(4, step);
    }

    private void initializeFifthStep() {
        HSBilanExecution content = new HSBilanExecution();
        HoraireConceptionStage.StepConfig step = new HoraireConceptionStage.StepConfig(content);
        step.setTitle("Étape 5 : Bilan de la génération de l'horaire de surveillance");
        step.setUseDefaultButtons(false);
        step.setCustomButton(btnTerminer);
        step.getEventHandlers().add(event -> btnTerminer.setDisable(true));
        step.getEventHandlers().add(new HSEnregistrementHoraireHandler(content, session));
        step.getEventHandlers().add(event -> this.close());
        steps.put(5, step);
    }
}