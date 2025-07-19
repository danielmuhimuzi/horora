package dribblesoft.application.seStepNavigationHandler;

import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.creationSallesExamens.SECreationETConfigSalles;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.hcStepsNavigationHandler.HCStepsNavigationHandler;
import dribblesoft.application.panes.creation.CSalleExamen;
import dribblesoft.flyWeight.FlyWeight;
import javafx.event.ActionEvent;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

public class SESalleSavedFilter extends HCStepsNavigationHandler {
    private final SECreationETConfigSalles content;

    public SESalleSavedFilter(SECreationETConfigSalles content) {
        this.content = content;
    }

    @Override
    public void handleAction(ActionEvent event) {
        for (CSalleExamen page : content.getPages()) {
            if (!page.isSaved()) {
                Alert alert = new Alert(
                        Alert.AlertType.WARNING,
                        "Certaines salles n'ont pas encore été enregistrées.\nVeuillez enregistrer chaque salle avant de continuer.",
                        ButtonType.OK
                );
                alert.setTitle("Salles non enregistrées");
                alert.setHeaderText("Enregistrement incomplet des salles");
                alert.showAndWait();
                event.consume();
                return;
            }
        }

        try {
            FlyWeight.getFlyWeight(12).refresh();
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }
}