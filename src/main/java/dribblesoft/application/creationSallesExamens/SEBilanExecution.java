package dribblesoft.application.creationSallesExamens;

import dribblesoft.application.utilities.Backgrounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class SEBilanExecution extends VBox {
    private final Label message;
    private final Label status;
    private final ProgressIndicator progress;

    public SEBilanExecution() {
        this.setBackground(new Background(new BackgroundFill[] { Backgrounds.get(2) }));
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
        this.progress.setProgress(-1.0);
        this.progress.setStyle("-fx-progress-color: cyan;");
        this.progress.setVisible(false);
    }

    public void start(boolean wasStepSuccessful) {
        if (wasStepSuccessful) {
            this.message.setText(
                    """
                            La répartition a été réalisée avec succès.
                            
                            Tous les élèves ont été assignés à des places dans les salles d'examen.
                            Vous pouvez consulter les résultats dans les menus appropriés.
                            
                            Appuyez sur "Terminer" pour enregistrer la répartition."""
            );
        } else {
            this.message.setText(
                    """
                            L'algorithme n'a pas pu affecter tous les élèves.
                            
                            Voici quelques pistes à explorer :
                            - Ajoutez davantage de salles ou augmentez leur capacité.
                            - Assurez-vous que toutes les classes ont bien des élèves enregistrés.
                            - Relancez la répartition après avoir fait des ajustements."""
            );
        }

        this.getChildren().addAll(this.message, this.progress, this.status);
    }

    public ProgressIndicator getProgressIndicator() {
        return this.progress;
    }

    public Label getStatusLabel() {
        return this.status;
    }
}