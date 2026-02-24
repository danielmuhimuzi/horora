package dribblesoft.application.creationHoraireSurveillance;

import dribblesoft.application.utilities.Backgrounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Background;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class HSBilanExecution extends VBox {
    private final ProgressIndicator progress;
    private final Label status;

    public HSBilanExecution() {
        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15.0, 0.0, 5.0, 5.0));
        this.setSpacing(20.0);
        this.setPadding(new Insets(30.0));
        this.setAlignment(Pos.CENTER);

        Label message = new Label(
                """
                        L'horaire de surveillance des examens a été généré avec succès.
                        
                        Les surveillances ont été organisées conformément aux salles et aux surveillants définis.
                        Vous pouvez consulter l'horaire de surveillance dans les menus correspondants.
                        
                        Appuyez sur "Terminer" pour enregistrer l'horaire de surveillance."""
        );
        message.setFont(new Font(15.0));
        message.setWrapText(true);

        this.status = new Label("Enregistrement en cours, veuillez patienter...");
        this.status.setVisible(false);
        this.status.setStyle("-fx-font-style: italic; -fx-font-size: 14px;");

        this.progress = new ProgressIndicator();
        this.progress.setProgress(-1.0);
        this.progress.setStyle("-fx-progress-color: darkorange;");
        this.progress.setVisible(false);

        this.getChildren().addAll(message, progress, status);
    }

    public ProgressIndicator getProgressIndicator() {
        return this.progress;
    }

    public Label getStatusLabel() {
        return this.status;
    }
}