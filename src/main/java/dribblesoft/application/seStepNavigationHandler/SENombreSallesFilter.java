package dribblesoft.application.seStepNavigationHandler;

import dribblesoft.application.creationSallesExamens.SENombreSalles;
import dribblesoft.application.hcStepsNavigationHandler.HCStepsNavigationHandler;
import javafx.event.ActionEvent;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

public class SENombreSallesFilter extends HCStepsNavigationHandler {
    private final SENombreSalles content;

    public SENombreSallesFilter(SENombreSalles content) {
        this.content = content;
    }

    @Override
    public void handleAction(ActionEvent event) {
        String input = content.getInputField().getText().trim();
        try {
            int value = Integer.parseInt(input);
            if (value < 1 || value > 200) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR,
                    "Veuillez entrer un entier valide compris entre 1 et 200.",
                    ButtonType.OK);
            alert.setTitle("Erreur de saisie");
            alert.setHeaderText("Nombre de salles invalide");
            alert.showAndWait();
            event.consume();
        }
    }
}