package dribblesoft.application.tabulation;


import dribblesoft.DataRepresntation.general.GeneralInfo;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class TabPageHeader extends VBox {

    public TabPageHeader(String... args) {
        this.setAlignment(Pos.CENTER);

        try {
            String nomEcole = GeneralInfo.get().getNom().getValeur();
            String anneeScolaire = "ANNEE SCOLAIRE " + GeneralInfo.get().getAnneeScolaire().getValeur();

            this.getChildren().addAll(new Label(nomEcole), new Label(anneeScolaire));

            for (String s : args) {
                this.getChildren().add(new Label(s));
            }
        } catch (dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (dribblesoft.DatabaseAccess.Exceptions.TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }
}
