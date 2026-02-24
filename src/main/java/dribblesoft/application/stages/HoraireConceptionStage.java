package dribblesoft.application.stages;

import dribblesoft.application.creationHoraireCours.*;
import dribblesoft.application.hcStepsNavigationHandler.*;
import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.horaireCoursAlgorithms.HCADirector;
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
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.util.*;

public class HoraireConceptionStage extends Stage {
    private static HoraireConceptionStage instance;
    private final BorderPane root;
    private final Map<Integer, StepConfig> steps = new TreeMap<>();
    private int currentStepIndex = 1;
    private final MyButton btnPrecedent = new MyButton("Précédent");
    private final MyButton btnSuivant = new MyButton("Suivant");
    private final MyButton btnDemarrer = new MyButton("Démarrer");
    private final MyButton btnTerminer = new MyButton("Terminer");
    private final Label title = new Label();
    private final HBox buttonBox;
    private StepConfig lastStepShown;
    private HCADirector hcADirector;

    private HoraireConceptionStage() {
        this.setTitle("Conception de l'horaire des cours");
        this.getIcons().add(new Image("/application/icons/logo_horora_titlebar.png"));
        this.setOnCloseRequest(e -> instance = null);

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

    public static HoraireConceptionStage getInstance() {
        if (instance == null) {
            instance = new HoraireConceptionStage();
        }
        return instance;
    }

    public Map<Integer, StepConfig> getSteps() {
        return steps;
    }

    public void initialiseSteps() {
        initializeSecondStep();
        initializeThirdStep();
        initializeFourthStep();
        initializeFifthStep();
        initializeSixthStep();
        initializeSeventhStep();
        initializeEighthStep();
        initializeNinthStep();
        initializeEleventhStep();
        initializeTenthStep();
    }

    private double getScreenWidth() {
        return Screen.getPrimary().getVisualBounds().getWidth();
    }

    private double getScreenHeight() {
        return Screen.getPrimary().getVisualBounds().getHeight();
    }

    private void showStep(StepConfig step) {
        root.setCenter(step.getContent());
        title.setText(Optional.ofNullable(step.getTitle()).orElse(""));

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
        HCContrainteCoursContent content = new HCContrainteCoursContent();
        StepConfig step = new StepConfig(content);
        step.setTitle("Étape 1 : volume horaire des cours");
        step.setToShow(true);
        step.setUseDefaultButtons(false);
        step.setCustomButton(btnSuivant);
        step.getEventHandlers().add(new HCContrainteCoursSaveHandler());
        step.getEventHandlers().add(new GoToNextStepHandler());
        showStep(step);
        steps.put(1, step);
    }

    private void initializeSecondStep() {
        HCTroncCommunContent content = new HCTroncCommunContent();
        StepConfig step = new StepConfig(content);
        step.setTitle("Étape 2 : Groupes de tronc commun");
        step.setToShow(true);
        step.getEventFilters().add(new HCPreventIfUnsavedTroncCommun(content));
        step.getEventHandlers().add(new GoToNextStepHandler());
        steps.put(2, step);
    }

    private void initializeThirdStep() {
        HCNbrDeMoutures content = new HCNbrDeMoutures();
        StepConfig step = new StepConfig(content);
        step.setTitle("Étape 3 : Choix du nombre de moutures d'horaires");
        step.setToShow(true);
        step.getEventFilters().add(new HCStructInDataBaseFilter(content));
        step.getEventHandlers().add(e -> {
            steps.get(4).setToShow(!content.isUsingExistingStructs());
        });
        step.getEventHandlers().add(e -> {
            if (!content.isUsingExistingStructs()) {
                int nbr = content.getNbrOfStruct();
                HCCreationMouture step4Content = (HCCreationMouture) steps.get(4).getContent();
                step4Content.adaptedStart(nbr);
            }
        });
        step.getEventHandlers().add(new GoToNextStepHandler());
        steps.put(3, step);
    }

    private void initializeFourthStep() {
        HCCreationMouture content = new HCCreationMouture();
        StepConfig step = new StepConfig(content);
        step.setTitle("Étape 4 : Création des moutures");
        step.setToShow(true);
        step.getEventFilters().add(new HCMoutureAssignmentFilter()); // Initialisation de HCADirector
        step.getEventHandlers().add(new HCUpdateClassesStructHandler());
        step.getEventHandlers().add(new HCCreateProfStructHandler(content));
        step.getEventHandlers().add(new GoToNextStepHandler());
        steps.put(4, step);
    }

    private void initializeFifthStep() {
        HCIndispoClasseContent content = new HCIndispoClasseContent();
        content.init();
        StepConfig step = new StepConfig(content);
        step.setTitle("Étape 5 : Indisponibilités des classes");
        step.setToShow(true);
        step.getEventHandlers().add(new HCInsertIndIndispoClass(content));
        step.getEventHandlers().add(e -> {
            HCVerificationClasseContent nextContent = (HCVerificationClasseContent) steps.get(6).getContent();
            if (!nextContent.needToStart()) {
                steps.get(6).setToShow(false);
            } else {
                nextContent.start();
                steps.get(6).setToShow(true);
            }
        });
        step.getEventHandlers().add(new GoToNextStepHandler());
        steps.put(5, step);
    }

    private void initializeSixthStep() {
        HCVerificationClasseContent content = new HCVerificationClasseContent();
        StepConfig step = new StepConfig(content);
        step.setTitle("Étape 6 : Vérification des charges horaires des classes");
        step.getEventFilters().add(new HCStep6CompletionFilter(content));
        step.getEventHandlers().add(new GoToNextStepHandler());
        steps.put(6, step);
    }

    private void initializeSeventhStep() {
        HCIndispoProfContent content = new HCIndispoProfContent();
        content.init();
        StepConfig step = new StepConfig(content);
        step.setTitle("Étape 7 : Indisponibilités des enseignants");
        step.setToShow(true);
        step.getEventHandlers().add(new HCInsertIndispoProf(content));
        step.getEventHandlers().add(new GoToNextStepHandler());
        steps.put(7, step);
    }

    private void initializeEighthStep() {
        HCAssChargeHorProfContent content = new HCAssChargeHorProfContent();
        StepConfig step = new StepConfig(content);
        step.setTitle("Étape 8 : Attribution des cours aux enseignants");
        step.getEventFilters().add(new HCStep8CoursAssignmentFilter());
        step.getEventHandlers().add(e -> {
            HCVerificationProfContent nextContent = (HCVerificationProfContent) steps.get(9).getContent();
            if (!nextContent.needToStart()) {
                steps.get(9).setToShow(false);
            } else {
                nextContent.start();
                steps.get(9).setToShow(true);
            }
        });
        step.getEventHandlers().add(new HCStep8SaveHandler());
        step.getEventHandlers().add(new GoToNextStepHandler());
        steps.put(8, step);
    }

    private void initializeNinthStep() {
        HCVerificationProfContent content = new HCVerificationProfContent();
        StepConfig step = new StepConfig(content);
        step.setTitle("Étape 9 : Vérification des charges horaires des enseignants");
        step.getEventFilters().add(new HCStep9CompletionFilter(content));
        step.getEventHandlers().add(new GoToNextStepHandler());
        steps.put(9, step);
    }

    private void initializeTenthStep() {
        HCLancementHoraire content = new HCLancementHoraire();
        StepConfig step = new StepConfig(content);
        step.setTitle("Étape 10 : Lancement de l'algorithme");
        step.setUseDefaultButtons(false);
        step.setCustomButton(btnDemarrer);
        step.getEventHandlers().add(e -> btnDemarrer.setDisable(true));
        step.getEventHandlers().add(new HCInitAlgorithmDirectorHandler());
        step.getEventHandlers().add(new HCStepLaunchScheduleHandler(content));
        steps.put(10, step);
    }

    private void initializeEleventhStep() {
        HCBilanExecution content = new HCBilanExecution();
        StepConfig step = new StepConfig(content);
        step.setTitle("Bilan de la génération de l'horaire");
        step.setUseDefaultButtons(false);
        step.setCustomButton(btnTerminer);
        step.getEventHandlers().add(e -> btnTerminer.setDisable(true));
        step.getEventHandlers().add(new HCEnregistrementHoraireHandler(content));
        step.getEventHandlers().add(event -> {
           close();
        });
        steps.put(11, step);
    }

    public void close() {
        super.close();
        instance = null;
    }

    public HCADirector getHCADirector() {
        return hcADirector;
    }

    public void setHCADirector(HCADirector director) {
        this.hcADirector = director;
    }

    public static class ConditionalEventHandler implements EventHandler<ActionEvent> {
        private final EventHandler<ActionEvent> wrapped;
        private boolean isToExecute = true;

        public ConditionalEventHandler(EventHandler<ActionEvent> wrapped) {
            this.wrapped = wrapped;
        }

        @Override
        public void handle(ActionEvent event) {
            if (isToExecute) {
                wrapped.handle(event);
            }
        }

        public void setToExecute(boolean value) {
            isToExecute = value;
        }

        public boolean isToExecute() {
            return isToExecute;
        }
    }

    public static class StepConfig {
        private boolean isToShow = true;
        private final List<EventHandler<ActionEvent>> eventFilters = new ArrayList<>();
        private final List<EventHandler<ActionEvent>> eventHandlers = new ArrayList<>();
        private final Region content;
        private MyButton customButton;
        private boolean useDefaultButtons = true;
        private String title;

        public StepConfig(Region content) {
            this.content = content;
        }

        public boolean isToShow() {
            return isToShow;
        }

        public void setToShow(boolean toShow) {
            isToShow = toShow;
        }

        public List<EventHandler<ActionEvent>> getEventFilters() {
            return eventFilters;
        }

        public List<EventHandler<ActionEvent>> getEventHandlers() {
            return eventHandlers;
        }

        public Region getContent() {
            return content;
        }

        public MyButton getCustomButton() {
            return customButton;
        }

        public void setCustomButton(MyButton customButton) {
            this.customButton = customButton;
        }

        public boolean useDefaultButtons() {
            return useDefaultButtons;
        }

        public void setUseDefaultButtons(boolean useDefaultButtons) {
            this.useDefaultButtons = useDefaultButtons;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }
    }
}
