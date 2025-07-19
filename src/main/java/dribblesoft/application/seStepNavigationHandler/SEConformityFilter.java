package dribblesoft.application.seStepNavigationHandler;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.SalleExamen;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.creationSallesExamens.SECreationETConfigSalles;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.stages.SalleExamenStage;
import dribblesoft.application.panes.creation.CSalleExamen;
import dribblesoft.flyWeight.FlyWeight;
import dribblesoft.application.hcStepsNavigationHandler.HCStepsNavigationHandler;
import javafx.event.ActionEvent;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

public class SEConformityFilter extends HCStepsNavigationHandler {
    private int nbrEleves = 0;
    private int nbrPlaces = 0;
    private final SECreationETConfigSalles content;

    public SEConformityFilter(SECreationETConfigSalles content) {
        this.content = content;
    }

    @Override
    public void handleAction(ActionEvent event) {
        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(2).getValues()) {
                Classe classe = (Classe) base;
                nbrEleves += classe.getListeEleves().size();
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
            return;
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
            return;
        }

        for (CSalleExamen cSalle : content.getPages()) {
            SalleExamen salle = cSalle.getSalle();
            nbrPlaces += salle.getNbrRangees() * salle.getNbrBancsParRangee() * salle.getNbrPlacesParBanc();
        }

        if (nbrPlaces < nbrEleves) {
            Alert alert = new Alert(
                    Alert.AlertType.WARNING,
                    "Le nombre total de places disponibles dans les salles d'examen est inférieur au nombre total d'élèves.\n" +
                            "Veuillez soit créer de nouvelles salles, soit agrandir celles existantes (en modifiant le nombre de rangées, de bancs ou de places par banc).\n\n" +
                            "L'opération va maintenant être interrompue. Veuillez relancer le processus une fois les modifications effectuées.",
                    ButtonType.OK
            );
            alert.setTitle("Nombre de places insuffisant");
            alert.setHeaderText("Incohérence entre le nombre d'élèves et les places disponibles dans les salles d'examen");
            alert.showAndWait();
            event.consume();
            SalleExamenStage.getInstance().close();
        }
    }
}