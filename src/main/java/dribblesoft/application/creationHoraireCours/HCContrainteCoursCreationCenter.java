package dribblesoft.application.creationHoraireCours;

import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;
import javafx.scene.control.Accordion;

import java.util.Objects;

public class HCContrainteCoursCreationCenter extends Accordion {

    private final Classe classe;

    public HCContrainteCoursCreationCenter(Classe classe) {
        this.classe = classe;
        this.createPanes();
        this.setId("constr-accordion");
        this.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/application/cssFiles/my-accordion-style.css")).toExternalForm());
    }

    private void createPanes() {
        try {
            for (int idCours : classe.getListeCours()) {
                Cours cours = (Cours) FlyWeight.getFlyWeight(1).get(idCours);
                HCContrainteCoursCreation pane = new HCContrainteCoursCreation(cours);
                this.getPanes().add(pane);
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        } catch (Exception e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
        }
    }

    public boolean allValid() {
        return this.getPanes().stream()
                .filter(p -> p instanceof HCContrainteCoursCreation)
                .map(p -> (HCContrainteCoursCreation) p)
                .allMatch(HCContrainteCoursCreation::isValid);
    }
}