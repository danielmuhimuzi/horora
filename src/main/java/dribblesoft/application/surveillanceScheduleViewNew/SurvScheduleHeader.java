/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.scene.layout.VBox
 */
package dribblesoft.application.surveillanceScheduleViewNew;

import dribblesoft.DataRepresntation.general.GeneralInfo;
import dribblesoft.DataRepresntation.horaireExamen.HoraireExamen;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class SurvScheduleHeader extends VBox {
    private String annee;

    private Label lAnnee;

    private int session;

    public SurvScheduleHeader(int session) {
        try {
            this.session = session;
            GeneralInfo ecole = GeneralInfo.get();
            this.annee = ecole.getAnneeScolaire().getValeur();
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }

        this.setAlignment(Pos.CENTER);
        this.setBackground(new Background(new BackgroundFill(Color.WHITE, new CornerRadii(0), new Insets(0))));

        this.createLabels();
    }

    private void createLabels() {
        Label lText = new Label("HORAIRE DE SURVEILLENCE");

        if(this.session == HoraireExamen.SESSION_PREMIER_SEMESTRE)
            this.lAnnee = new Label("EXAMENS DU PREMIER SEMESTRE " + this.annee);
        else if(this.session == HoraireExamen.SESSION_SECOND_SEMESTRE)
            this.lAnnee = new Label("EXAMENS DU SECOND SEMESTRE " + this.annee);

        this.getChildren().addAll(lAnnee, lText);
    }
}
