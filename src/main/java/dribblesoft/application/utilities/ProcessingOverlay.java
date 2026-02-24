package dribblesoft.application.utilities;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/**
 * Fenêtre semi-transparente non décorée qui bloque l'interface utilisateur pendant
 * l'exécution d'une opération longue
 */
public class ProcessingOverlay {
    private final Stage stage;
    private final Label messageLabel;
    private final ProgressIndicator progressIndicator;

    /**
     * Crée une nouvelle instance de ProcessingOverlay
     */
    public ProcessingOverlay() {
        stage = new Stage(StageStyle.UNDECORATED);
        stage.initModality(Modality.APPLICATION_MODAL);
        
        // Créer un conteneur avec un message et un indicateur de progression
        messageLabel = new Label();
        messageLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: white; -fx-font-weight: bold;");
        
        progressIndicator = new ProgressIndicator();
        progressIndicator.setPrefSize(60, 60);
        
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.getChildren().addAll(messageLabel, progressIndicator);
        root.setPadding(new javafx.geometry.Insets(30));
        
        // Fond semi-transparent
        BackgroundFill backgroundFill = new BackgroundFill(
                Color.rgb(0, 0, 0, 0.7), // Noir avec 70% d'opacité
                new javafx.scene.layout.CornerRadii(10),
                javafx.geometry.Insets.EMPTY
        );
        root.setBackground(new Background(backgroundFill));
        
        // Configuration de la Scene avec un fond transparent
        Scene scene = new Scene(root, 400, 200);
        scene.setFill(Color.TRANSPARENT);

        // Configuration du Stage pour utiliser la transparence
        stage.setScene(scene);
        stage.initStyle(StageStyle.TRANSPARENT);
        stage.centerOnScreen();
    }
    
    /**
     * Affiche l'overlay avec le message spécifié
     * 
     * @param message Le message à afficher
     */
    public void show(String message) {
        messageLabel.setText(message);
        stage.show();
    }
    
    /**
     * Cache l'overlay
     */
    public void hide() {
        stage.hide();
    }
    
    /**
     * Définit si l'indicateur de progression est déterminé (valeur entre 0 et 1)
     * ou indéterminé (valeur -1)
     * 
     * @param progress La valeur de progression (-1 pour indéterminé)
     */
    public void setProgress(double progress) {
        progressIndicator.setProgress(progress);
    }
    
    /**
     * Définit le message à afficher
     * 
     * @param message Le nouveau message
     */
    public void setMessage(String message) {
        messageLabel.setText(message);
    }
    
    /**
     * Définit la fenêtre parente de cet overlay
     * 
     * @param parent La fenêtre parente
     */
    public void initOwner(Stage parent) {
        stage.initOwner(parent);
    }

    /**
     * Ferme définitivement l'overlay et libère les ressources associées
     */
    public void close() {
        stage.close();
    }
}
