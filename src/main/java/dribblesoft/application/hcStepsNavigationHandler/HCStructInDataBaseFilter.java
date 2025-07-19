/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.event.ActionEvent
 *  javafx.scene.control.Alert
 *  javafx.scene.control.Alert$AlertType
 *  javafx.scene.control.ButtonType
 */
package dribblesoft.application.hcStepsNavigationHandler;


import dribblesoft.application.creationHoraireCours.HCNbrDeMoutures;
import dribblesoft.application.dialogBoxes.ErrorDialog;
import javafx.event.ActionEvent;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

public class HCStructInDataBaseFilter
extends HCStepsNavigationHandler {
    private final HCNbrDeMoutures selector;

    public HCStructInDataBaseFilter(HCNbrDeMoutures selector) {
        this.selector = selector;
    }

    @Override
    public void handleAction(ActionEvent event) {
        if (this.selector.isUsingExistingStructs() && this.selector.isNoStructsInDatabase()) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Aucune mouture horaire n'est enregistrée actuellement. Vous devez d'abord en créer.", new ButtonType[]{ButtonType.OK});
            alert.setTitle("Moutures inexistantes");
            alert.setHeaderText("Pas de moutures disponibles");
            alert.showAndWait();
            ErrorDialog error = new ErrorDialog("Moutures inexistantes", "Pas de moutures disponibles", "Aucune mouture horaire n'est enregistrée actuellement. Vous devez d'abord en créer.");
            error.showAndWait();
            event.consume();
        }
    }
}
