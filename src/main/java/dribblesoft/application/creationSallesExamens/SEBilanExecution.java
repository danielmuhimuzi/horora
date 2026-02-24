package dribblesoft.application.creationSallesExamens;

import dribblesoft.application.stages.SalleExamenStage;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.salleExamenAlgorithms.algorithm.SEDAlgorithm;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/**
 * Affiche le bilan d'exécution de l'algorithme de répartition des élèves
 * dans les salles d'examen.
 */
public class SEBilanExecution extends VBox {
    private final Label statusLabel;
    private final TextArea reportTextArea;
    private final Label messageLabel;

    public SEBilanExecution() {
        // Configuration du conteneur principal
        this.setBackground(new Background(new BackgroundFill[] { Backgrounds.get(2) }));
        this.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15.0, 0.0, 5.0, 5.0));
        this.setSpacing(20.0);
        this.setPadding(new Insets(30.0));
        this.setAlignment(Pos.CENTER);

        // Statut de l'exécution (succès ou échec)
        this.statusLabel = new Label();
        this.statusLabel.setFont(Font.font("System", FontWeight.BOLD, 18));

        // Zone de texte pour afficher le rapport détaillé
        this.reportTextArea = new TextArea();
        this.reportTextArea.setEditable(false);
        this.reportTextArea.setWrapText(true);
        this.reportTextArea.setFont(Font.font("Monospaced", 14));
        this.reportTextArea.setPrefHeight(300);
        this.reportTextArea.setPrefWidth(600);

        // Application du fond CONTAINEUR au TextArea
        BackgroundFill containerFill = Backgrounds.get(Backgrounds.CONTAINEUR);
        this.reportTextArea.setBackground(new Background(containerFill));

        // Message explicatif final
        this.messageLabel = new Label();
        this.messageLabel.setFont(Font.font("System", 15));
        this.messageLabel.setWrapText(true);
        this.messageLabel.setTextAlignment(TextAlignment.CENTER);
        this.messageLabel.setMaxWidth(500);

        // Ajout des éléments au conteneur
        this.getChildren().addAll(
            statusLabel,
            messageLabel,
            reportTextArea
        );
    }

    /**
     * Initialise l'affichage du rapport de répartition
     *
     * @param wasStepSuccessful true si l'algorithme a réussi à placer tous les élèves
     */
    public void start(boolean wasStepSuccessful) {
        SEDAlgorithm algorithm = SalleExamenStage.getInstance().getAlgorithm();

        // Si l'algorithme est disponible, afficher son rapport
        if (algorithm != null) {
            String report = algorithm.generateReport();
            reportTextArea.setText(report);

            // Mise à jour du statut et du message selon le résultat
            if (wasStepSuccessful) {
                statusLabel.setText("Répartition réussie !");
                statusLabel.setTextFill(Color.GREEN);
                messageLabel.setText(
                    "Tous les élèves ont été assignés à des places dans les salles d'examen. " +
                    "Vous pouvez consulter les résultats dans les menus appropriés. " +
                    "La répartition a été enregistrée avec succès."
                );
            } else {
                statusLabel.setText("Répartition partielle");
                statusLabel.setTextFill(Color.ORANGE);
                messageLabel.setText(
                    "Certains élèves n'ont pas pu être placés dans les salles d'examen. " +
                    "Vous pouvez consulter les résultats partiels dans les menus appropriés. " +
                    "Pour améliorer les résultats, vous pouvez recommencer avec plus de salles " +
                    "ou des salles plus volumineuses. " +
                    "La répartition partielle a été enregistrée."
                );
            }
        } else {
            // Message d'erreur si l'algorithme n'est pas disponible
            reportTextArea.setText("Aucun rapport disponible. L'algorithme n'a pas été initialisé correctement.");
            statusLabel.setText("Erreur");
            statusLabel.setTextFill(Color.RED);
            messageLabel.setText("Une erreur est survenue lors de la génération du rapport.");
        }
    }
}
