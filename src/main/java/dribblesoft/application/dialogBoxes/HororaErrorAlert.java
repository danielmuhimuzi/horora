package dribblesoft.application.dialogBoxes;

import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.application.utilities.Fonts;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.PrintWriter;
import java.io.StringWriter;

public class HororaErrorAlert {
    public static void showError(HororaErrorType type, Throwable exception) {
        HororaErrorAlert.showError(type, null, exception);
    }

    public static void showError(HororaErrorType type, String complement, Throwable exception) {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle(type.getTitle());
        stage.getIcons().add(new Image("/application/icons/logo_horora_titlebar.png"));

        Label header = new Label(type.getHeader());
        header.setFont(Fonts.getFont(2));
        header.setWrapText(true);

        Label message = new Label(type.getMessage());
        message.setFont(Fonts.getFont(3));
        message.setWrapText(true);

        if (complement != null && !complement.isEmpty()) {
            message.setText(message.getText() + "\n\n" + complement);
        }

        StringWriter sw = new StringWriter();
        exception.printStackTrace(new PrintWriter(sw));
        TextArea traceArea = new TextArea(sw.toString());
        traceArea.setEditable(false);
        traceArea.setWrapText(true);
        traceArea.setVisible(false);
        traceArea.setPrefRowCount(15);

        MyButton detailsButton = new MyButton("Plus d'informations");
        detailsButton.setOnAction(e -> {
            traceArea.setVisible(!traceArea.isVisible());
            detailsButton.setText(traceArea.isVisible() ? "Masquer" : "Plus d'informations");
        });

        MyButton closeButton = new MyButton("Fermer");
        closeButton.setOnAction(e -> stage.close());

        HBox buttons = new HBox(10.0, detailsButton, closeButton);
        buttons.setPadding(new Insets(10.0));
        buttons.setStyle("-fx-alignment: center");

        VBox root = new VBox(10.0);
        root.setBackground(new Background(new BackgroundFill[]{Backgrounds.get(2)}));
        root.setPadding(new Insets(20.0));
        root.setPrefWidth(600.0);
        root.getChildren().addAll(header, message, traceArea, buttons);

        stage.setScene(new Scene(root));
        stage.initStyle(StageStyle.UTILITY);
        stage.showAndWait();
    }

    public enum HororaErrorType {
        SELECT("Erreur de chargement", "Chargement impossible", "Une erreur est survenue lors du chargement des données.\nLes données pourraient être corrompues ou une erreur technique a affecté la base de données. Veuillez contacter l’éditeur du logiciel si cela persiste."),
        INSERT("Erreur d'enregistrement", "Échec d'enregistrement", "Une erreur est survenue lors de l’enregistrement des données.\nIl se pourrait que la base de données ait rejeté l’opération. Veuillez contacter l’éditeur du logiciel si cela persiste."),
        UPDATE("Erreur de mise à jour", "Échec de mise à jour", "Une erreur est survenue lors de la mise à jour des données.\nIl se pourrait que la base de données ait rejeté l’opération. Veuillez contacter l’éditeur du logiciel si cela persiste."),
        DELETE("Erreur de suppression", "Échec de suppression", "Une erreur est survenue lors de la suppression d’une donnée.\nIl se pourrait que la base de données ait rejeté l’opération. Veuillez contacter l’éditeur du logiciel si cela persiste."),
        TRIGGER("Erreur de traitement", "Erreur de formattage", "Une erreur est survenue lors du formattage ou du traitement des données.\nVeuillez contacter l’éditeur du logiciel si cela persiste."),
        GENERIC("Erreur inconnue", "Erreur inattendue", "Une erreur inattendue est survenue.\nVeuillez contacter l’éditeur du logiciel si cela persiste.");

        private final String title;
        private final String header;
        private final String message;

        HororaErrorType(String title, String header, String message) {
            this.title = title;
            this.header = header;
            this.message = message;
        }

        public String getTitle() {
            return title;
        }

        public String getHeader() {
            return header;
        }

        public String getMessage() {
            return message;
        }
    }
}