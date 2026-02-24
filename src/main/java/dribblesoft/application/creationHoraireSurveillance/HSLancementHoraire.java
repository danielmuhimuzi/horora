package dribblesoft.application.creationHoraireSurveillance;

import dribblesoft.application.utilities.Backgrounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.VBox;

public class HSLancementHoraire extends VBox {
    private final ProgressIndicator progress;
    private final Label status;

    public HSLancementHoraire() {
        super(20.0);
        this.setAlignment(Pos.CENTER);
        this.setPadding(new Insets(40.0));
        this.setBackground(new Background(new BackgroundFill[] { Backgrounds.get(2) }));

        Label avertissement = new Label(
                """
                        Le processus de génération de l'horaire de surveillance des examens va démarrer.
                        
                        Veuillez vous assurer que toutes les salles et surveillants ont été correctement configurés.
                        L'ordinateur doit être alimenté électriquement pour éviter toute interruption.
                        
                        Attention : cette opération remplacera tout horaire de surveillance existant.
                        La durée du traitement peut varier en fonction du nombre de surveillants et de salles."""
        );
        avertissement.setWrapText(true);
        avertissement.setStyle("-fx-font-size: 16px;");

        this.progress = new ProgressIndicator();
        this.progress.setProgress(-1.0); // Indeterminate mode
        this.progress.setStyle("-fx-progress-color: darkorange;");
        this.progress.setPrefSize(50.0, 50.0);
        this.progress.setVisible(false);

        this.status = new Label("Génération de l'horaire de surveillance en cours...");
        this.status.setVisible(false);
        this.status.setStyle("-fx-font-style: italic; -fx-font-size: 14px;");

        this.getChildren().addAll(avertissement, progress, status);
    }

    public ProgressIndicator getProgressIndicator() {
        return this.progress;
    }

    public Label getStatusLabel() {
        return this.status;
    }
}