package dribblesoft.application.stages;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.SalleExamen;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.creationSallesExamens.*;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.seStepNavigationHandler.*;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.flyWeight.FlyWeight;
import dribblesoft.salleExamenAlgorithms.algorithm.SEDAlgorithm;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.util.Map;
import java.util.TreeMap;

public class SalleExamenStage extends Stage {
    private static SalleExamenStage instance;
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
    private SEDAlgorithm algorithm; // Algorithme de répartition des élèves

    private SalleExamenStage() {
        this.setTitle("Salles d'examens et répartition des élèves");
        this.getIcons().add(new Image("/application/icons/logo_horora_titlebar.png"));
        this.setOnCloseRequest(e -> instance = null);

        this.root = new BorderPane();
        BackgroundFill fill = Backgrounds.get(Backgrounds.CONTAINEUR);
        this.root.setBackground(new Background(fill));

        DropShadow effect = new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15.0, 0.0, 5.0, 5.0);
        this.root.setEffect(effect);

        double width = 0.85 * getScreenWidth();
        double height = 0.85 * getScreenHeight();
        Scene scene = new Scene(root, width, height);
        this.setScene(scene);

        HBox titleBox = new HBox(this.title);
        titleBox.setAlignment(Pos.CENTER);
        titleBox.setPadding(new Insets(7.0, 0.0, 5.0, 0.0));
        this.root.setTop(titleBox);

        this.title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        this.initModality(Modality.APPLICATION_MODAL);
        this.centerOnScreen();

        this.buttonBox = new HBox(50.0);
        this.buttonBox.setPadding(new Insets(10.0));
        this.buttonBox.setAlignment(Pos.CENTER);
        this.root.setBottom(buttonBox);

        this.btnPrecedent.setOnAction(e -> this.goToPreviousStep());

