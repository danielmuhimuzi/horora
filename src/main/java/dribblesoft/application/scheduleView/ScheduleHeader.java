package dribblesoft.application.scheduleView;

import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Option;
import dribblesoft.DataRepresntation.DataModel.Prof;
import dribblesoft.DataRepresntation.general.GeneralInfo;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class ScheduleHeader extends VBox {
    private String owner;
    private String annee;

    private ScheduleHeader() {
        try {
            GeneralInfo ecole = GeneralInfo.get();
            this.annee = ecole.getAnneeScolaire().getValeur();
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }

        this.setAlignment(Pos.CENTER);
        this.setBackground(new Background(new BackgroundFill(Color.WHITE, new CornerRadii(0), new Insets(0))));
    }

    public ScheduleHeader(Classe cl) {
        this();

        try {
            Option opt = (Option) FlyWeight.getFlyWeight(FlyWeight.OPTION).get(cl.getOption().getValeur());
            this.owner = cl.getDegre().getValeur().chiffre() + "e ";
            this.owner += opt.getNom().getValeur() + " ";
            this.owner += cl.getOrdre().getValeur() != null ? cl.getOrdre().getValeur() : "";
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }

        this.createLabels();
    }

    public ScheduleHeader(Prof pr) {
        this();

        this.owner = pr.getNom().getValeur() + " " + pr.getPostNom().getValeur() + " " + pr.getPrenom().getValeur();

        this.createLabels();
    }

    private void createLabels() {
        Label lOwner = new Label(owner);
        Label lAnnee = new Label("HORAIRE DES COURS " + this.annee);

        this.getChildren().addAll(lOwner, lAnnee);
    }
}