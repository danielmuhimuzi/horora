package dribblesoft.application.creationHoraireSurveillance;

import dribblesoft.application.utilities.Backgrounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.stage.Screen;

public class SurvEAvertissement extends VBox {
    private final Text message;

    public SurvEAvertissement() {
        super(20.0);
        this.setAlignment(Pos.CENTER);
        this.setPadding(new Insets(40.0));
        this.setBackground(new Background(new BackgroundFill[] { Backgrounds.get(2) }));

        this.message = new Text(
                """
                        Vous êtes sur le point de démarrer la conception de l'horaire de surveillance des examens.
                        
                        Dans cette procédure, vous pourrez :
                        - Fixer le nombre de surveillants requis dans chaque salle d'examen.
                        - Spécifier les enseignants qui seront exemptés de la surveillance.
                        - Ajouter des surveillants extérieurs qui ne sont pas des enseignants.
                        
                        Par défaut, tous les enseignants sont considérés comme surveillants disponibles.
                        
                        ⚠️ Toutes les informations de surveillance précédemment enregistrées seront supprimées.
                        Veuillez vous assurer que les salles d'examen ont bien été créées."""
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
