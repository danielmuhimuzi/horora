package dribblesoft.application.creationHoraireCours;

import dribblesoft.application.utilities.Backgrounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.Background;
import javafx.scene.layout.VBox;

public class HCLancementHoraire extends VBox {

    private final ProgressIndicator progress;
    private final Label status;

    public HCLancementHoraire() {
        super(20.0);

        this.setAlignment(Pos.CENTER);
        this.setPadding(new Insets(40.0));
        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));

        Label avertissement = new Label(
                """
                        Le processus de génération de l'horaire va démarrer.
                        
                        Veuillez vous assurer que l'ordinateur est bien alimenté électriquement
                        et que toutes les données nécessaires ont été correctement enregistrées.
                        
                        Attention : cette action effacera l'ancien horaire de cours s'il existe.
                        Cette opération peut prendre jusqu'à 10 minutes."""
        );
        avertissement.setWrapText(true);
        avertissement.setStyle("-fx-font-size: 16px;");

        this.progress = new ProgressIndicator();
        this.progress.setProgress(-1.0);
        this.progress.setStyle("-fx-progress-color: cyan;");
        this.progress.setPrefSize(50.0, 50.0);
        this.progress.setVisible(false);

        this.status = new Label("Processus de génération de l'horaire en cours...");
        this.status.setVisible(false);
        this.status.setStyle("-fx-font-style: italic; -fx-font-size: 14px;");

        this.getChildren().addAll(avertissement, progress, status);
    }

    public ProgressIndicator getProgressIndicator() {
        return progress;
    }

    public Label getStatusLabel() {
        return status;
    }
}