package dribblesoft.application.tabulation.distribution;

import dribblesoft.DataRepresntation.DataModel.SalleExamen;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.examScheduleView.DateManipulator;
import dribblesoft.application.tabulation.TabPageHeader;
import dribblesoft.flyWeight.FlyWeight;

import java.time.LocalDate;

public class DistributionPageHeader {
    private String argSalle;
    private String argDate;
    private final TabPageHeader header;

    public DistributionPageHeader(int salleId, LocalDate date) {
        String arg1 = "DISTRIBUTION DES EXAMENS DANS LES SALLES";
        this.buildArgSalle(salleId);
        this.buildArgDate(date);
        this.header = new TabPageHeader(arg1, argDate, argSalle);
    }

    private void buildArgSalle(int salleId) {
        try {
            SalleExamen salle = (SalleExamen) FlyWeight.getFlyWeight(FlyWeight.SALLE_EX).get(salleId);
            argSalle = salle.getNom();

            if (salle.getAbrege() != null && !salle.getAbrege().isBlank()) {
                argSalle += " (" + salle.getAbrege() + ")";
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }

    private void buildArgDate(LocalDate date) {
        argDate = "DATE : " + DateManipulator.jourDeLaSemaine(date) + ", " + DateManipulator.formatJJMMAAAA(date);
    }

    public TabPageHeader getHeader() {
        return this.header;
    }
}