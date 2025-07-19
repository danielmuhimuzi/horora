package dribblesoft.application.examScheduleView;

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
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

public class ExScHeader extends VBox {

    private String owner;
    private String annee;
    private Label lAnnee;
    private final int semester;

    private ExScHeader(int semester) {
        this.semester = semester;
        try {
            GeneralInfo ecole = GeneralInfo.get();
            this.annee = ecole.getAnneeScolaire().getValeur();
        } catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
        } catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }

        this.setAlignment(Pos.CENTER);
        this.setBackground(new Background(
                new BackgroundFill(Color.WHITE, CornerRadii.EMPTY, Insets.EMPTY)
        ));
    }

    public ExScHeader(Classe cl, int semester) {
        this(semester);
        try {
            Option opt = (Option) FlyWeight.getFlyWeight(22).get(cl.getOption().getValeur());
            this.owner = cl.getDegre().getValeur().chiffre() + "e " + opt.getNom().getValeur();

            String ordre = cl.getOrdre().getValeur();
            if (ordre != null && !ordre.isEmpty()) {
                this.owner += " " + ordre;
            }
        } catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
        } catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }
        this.createLabels();
    }

    public ExScHeader(Prof pr, int semester) {
        this(semester);
        this.owner = pr.getNom().getValeur() + " " + pr.getPostNom().getValeur() + " " + pr.getPrenom().getValeur();
        this.createLabels();
    }

    private void createLabels() {
        Label lOwner = new Label(this.owner);

        if (semester == 1) {
            this.lAnnee = new Label("HORAIRE DES EXAMENS DU PREMIER SEMESTRE " + annee);
        } else if (semester == 2) {
            this.lAnnee = new Label("HORAIRE DES EXAMENS DU SECOND SEMESTRE " + annee);
        }

        this.getChildren().addAll(lOwner, lAnnee);
    }
}