        this.show();
        Platform.runLater(this::initializeFirstStep);
    }

    public static SalleExamenStage getInstance() {
        if (instance == null) {
            instance = new SalleExamenStage();
        }
        return instance;
    }

    public Map<Integer, HoraireConceptionStage.StepConfig> getSteps() {
        return this.steps;
    }

    private double getScreenWidth() {
        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        return screenBounds.getWidth();
    }

    private double getScreenHeight() {
        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        return screenBounds.getHeight();
    }

    private void showStep(HoraireConceptionStage.StepConfig step) {
        this.root.setCenter(step.getContent());
        this.title.setText(step.getTitle() != null ? step.getTitle() : "");

        if (this.lastStepShown != null) {
            for (EventHandler<ActionEvent> filter : this.lastStepShown.getEventFilters()) {
                this.btnSuivant.removeEventFilter(ActionEvent.ACTION, filter);
            }
            for (EventHandler<ActionEvent> handler : this.lastStepShown.getEventHandlers()) {
                this.btnSuivant.removeEventHandler(ActionEvent.ACTION, handler);
            }
        }

        if (step.useDefaultButtons()) {
            for (EventHandler<ActionEvent> filter : step.getEventFilters()) {
                this.btnSuivant.addEventFilter(ActionEvent.ACTION, filter);
            }
            for (EventHandler<ActionEvent> handler : step.getEventHandlers()) {
                this.btnSuivant.addEventHandler(ActionEvent.ACTION, handler);
            }
        } else if (step.getCustomButton() != null) {
            for (EventHandler<ActionEvent> filter : step.getEventFilters()) {
                step.getCustomButton().addEventFilter(ActionEvent.ACTION, filter);
            }
            for (EventHandler<ActionEvent> handler : step.getEventHandlers()) {
                step.getCustomButton().addEventHandler(ActionEvent.ACTION, handler);
            }
        }

        this.lastStepShown = step;
        this.buttonBox.getChildren().clear();

        if (step.useDefaultButtons()) {
            this.buttonBox.getChildren().addAll(btnPrecedent, btnSuivant);
            HBox.setMargin(btnPrecedent, new Insets(0.0, 5.0, 0.0, 5.0));
            HBox.setMargin(btnSuivant, new Insets(0.0, 5.0, 0.0, 5.0));
        } else if (step.getCustomButton() != null) {
            this.buttonBox.getChildren().add(step.getCustomButton());
            HBox.setMargin(step.getCustomButton(), new Insets(0.0, 5.0, 0.0, 5.0));
        }
    }

    public void goToNextStep() {
        int i = this.currentStepIndex + 1;
        while (i <= this.steps.size()) {
            if (this.steps.get(i).isToShow()) {
                this.currentStepIndex = i;
                this.showStep(this.steps.get(i));
                return;
            }
            ++i;
        }
    }

    public void goToPreviousStep() {
        int i = this.currentStepIndex - 1;
        while (i > 0) {
            if (this.steps.get(i).isToShow()) {
                this.currentStepIndex = i;
                this.showStep(this.steps.get(i));
                return;
            }
            --i;
        }
    }

    public void initialiseSteps() {
        this.initializeSecondStep();
        this.initializeThirdStep();
        this.initializeFourthStep();
        this.initializeFifthStep();
    }

    public void close() {
        instance = null;
        super.close();
    }

    private void initializeFirstStep() {
        SEAvertissement content = new SEAvertissement();
        HoraireConceptionStage.StepConfig step1 = new HoraireConceptionStage.StepConfig(content);
        step1.setTitle("Étape 1 : Informations préliminaires");
        step1.setToShow(true);
        step1.setUseDefaultButtons(false);
        step1.setCustomButton(this.btnSuivant);
        step1.getEventHandlers().add(event -> {
            try {
                for(BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.SALLE_EX).getValues()) {
                    if(base instanceof SalleExamen) {
                        base.delete();
                    }
                }

                FlyWeight.getFlyWeight(FlyWeight.SALLE_EX).refresh();
            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.DELETE, dae.getSource());
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
            }
        });
        step1.getEventHandlers().add(new SEAAssignationNumeroOrdre());
        step1.getEventHandlers().add(new SEGoToNextStepHandler());
        this.steps.put(1, step1);
        this.showStep(step1);
    }

    private void initializeSecondStep() {
        SENombreSalles content = new SENombreSalles();
        HoraireConceptionStage.StepConfig step2 = new HoraireConceptionStage.StepConfig(content);
        step2.setTitle("Étape 2 : Nombre de salles d'examen");
        step2.setToShow(true);
        step2.setUseDefaultButtons(true);
        step2.getEventFilters().add(new SENombreSallesFilter(content));
        step2.getEventHandlers().add(event -> {
            int nbr = Integer.parseInt(content.getInputField().getText());
            SECreationETConfigSalles step3Content = (SECreationETConfigSalles) this.steps.get(3).getContent();
            step3Content.adaptedStart(nbr);
        });
        step2.getEventHandlers().add(new SEGoToNextStepHandler());
        this.steps.put(2, step2);
    }

    private void initializeThirdStep() {
        SECreationETConfigSalles content = new SECreationETConfigSalles();
        HoraireConceptionStage.StepConfig step3 = new HoraireConceptionStage.StepConfig(content);
        step3.setTitle("Étape 3 : Création et configuration des salles");
        step3.setToShow(true);
        step3.setUseDefaultButtons(true);
        step3.getEventFilters().add(new SESalleSavedFilter(content));
        step3.getEventFilters().add(new SEConformityFilter(content));
        // Création et initialisation de SEDAlgorithm avant de passer à l'étape suivante
        step3.getEventHandlers().add(event -> {
            try {
                // Créer une nouvelle instance de SEDAlgorithm
                FlyWeight.getFlyWeight(FlyWeight.SALLE_EX).refresh();
                SEDAlgorithm algorithm = new SEDAlgorithm();
                algorithm.initialize();
                // Définir cette instance dans SalleExamenStage pour qu'elle soit accessible aux étapes suivantes
                SalleExamenStage.getInstance().setAlgorithm(algorithm);
            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.DELETE, dae.getSource());
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
            }
        });
        step3.getEventHandlers().add(new SEGoToNextStepHandler());
        this.steps.put(3, step3);
    }

    private void initializeFourthStep() {
        SELancementRepartition content = new SELancementRepartition();
        HoraireConceptionStage.StepConfig step4 = new HoraireConceptionStage.StepConfig(content);
        step4.setTitle("Étape 4 : Lancement de la répartition");
        step4.setToShow(true);
        step4.setUseDefaultButtons(false);
        step4.setCustomButton(this.btnDemarrer);
        step4.getEventHandlers().add(event -> this.btnDemarrer.setDisable(true));
        step4.getEventHandlers().add(new SELaunchRepartitionHandler(content));
        this.steps.put(4, step4);
    }

    private void initializeFifthStep() {
        SEBilanExecution content = new SEBilanExecution();
        HoraireConceptionStage.StepConfig step5 = new HoraireConceptionStage.StepConfig(content);
        step5.setTitle("Étape 5 : Bilan de la répartition");
        step5.setToShow(true);
        step5.setUseDefaultButtons(false);
        step5.setCustomButton(this.btnTerminer);
        step5.getEventHandlers().add(event -> this.btnTerminer.setDisable(true));
        step5.getEventHandlers().add(event -> {
            this.close();
        });
        this.steps.put(5, step5);
    }

    public SEDAlgorithm getAlgorithm() {
        return algorithm;
    }

    public void setAlgorithm(SEDAlgorithm algorithm) {
        this.algorithm = algorithm;
    }
}