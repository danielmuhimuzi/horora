package dribblesoft.application.creationHoraireCours;

import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.utilities.Backgrounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

public class HCBilanExecution extends VBox {

    private final Label message;
    private final Label instructionLabel;
    private final ProgressIndicator progress;
    private final Label status;

    public HCBilanExecution() {
        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15.0, 0.0, 5.0, 5.0));
        this.setSpacing(20.0);
        this.setPadding(new Insets(30.0));
        this.setAlignment(Pos.CENTER);
        this.setMaxWidth(600);

        this.message = new Label();
        this.message.setFont(new Font(18.0));
        this.message.setWrapText(true);
        this.message.setTextAlignment(TextAlignment.CENTER);
        this.message.setStyle("-fx-font-weight: bold;");

        this.instructionLabel = new Label();
        this.instructionLabel.setFont(new Font(15.0));
        this.instructionLabel.setWrapText(true);
        this.instructionLabel.setTextAlignment(TextAlignment.CENTER);
        this.instructionLabel.setStyle("-fx-font-style: italic;");

        this.status = new Label("Enregistrement en cours, veuillez patienter");
        this.status.setVisible(false);
        this.status.setStyle("-fx-font-style: italic; -fx-font-size: 14px;");

        this.progress = new ProgressIndicator();
        this.progress.setProgress(-1.0); // Indéterminé
        this.progress.setStyle("-fx-progress-color: cyan;");
        this.progress.setVisible(false);
    }

    public void start(boolean wasStep10Terminated) {
        try {
            if (wasStep10Terminated) {
                this.message.setText("Génération d'horaire réussie !");
                this.message.setStyle("-fx-font-weight: bold; -fx-text-fill: green; -fx-font-size: 18px;");
            } else {
                this.message.setText("""
                        Génénération d'horaire incomplète
                        
                        Veuillez alléger les charges horaires des enseignants surchargés, \
                        diminuer le nombre de cours cours de tronc-commun s'il y en a beaucoup, \
                        ou encore alléger toute sorte de contraintes qui pourrait bloquer l'\
                        algorithme de génération.""");
                this.message.setStyle("-fx-font-weight: bold; -fx-text-fill: #FF8C00; -fx-font-size: 18px;");
            }

            this.instructionLabel.setText(
                "Appuyez sur \"Terminer\" pour enregistrer l'horaire généré.\n" +
                "Vous pourrez ensuite visualiser l'horaire dans les menus appropriés."
            );

            // Ajouter les composants à la vue
            this.getChildren().clear();

            // Créer une icône de succès ou d'avertissement selon le résultat
            Region iconRegion = new Region();
            iconRegion.setPrefSize(60, 60);

            if (wasStep10Terminated) {
                iconRegion.setStyle("-fx-background-color: green; -fx-shape: \"M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z\";");
            } else {
                iconRegion.setStyle("-fx-background-color: #FF8C00; -fx-shape: \"M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-2h2v2zm0-4h-2V7h2v6z\";");
            }

            VBox contentBox = new VBox(15);
            contentBox.setAlignment(Pos.CENTER);
            contentBox.getChildren().addAll(iconRegion, this.message, this.instructionLabel);

            this.getChildren().addAll(contentBox, this.progress, this.status);
        } catch (Exception e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
        }
    }

    public ProgressIndicator getProgressIndicator() {
        return progress;
    }

    public Label getStatusLabel() {
        return status;
    }
}
