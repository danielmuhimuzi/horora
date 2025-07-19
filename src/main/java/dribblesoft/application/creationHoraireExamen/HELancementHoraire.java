package dribblesoft.application.creationHoraireExamen;

import dribblesoft.application.utilities.Backgrounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.Background;
import javafx.scene.layout.VBox;

public class HELancementHoraire extends VBox {
    private final ProgressIndicator progress;
    private final Label status;

    public HELancementHoraire() {
        super(20.0);
        this.setAlignment(Pos.CENTER);
        this.setPadding(new Insets(40.0));
        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));

        Label avertissement = new Label(
                """
                        Le processus de génération de l'horaire des examens va démarrer.
                        
                        Veuillez vous assurer que l'ordinateur est bien alimenté électriquement,
                        et que toutes les structures nécessaires ont été enregistrées correctement.
                        
                        Attention : cette action effacera l'ancien horaire d'examen s'il existe.
                        Cette opération peut prendre quelques minutes selon la taille des données."""
        );
        avertissement.setWrapText(true);
        avertissement.setStyle("-fx-font-size: 16px;");

        this.progress = new ProgressIndicator();
        this.progress.setProgress(-1.0);
        this.progress.setStyle("-fx-progress-color: darkorange;");
        this.progress.setPrefSize(50.0, 50.0);
        this.progress.setVisible(false);

        this.status = new Label("Génération de l'horaire en cours...");
        this.status.setVisible(false);
        this.status.setStyle("-fx-font-style: italic; -fx-font-size: 14px;");

        this.getChildren().addAll(avertissement, this.progress, this.status);
    }

    public ProgressIndicator getProgressIndicator() {
        return this.progress;
    }

    public Label getStatusLabel() {
        return this.status;
    }
}