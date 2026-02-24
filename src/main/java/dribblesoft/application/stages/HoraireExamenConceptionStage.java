package dribblesoft.application.stages;

import dribblesoft.application.creationHoraireExamen.*;
import dribblesoft.application.heStepNavigationHandler.*;
import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.horaireExamenAlgorithms.HEADirector;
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

public class HoraireExamenConceptionStage extends Stage {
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
    private HEADirector director;
    private HoraireConceptionStage.StepConfig lastStepShown;
    private static HoraireExamenConceptionStage instanceS1;
    private static HoraireExamenConceptionStage instanceS2;

    private HoraireExamenConceptionStage(int session) {
        this.session = session;
        this.setTitle(session == 1 ? "Conception de l'horaire des examens du 1er semestre" : "Conception de l'horaire des examens du second semestre");
        this.getIcons().add(new Image("/application/icons/logo_horora_titlebar.png"));
        this.setOnCloseRequest(e -> {
            instanceS1 = null;
            instanceS2 = null;
        });

        this.root = new BorderPane();
        this.root.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.root.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15.0, 0.0, 5.0, 5.0));

        double width = 0.85 * getScreenWidth();
        double height = 0.85 * getScreenHeight();
        this.setScene(new Scene(this.root, width, height));

        HBox titleBox = new HBox(this.title);
        titleBox.setAlignment(Pos.CENTER);
        titleBox.setPadding(new Insets(7, 0, 5, 0));
        this.root.setTop(titleBox);
        this.title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        this.initModality(Modality.APPLICATION_MODAL);
        this.centerOnScreen();

        this.buttonBox = new HBox(50);
        this.buttonBox.setPadding(new Insets(10));
        this.buttonBox.setAlignment(Pos.CENTER);
        this.root.setBottom(this.buttonBox);

        this.btnPrecedent.setOnAction(e -> goToPreviousStep());

        this.show();
        Platform.runLater(this::initializeFirstStep);
    }

    public static HoraireExamenConceptionStage getInstanceS1() {
        if (instanceS1 == null) instanceS1 = new HoraireExamenConceptionStage(1);
        return instanceS1;
    }

    public static HoraireExamenConceptionStage getInstanceS2() {
        if (instanceS2 == null) instanceS2 = new HoraireExamenConceptionStage(2);
        return instanceS2;
    }

    public void initialiseSteps() {
        initializeSecondStep();
        initializeThirdStep();
        initializeFourthStep();
        initializeFifthStep();
        initializeSixthStep();
        initializeSeventhStep();
    }

    private double getScreenWidth() {
        return Screen.getPrimary().getVisualBounds().getWidth();
    }

    private double getScreenHeight() {
        return Screen.getPrimary().getVisualBounds().getHeight();
    }

    private void showStep(HoraireConceptionStage.StepConfig step) {
        root.setCenter(step.getContent());
        title.setText(step.getTitle() != null ? step.getTitle() : "");

        if (lastStepShown != null) {
            for (EventHandler<ActionEvent> filter : lastStepShown.getEventFilters()) {
                btnSuivant.removeEventFilter(ActionEvent.ACTION, filter);
            }
            for (EventHandler<ActionEvent> handler : lastStepShown.getEventHandlers()) {
                btnSuivant.removeEventHandler(ActionEvent.ACTION, handler);
            }
        }

        if (step.useDefaultButtons()) {
            for (EventHandler<ActionEvent> filter : step.getEventFilters()) {
                btnSuivant.addEventFilter(ActionEvent.ACTION, filter);
            }
            for (EventHandler<ActionEvent> handler : step.getEventHandlers()) {
                btnSuivant.addEventHandler(ActionEvent.ACTION, handler);
            }
        } else if (step.getCustomButton() != null) {
            for (EventHandler<ActionEvent> filter : step.getEventFilters()) {
                step.getCustomButton().addEventFilter(ActionEvent.ACTION, filter);
            }
            for (EventHandler<ActionEvent> handler : step.getEventHandlers()) {
                step.getCustomButton().addEventHandler(ActionEvent.ACTION, handler);
            }
        }

        lastStepShown = step;
        buttonBox.getChildren().clear();

        if (step.useDefaultButtons()) {
            buttonBox.getChildren().addAll(btnPrecedent, btnSuivant);
        } else if (step.getCustomButton() != null) {
            buttonBox.getChildren().add(step.getCustomButton());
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

    private void initializeFirstStep() {
        HEContrainteExamenCreationContent content = new HEContrainteExamenCreationContent();
        HoraireConceptionStage.StepConfig step = new HoraireConceptionStage.StepConfig(content);
        step.setTitle("Étape 1 : contraintes liées aux examens");
        step.setToShow(true);
        step.setUseDefaultButtons(false);
        step.setCustomButton(btnSuivant);

        step.getEventHandlers().add(new HEContrainteExamenSaveHandler());
        step.getEventHandlers().add(new HEGoToNextStepHandler(session));
        showStep(step);
        steps.put(1, step);
    }

    private void initializeSecondStep() {
        HEParallelContent content = new HEParallelContent();
        HoraireConceptionStage.StepConfig step = new HoraireConceptionStage.StepConfig(content);
        step.setTitle("Étape 2 : Groupes des cours parallèles");
        step.setToShow(true);
        step.getEventFilters().add(new HEPreventIfUnsavedParallel(content, session));
        step.getEventHandlers().add(new HEGoToNextStepHandler(session));
        steps.put(2, step);
    }

    private void initializeThirdStep() {
        HENombreMoutures content = new HENombreMoutures(session);
        HoraireConceptionStage.StepConfig step = new HoraireConceptionStage.StepConfig(content);
        step.setTitle("Étape 3 : Choix du nombre de moutures d'horaires");
        step.setToShow(true);
        step.getEventHandlers().add(e -> {
            int nbr = content.getNbrOfStruct();
            HECreationMoutureContent step4 = (HECreationMoutureContent) steps.get(4).getContent();
            step4.adaptedStart(nbr);
        });
        step.getEventHandlers().add(new HEGoToNextStepHandler(session));
        steps.put(3, step);
    }

    private void initializeFourthStep() {
        HECreationMoutureContent content = new HECreationMoutureContent(session);
        HoraireConceptionStage.StepConfig step = new HoraireConceptionStage.StepConfig(content);
        step.setTitle("Étape 4 : Création des moutures");
        step.setToShow(true);
        step.getEventFilters().add(new HEMoutureAssignmentFilter(session));
        step.getEventHandlers().add(new HEUpdateStructHandler(content));
        step.getEventHandlers().add(new HEInsertAssStructExHandler(session));
        step.getEventHandlers().add(new HECreateProfStructHandler(session, content));
        step.getEventHandlers().add(e -> {
            HEVerificationClasseContent verif = (HEVerificationClasseContent) steps.get(5).getContent();
            if (!verif.needToStart()) {
                steps.get(5).setToShow(false);
            } else {
                verif.start();
                steps.get(5).setToShow(true);
            }
        });
        step.getEventHandlers().add(new HEGoToNextStepHandler(session));
        steps.put(4, step);
    }

    private void initializeFifthStep() {
        HEVerificationClasseContent content = new HEVerificationClasseContent(session);
        HoraireConceptionStage.StepConfig step = new HoraireConceptionStage.StepConfig(content);
        step.setTitle("Étape 5 : Vérification de la conformité des structures des horaires des examens");
        step.getEventFilters().add(new HEStep5CompletionFilter(content));
        step.getEventHandlers().add(new HEGoToNextStepHandler(session));
        steps.put(5, step);
    }

    private void initializeSixthStep() {
        HELancementHoraire content = new HELancementHoraire();
        HoraireConceptionStage.StepConfig step = new HoraireConceptionStage.StepConfig(content);
        step.setTitle("Étape 6 : Lancement de l'algorithme");
        step.setUseDefaultButtons(false);
        step.setCustomButton(btnDemarrer);
        step.getEventHandlers().add(e -> btnDemarrer.setDisable(true));
        step.getEventHandlers().add(new HEStepLaunchScheduleHandler(content, session));
        step.getEventHandlers().add(new HEGoToNextStepHandler(session));
        steps.put(6, step);
    }

    private void initializeSeventhStep() {
        HEBilanExecution content = new HEBilanExecution();
        HoraireConceptionStage.StepConfig step = new HoraireConceptionStage.StepConfig(content);
        step.setTitle("Bilan de la génération de l'horaire");
        step.setUseDefaultButtons(false);
        step.setCustomButton(btnTerminer);
        step.getEventHandlers().add(e -> btnTerminer.setDisable(true));
        step.getEventHandlers().add(new HEEnregistrementHoraireHandler(content, session));
        step.getEventHandlers().add(e -> this.close());
        steps.put(7, step);
    }

    @Override
    public void close() {
        instanceS1 = null;
        instanceS2 = null;
        super.close();
    }

    public HEADirector getDirector() {
        return director;
    }

    public void setDirector(HEADirector director) {
        this.director = director;
    }
}