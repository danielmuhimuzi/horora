package dribblesoft.application.heStepNavigationHandler;

import dribblesoft.application.creationHoraireExamen.HECreationMoutureContent;
import dribblesoft.application.creationHoraireExamen.HECreationMoutureTab;
import dribblesoft.application.hcStepsNavigationHandler.HCStepsNavigationHandler;
import javafx.event.ActionEvent;
import javafx.scene.control.Tab;

public class HEUpdateStructHandler extends HCStepsNavigationHandler {
    private final HECreationMoutureContent content;

    public HEUpdateStructHandler(HECreationMoutureContent content) {
        this.content = content;
    }

    @Override
    public void handleAction(ActionEvent event) {
        for (Tab tab : this.content.getTabs()) {
            HECreationMoutureTab tabStruct = (HECreationMoutureTab) tab;
            tabStruct.updateStruct();
        }
    }

}
