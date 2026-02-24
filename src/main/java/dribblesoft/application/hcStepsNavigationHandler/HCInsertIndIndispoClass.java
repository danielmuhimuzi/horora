package dribblesoft.application.hcStepsNavigationHandler;

import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.creationHoraireCours.HCIndispoClasseContent;
import dribblesoft.application.creationHoraireCours.HCIndispoClassePage;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;
import javafx.event.ActionEvent;

public class HCInsertIndIndispoClass extends HCStepsNavigationHandler {
    private final HCIndispoClasseContent content;

    public HCInsertIndIndispoClass(HCIndispoClasseContent content) {
        this.content = content;
    }

    @Override
    public void handleAction(ActionEvent var1) {
        try {
            for (HCIndispoClassePage page : this.content.getPages()) {
                page.insertIndi();
            }

            FlyWeight.getFlyWeight(FlyWeight.HORAIRE_CLASSE).refresh();
        } catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.UPDATE, e.getSource());
        } catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }
    }
}
