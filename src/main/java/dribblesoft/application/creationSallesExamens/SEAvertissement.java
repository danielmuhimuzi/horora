package dribblesoft.application.creationSallesExamens;

import dribblesoft.application.utilities.Backgrounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.stage.Screen;

public class SEAvertissement extends VBox {
    private final Text message;

    public SEAvertissement() {
        super(20.0);
        this.setAlignment(Pos.CENTER);
        this.setPadding(new Insets(40.0));
        this.setBackground(new Background(new BackgroundFill[] { Backgrounds.get(2) }));

        this.message = new Text(
                """
                        Vous êtes sur le point de démarrer la configuration des salles d'examen.
                        
                        Vous pourrez créer de nouvelles salles, définir leur structure (nombre de rangées, \
                        nombre de bancs par rangée, nombre de places par banc, etc.), et visualiser chaque salle de façon graphique.
                        
                        Toutes les salles d'examen existantes dans la base de données seront supprimées et remplacées par les nouvelles.
                        
                        Avant de continuer, veuillez vous assurer que la liste des élèves a bien été complétée pour chaque classe.
                        Ceci est indispensable pour permettre une assignation automatique correcte des élèves dans les salles."""
        );
        this.message.setWrappingWidth(Screen.getPrimary().getVisualBounds().getWidth() * 0.7);
        this.message.setTextAlignment(TextAlignment.LEFT);
        this.message.setStyle("-fx-font-size: 16px;");

        this.getChildren().add(this.message);
    }

    public Text getMessageText() {
        return this.message;
    }
}