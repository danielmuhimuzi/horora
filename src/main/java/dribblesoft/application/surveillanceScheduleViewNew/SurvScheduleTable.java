package dribblesoft.application.surveillanceScheduleViewNew;


import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.SalleExamen;
import dribblesoft.DataRepresntation.DataModel.Surveillant;
import dribblesoft.DataRepresntation.Utility.SessionExamen;
import dribblesoft.DataRepresntation.horaireExamen.DayEx;
import dribblesoft.DataRepresntation.horaireExamen.HoraireExamenProf;
import dribblesoft.DataRepresntation.horaireExamen.HoraireSurvExSurveillant;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.examScheduleView.DateManipulator;
import dribblesoft.flyWeight.FlyWeight;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SurvScheduleTable extends GridPane {
    private static final int CELL_WIDTH = 27;
    private static final int CELL_HEIGHT = 7;

    public SurvScheduleTable(int session) {
        this.setAlignment(Pos.CENTER);
        this.setHgap(0);
        this.setVgap(0);
        this.setPadding(new Insets(10));
        this.setBackground(new Background(new BackgroundFill(Color.WHITE, CornerRadii.EMPTY, Insets.EMPTY)));

        try {
            HoraireExamenProf structure = getHoraireStructure(session);
            List<HoraireSurvExSurveillant> horairesSurv = getHoraireSurveillants(session);
            List<Surveillant> surveillants = getSurveillants();
            assert structure != null;
            List<LocalDate> dates = getExamDates(structure);

            // Build header
            for (int col = 0; col < dates.size(); col++) {
                LocalDate date = dates.get(col);
                VBoxCell headerCell = new VBoxCell(
                        DateManipulator.jourDeLaSemaine(date),
                        DateManipulator.formatJJMMAAAA(date),
                        true,
                        true,
                        false
                );
                this.add(headerCell, col + 1, 0);
            }

            // Build rows
            for (int row = 0; row < surveillants.size(); row++) {
                Surveillant surv = surveillants.get(row);

                VBoxCell nameCell = new VBoxCell(shortName(surv), null, true, false, true);
                this.add(nameCell, 0, row + 1);

                HoraireSurvExSurveillant horaireSurv = findSurvHoraire(horairesSurv, surv.getId());

                for (int col = 0; col < dates.size(); col++) {
                    LocalDate date = dates.get(col);
                    String salleName = "";

                    if (horaireSurv != null) {
                        Integer salleId = horaireSurv.getData().get(date);
                        if (salleId != null) {
                            SalleExamen salle = (SalleExamen) FlyWeight.getFlyWeight(FlyWeight.SALLE_EX).get(salleId);
                            if (salle != null) {
                                salleName = salle.getNom();
                            }
                        }
                    }

                    VBoxCell salleCell = new VBoxCell(salleName, null, false, false, false);
                    this.add(salleCell, col + 1, row + 1);
                }
            }

        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }

    private HoraireExamenProf getHoraireStructure(int session) throws DatabaseAccessException, TriggerException {
        int flyWeightArg = (session == SessionExamen.PREMIER_SEMESTRE) ? FlyWeight.HORAIRE_EX_PR_S1 : FlyWeight.HORAIRE_EX_PR_S2;
        for (BaseDataModel base : FlyWeight.getFlyWeight(flyWeightArg).getValues()) {
            HoraireExamenProf structure = (HoraireExamenProf) base;
            structure.selectStruct();
            structure.buildKernel();
            return structure;
        }
        return null;
    }

    private List<HoraireSurvExSurveillant> getHoraireSurveillants(int session) throws DatabaseAccessException, TriggerException {
        int flyWeightArg = (session == SessionExamen.PREMIER_SEMESTRE) ? FlyWeight.HORAIRE_EX_SURV_SURV1 : FlyWeight.HORAIRE_EX_SURV_SURV2;
        List<HoraireSurvExSurveillant> horaires = new ArrayList<>();
        for (BaseDataModel base : FlyWeight.getFlyWeight(flyWeightArg).getValues()) {
            horaires.add((HoraireSurvExSurveillant) base);
        }
        return horaires;
    }

    private List<Surveillant> getSurveillants() throws DatabaseAccessException, TriggerException {
        List<Surveillant> surveillants = new ArrayList<>();
        for (BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.SURVEILLANTS).getValues()) {
            surveillants.add((Surveillant) base);
        }
        return surveillants;
    }

    private List<LocalDate> getExamDates(HoraireExamenProf structure) {
        return structure.getKernel().getChildren().values().stream()
                .map(comp -> (DayEx) comp)
                .filter(day -> !day.isBlocus())
                .map(DayEx::getDate)
                .toList();
    }

    private HoraireSurvExSurveillant findSurvHoraire(List<HoraireSurvExSurveillant> horaires, int idSurv) {
        return horaires.stream().filter(h -> h.getId() == idSurv).findFirst().orElse(null);
    }

    private String shortName(Surveillant surv) {
        return surv.getNom().charAt(0) + "." + surv.getPostNom().charAt(0) + "." + surv.getPrenom();
    }
}

class VBoxCell extends StackPane {
    public VBoxCell(String topText, String bottomText, boolean boldText, boolean isHeader, boolean isFirstColumn) {
        double dpi = javafx.stage.Screen.getPrimary().getDpi();
        double width = 27 / 25.4 * dpi;
        double height = 7 / 25.4 * dpi;

        this.setPrefSize(width, height);
        this.setMaxSize(width, height);
        this.setMinSize(width, height);

        String borderStyle = "-fx-border-color: black; -fx-border-width: ";
        if (isHeader || isFirstColumn) {
            borderStyle += "2px 2px 2px 2px;";
        } else {
            borderStyle += "0px 1px 1px 0px;";
        }

        this.setStyle(borderStyle);
        this.setBackground(new Background(new BackgroundFill(Color.WHITE, CornerRadii.EMPTY, Insets.EMPTY)));

        VBox box = new VBox();
        box.setAlignment(Pos.CENTER);
        box.setSpacing(2);

        if (topText != null) {
            Label topLabel = new Label(topText);
            topLabel.setWrapText(true);
            topLabel.setAlignment(Pos.CENTER);
            topLabel.setMaxWidth(width - 6);
            if (boldText) topLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 10px;");
            else topLabel.setStyle("-fx-font-size: 10px;");
            box.getChildren().add(topLabel);
        }

        if (bottomText != null) {
            Label bottomLabel = new Label(bottomText);
            bottomLabel.setWrapText(true);
            bottomLabel.setAlignment(Pos.CENTER);
            bottomLabel.setMaxWidth(width - 6);
            bottomLabel.setStyle("-fx-font-size: 9px;");
            box.getChildren().add(bottomLabel);
        }

        this.getChildren().add(box);
    }
}