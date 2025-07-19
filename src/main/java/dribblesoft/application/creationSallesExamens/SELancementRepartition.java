package dribblesoft.application.creationSallesExamens;

import dribblesoft.application.utilities.Backgrounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.VBox;

public class SELancementRepartition extends VBox {
    private final ProgressIndicator progress;
    private final Label status;

    public SELancementRepartition() {
        super(20.0);
        this.setAlignment(Pos.CENTER);
        this.setPadding(new Insets(40.0));
        this.setBackground(new Background(new BackgroundFill[]{Backgrounds.get(2)}));

        Label avertissement = new Label(
                """
                        Le processus de répartition des élèves dans les salles va démarrer.
                        
                        Veuillez vous assurer que toutes les salles ont été configurées correctement,
                        et que les listes d'élèves sont bien complètes pour chaque classe.
                        
                        Cette action remplacera toute répartition précédente.
                        Elle peut prendre quelques minutes en fonction du nombre d'élèves."""
        );
        avertissement.setWrapText(true);
        avertissement.setStyle("-fx-font-size: 16px;");

        this.progress = new ProgressIndicator();
        this.progress.setProgress(-1.0);
        this.progress.setStyle("-fx-progress-color: cyan;");
        this.progress.setPrefSize(50.0, 50.0);
        this.progress.setVisible(false);

        this.status = new Label("Processus de répartition en cours...");
        this.status.setVisible(false);
        this.status.setStyle("-fx-font-style: italic; -fx-font-size: 14px;");

        this.getChildren().addAll(new Node[]{avertissement, this.progress, this.status});
    }

    public ProgressIndicator getProgressIndicator() {
        return this.progress;
    }

    public Label getStatusLabel() {
        return this.status;
    }
}