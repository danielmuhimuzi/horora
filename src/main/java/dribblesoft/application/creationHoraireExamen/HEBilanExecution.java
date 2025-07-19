package dribblesoft.application.creationHoraireExamen;

import dribblesoft.application.utilities.Backgrounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class HEBilanExecution extends VBox {
    private final ProgressIndicator progress;
    private final Label status;

    public HEBilanExecution() {
        this.setBackground(new Background(new BackgroundFill[]{Backgrounds.get(2)}));
        this.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15.0, 0.0, 5.0, 5.0));
        this.setSpacing(20.0);
        this.setPadding(new Insets(30.0));
        this.setAlignment(Pos.CENTER);

        Label message = new Label(
                """
                        L'horaire des examens a été généré avec succès.
                        
                        Tous les examens ont été placés conformément aux contraintes définies.
                        Vous pouvez le consulter dans les menus de visualisation correspondants.
                        
                        Appuyez sur "Terminer" pour enregistrer le nouvel horaire."""
        );
        message.setFont(new Font(15.0));
        message.setWrapText(true);

        this.status = new Label("Enregistrement en cours, veuillez patienter");
        this.status.setVisible(false);
        this.status.setStyle("-fx-font-style: italic; -fx-font-size: 14px;");

        this.progress = new ProgressIndicator();
        this.progress.setProgress(-1.0); // indeterminate
        this.progress.setStyle("-fx-progress-color: darkorange;");
        this.progress.setVisible(false);

        this.getChildren().addAll(new Node[]{message, progress, status});
    }

    public ProgressIndicator getProgressIndicator() {
        return this.progress;
    }

    public Label getStatusLabel() {
        return this.status;
    }
}