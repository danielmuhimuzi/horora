package dribblesoft.application.creationHoraireCours;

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

public class HCBilanExecution extends VBox {

    private final Label message;
    private final ProgressIndicator progress;
    private final Label status;

    public HCBilanExecution() {
        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15.0, 0.0, 5.0, 5.0));
        this.setSpacing(20.0);
        this.setPadding(new Insets(30.0));
        this.setAlignment(Pos.CENTER);

        this.message = new Label();
        this.message.setFont(new Font(15.0));
        this.message.setWrapText(true);

        this.status = new Label("Enregistrement en cours, veuillez patienter");
        this.status.setVisible(false);
        this.status.setStyle("-fx-font-style: italic; -fx-font-size: 14px;");

        this.progress = new ProgressIndicator();
        this.progress.setProgress(-1.0); // Indéterminé
        this.progress.setStyle("-fx-progress-color: cyan;");
        this.progress.setVisible(false);
    }

    public void start(boolean wasStep10Terminated) {
        if (wasStep10Terminated) {
            this.message.setText(
                    """
                            L'horaire a été généré avec succès.
                            
                            Tous les cours ont été placés en respectant les contraintes définies.
                            Vous pouvez visualiser l'horaire dans les menus appropriés.
                            
                            Appuyez sur "Terminer" pour enregistrer l'horaire généré."""
            );
        } else {
            this.message.setText(
                    """
                            L'algorithme n'a pas pu produire un horaire complet.
                            
                            Voici quelques pistes à explorer :
                            - Allégez les charges horaires de certains enseignants.
                            - Ajoutez des enseignants pour les cours en difficulté.
                            - Réduisez les contraintes liées aux tronc-communs.
                            - Relancez l'algorithme après avoir effectué des ajustements."""
            );
        }
        this.getChildren().addAll(message, progress, status);
    }

    public ProgressIndicator getProgressIndicator() {
        return progress;
    }

    public Label getStatusLabel() {
        return status;
    }
}
