package dribblesoft.application;

import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.util.Objects;
import java.util.concurrent.CountDownLatch;

/**
 * Fenêtre de démarrage qui s'affiche pendant le chargement des données
 */
public class SplashScreen {
    private Stage splashStage;
    private ProgressBar progressBar;
    private double progress = 0;

    /**
     * Crée la fenêtre de démarrage
     */
    public SplashScreen() {
        try {
            // Create and configure the stage immediately
            splashStage = new Stage();
            splashStage.initStyle(StageStyle.UNDECORATED);

            // Création du conteneur principal avec un fond blanc solide
            StackPane root = new StackPane();
            root.setStyle("-fx-background-color: white;");

            // Logo - always load before creating the scene
            ImageView logoView = new ImageView();
            final double logoWidth = 300; // Define logo width as a variable to use for scene width
            try {
                Image logo = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/application/icons/logo_horora_splashscreen.png")));
                if (!logo.isError()) {
                    logoView.setImage(logo);
                    logoView.setFitWidth(logoWidth);
                    logoView.setPreserveRatio(true);
                }
            } catch (Exception e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
            }

            // Create a panel with solid background for content
            VBox content = new VBox(20);
            content.setAlignment(Pos.CENTER);
            content.setPadding(new Insets(20));
            content.setBackground(new Background(new BackgroundFill(
                Color.rgb(255, 255, 255, 0.3), // White with 30% opacity (very transparent to make logo visible)
                new CornerRadii(10),
                Insets.EMPTY
            )));

            Label titleLabel = new Label("HORORA");
            titleLabel.setFont(Font.font("System", FontWeight.BOLD, 36));
            titleLabel.setTextFill(Color.web("#2C3E50"));

            // Add shadow for visibility against any background
            DropShadow shadow = new DropShadow();
            shadow.setRadius(3.0);
            shadow.setColor(Color.WHITE);
            titleLabel.setEffect(shadow);

            Label subtitleLabel = new Label("Gestion des horaires");
            subtitleLabel.setFont(Font.font("System", FontWeight.NORMAL, 18));
            subtitleLabel.setTextFill(Color.web("#2C3E50"));

            progressBar = new ProgressBar(0);
            progressBar.setPrefWidth(300);
            progressBar.setStyle("-fx-accent: #3498DB;");

            Label loadingLabel = new Label("Chargement des données...");
            loadingLabel.setTextFill(Color.web("#2C3E50"));

            content.getChildren().addAll(titleLabel, subtitleLabel, progressBar, loadingLabel);

            // Critical: First add logo, then content
            root.getChildren().add(logoView); // Logo at the bottom
            root.getChildren().add(content);  // Content on top

            // Create scene and set it immediately
            Scene scene = new Scene(root, 320, 300);
            splashStage.setScene(scene);
            splashStage.setResizable(false);
            splashStage.centerOnScreen();
        } catch (Exception e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }
    }

    /**
     * Affiche la fenêtre de démarrage
     */
    public void show() {
        try {
            // Use a more direct approach for showing the splash screen to avoid timing issues
            if (Platform.isFxApplicationThread()) {
                showNow();
            } else {
                // Use a latch to ensure the show operation completes before returning
                final CountDownLatch showLatch = new CountDownLatch(1);

                Platform.runLater(() -> {
                    try {
                        showNow();
                    } finally {
                        showLatch.countDown();
                    }
                });

                // Wait a short time for the splash screen to appear
                try {
                    showLatch.await(2, java.util.concurrent.TimeUnit.SECONDS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        } catch (Exception e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }
    }

    /**
     * Internal method to show the splash screen immediately
     */
    private void showNow() {
        try {
            splashStage.show();
            splashStage.toFront();

            // Force immediate rendering of the splash screen
            splashStage.getScene().getRoot().applyCss();
            splashStage.getScene().getRoot().layout();

            // Ensure splash screen is visible by requesting focus
            splashStage.requestFocus();

            // Special hack to ensure the splash screen is visible
            splashStage.setOpacity(0.99);  // Trick to force window redraw
            splashStage.setOpacity(1.0);
        } catch (Exception e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }
    }

    /**
     * Met à jour la barre de progression
     * @param value nouvelle valeur (entre 0 et 1)
     */
    public void updateProgress(double value) {
        try {
            final double newValue = value;
            Platform.runLater(() -> {
                try {
                    if (progressBar != null) {
                        progressBar.setProgress(newValue);

                        // Force layout to reflect progress update
                        progressBar.applyCss();
                        progressBar.layout();
                    }
                } catch (Exception e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
                }
            });
        } catch (Exception e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }
    }

    /**
     * Incrémente la progression
     * @param increment valeur à ajouter
     */
    public void incrementProgress(double increment) {
        progress += increment;
        if (progress > 1) progress = 1;

        updateProgress(progress);
    }

    /**
     * Ferme la fenêtre de démarrage
     */
    public void close() {
        try {
            if (splashStage != null) {
                Platform.runLater(() -> {
                    try {
                        splashStage.close();
                    } catch (Exception e) {
                        HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
                    }
                });
            }
        } catch (Exception e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }
    }
}
