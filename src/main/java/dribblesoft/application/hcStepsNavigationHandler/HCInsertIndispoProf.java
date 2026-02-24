package dribblesoft.application.hcStepsNavigationHandler;

import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.creationHoraireCours.HCIndispoProfContent;
import dribblesoft.application.creationHoraireCours.HCIndispoProfPage;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;
import javafx.event.ActionEvent;

public class HCInsertIndispoProf extends HCStepsNavigationHandler {
    private final HCIndispoProfContent content;

    public HCInsertIndispoProf(HCIndispoProfContent content) {
        this.content = content;
    }

    @Override
    public void handleAction(ActionEvent var1) {
        try {
            for (HCIndispoProfPage page : this.content.getPages()) {
                page.insertIndi();
            }

            FlyWeight.getFlyWeight(FlyWeight.HORAIRE_PROF).refresh();
        } catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.UPDATE, e.getSource());
        } catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }
    }
}
