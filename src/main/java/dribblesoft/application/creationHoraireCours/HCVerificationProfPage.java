package dribblesoft.application.creationHoraireCours;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DataRepresntation.DataModel.Prof;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.algorithms.hc.exceptions.CHPVerExc;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.myControls.MyLabel;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.application.utilities.Fonts;
import dribblesoft.flyWeight.FlyWeight;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

import java.util.ArrayList;
import java.util.Objects;

public class HCVerificationProfPage extends ScrollPane {

    private final CHPVerExc exc;
    private final VBox content = new VBox();
    private final ArrayList<Cours> listCours = new ArrayList<>();
    private final Label lNbrHeures = new MyLabel();
    private final Label lChargeHor = new MyLabel();
    private final Text textNode = new Text();
    private final VBox wrapper = new VBox();
    private final HBox titleBox = new HBox();
    private Prof prof;
    private int charge;

    public HCVerificationProfPage(CHPVerExc exc) {
        this.exc = exc;
        this.charge = 0;

        try {
            this.prof = (Prof) FlyWeight.getFlyWeight(3).get(exc.getProf());
            for (BaseDataModel base : FlyWeight.getFlyWeight(1).getForEach(this.prof.getListeCours())) {
                listCours.add((Cours) base);
            }
        } catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
        } catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }

        this.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/application/cssFiles/my-table-view-style.css")).toExternalForm());
        this.setFitToWidth(true);
        createLabels();
        createTitleBox();
        computeChargeHoraire();
        createContent();
    }

    private void createTitleBox() {
        titleBox.setPadding(new Insets(5, 0, 15, 0));
        titleBox.setAlignment(Pos.CENTER);

        String title = prof.getNom().getValeur() + " " +
                prof.getPostNom().getValeur() + " " +
                prof.getPrenom().getValeur();

        Label lTitle = new Label(title);
        lTitle.setFont(Fonts.getFont(4));
        titleBox.getChildren().addAll(lTitle, new Separator(Orientation.HORIZONTAL));
    }

    private void createLabels() {
        int heuresDispo = exc.getHeuresDispo();
        int charge = exc.getChargeH();

        lNbrHeures.setText("Nombre d'heures disponibles à l'horaire : " + heuresDispo + " heures");

        if (charge > heuresDispo) {
            String msgText = "Il semble que le volume horaire total de tous les cours soit plus élevé par rapport au nombre total d'heures disponibles par semaine. " +
                    "Veuillez ajuster les volumes horaires des cours là où c'est nécessaire afin d'égaliser les deux nombres.\n" +
                    "Pour modifier le volume horaire d'un cours ou le nombre d'heures par séance, veuillez cliquer trois fois dans la cellule correspondante.";
            textNode.setText(msgText);
        } else {
            textNode.setText(""); // No message if not overbooked
        }

        textNode.setWrappingWidth(600);
        textNode.setTextAlignment(TextAlignment.LEFT);
        textNode.setStyle("-fx-fill: #333333; -fx-font-size: 13px;");

        wrapper.getChildren().add(textNode);
        wrapper.setAlignment(Pos.CENTER);
        wrapper.setPadding(new Insets(10, 75, 10, 75));
    }

    private void computeChargeHoraire() {
        charge = 0;
        try {
            for (Cours cours : listCours) {
                charge += cours.getContrCours().getNbrHeures().getValeur();
            }
        } catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
        } catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }

        lChargeHor.setText("Volume horaire total des cours : " + charge + " heures");
    }

    private void createContent() {
        content.setAlignment(Pos.CENTER_LEFT);
        content.setSpacing(15);
        content.setPadding(new Insets(20, 40, 20, 40));
        content.setBackground(new Background(new BackgroundFill[]{Backgrounds.get(2)}));
        content.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15.0, 0.0, 5.0, 5.0));
        content.getChildren().addAll(titleBox, lNbrHeures, lChargeHor, wrapper);
        this.setContent(content);
    }

    public boolean chargeHoraireCompatible() {
        return charge <= exc.getHeuresDispo();
    }

    public void update() {
        for (Cours cours : listCours) {
            try {
                cours.update();
            } catch (DatabaseAccessException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.UPDATE, e.getSource());
            } catch (TriggerException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
            }
        }
    }
}