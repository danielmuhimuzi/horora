package dribblesoft.application.creationHoraireSurveillance;

import dribblesoft.DataRepresntation.DataModel.Surveillant;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.dialogBoxes.HororaErrorAlert.HororaErrorType;
import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.panes.creation.CSurveillantNew;
import dribblesoft.application.panes.creation.CSurveillantsListProf;
import dribblesoft.application.utilities.Backgrounds;
import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.ListChangeListener;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Background;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class CSurveillantFull extends ScrollPane {

    private final VBox content = new VBox();
    private MyButton creer;
    private VBox surveillantContainer;
    private CSurveillantsListProf surveillantsListProf;
    private ObjectProperty<CSurveillantNew> lastSurvProperty;

    public CSurveillantFull() {
        this.setContent(content);
        this.setFitToWidth(true);
        this.content.setAlignment(Pos.CENTER);
        this.content.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR), null, null));

        DropShadow shadow = new DropShadow();
        shadow.setBlurType(BlurType.GAUSSIAN);
        shadow.setRadius(15.0);
        shadow.setOffsetX(5.0);
        shadow.setOffsetY(5.0);
        shadow.setColor(Color.BLACK);
        this.content.setEffect(shadow);

        createTitle();
        createButton();
        createLastSurvProperty();
        createSurveillantContainer();
        createSurveillantsList();
        layoutComponents();

        Platform.runLater(() -> this.setVvalue(1.0));
    }

    private void createTitle() {
        Label title = new Label("Liste de surveillants");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        VBox.setMargin(title, new Insets(10.0, 0.0, 0.0, 0.0));
        this.content.getChildren().add(title);
    }

    private void createButton() {
        this.creer = new MyButton("Ajouter un surveillant");
        this.creer.setOnAction(e -> {
            final CSurveillantNew surveillantNew = new CSurveillantNew();
            this.surveillantContainer.getChildren().add(surveillantNew);
            this.lastSurvProperty.set(surveillantNew);

            surveillantNew.getSaveButton().addEventHandler(ActionEvent.ACTION, event -> {
                Surveillant surv = surveillantNew.getSurveillant();
                if (surv != null) {
                    this.surveillantsListProf.addSurveillant(surv);
                }
            });

            surveillantNew.getCancelButton().addEventHandler(ActionEvent.ACTION, event -> {
                Surveillant surv = surveillantNew.getSurveillant();
                if (surv != null) {
                    this.surveillantsListProf.removeSurveillant(surv);
                }
            });

            Platform.runLater(() -> this.setVvalue(1.0));
        });
    }

    private void createLastSurvProperty() {
        this.lastSurvProperty = new SimpleObjectProperty<>();
        this.lastSurvProperty.addListener((obs, oV, nV) -> {
            if (nV != null) {
                this.creer.disableProperty().unbind();
                this.creer.disableProperty().bind(nV.getSaveButton().disableProperty().not());
                nV.getCancelButton().addEventHandler(ActionEvent.ACTION, event ->
                        this.surveillantContainer.getChildren().remove(nV));
            }
        });
    }

    private void createSurveillantContainer() {
        this.surveillantContainer = new VBox();
        this.surveillantContainer.setBackground(Background.EMPTY);
        this.surveillantContainer.setSpacing(10.0);
        this.surveillantContainer.getChildren().addListener((ListChangeListener<? super Node>) change -> {
            while (change.next()) {
                if (!change.wasRemoved()) continue;
                for (Node removed : change.getRemoved()) {
                    if (!(removed instanceof CSurveillantNew removedSurv)) continue;
                    if (this.lastSurvProperty.get() == removedSurv) {
                        this.lastSurvProperty.set(null);
                        this.creer.disableProperty().unbind();
                        this.creer.setDisable(false);
                    }
                }
            }
        });
    }

    private void createSurveillantsList() {
        try {
            this.surveillantsListProf = new CSurveillantsListProf();
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorType.TRIGGER, te);
        }

        this.content.getChildren().add(this.surveillantsListProf);
    }

    private void layoutComponents() {
        this.content.setSpacing(20.0);
        this.content.setPadding(new Insets(20.0));

        HBox buttonContainer = new HBox(this.creer);
        buttonContainer.setAlignment(Pos.TOP_RIGHT);
        VBox.setMargin(buttonContainer, new Insets(10.0));
        VBox.setMargin(this.surveillantContainer, new Insets(10.0));

        this.content.getChildren().addAll(buttonContainer, this.surveillantContainer);
    }

    public CSurveillantsListProf getSurveillantsListProf() {
        return this.surveillantsListProf;
    }
}