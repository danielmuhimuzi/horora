package dribblesoft.application.creationHoraireCours;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.algorithms.hc.exceptions.CHCVerExc;
import dribblesoft.algorithms.hc.verification.CHCVer;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;
import javafx.scene.control.Pagination;

import java.util.ArrayList;

public class HCVerificationClasseContent extends Pagination {

    private final ArrayList<HCVerificationClassePage> pages = new ArrayList<>();

    /**
     * Vérifie chaque classe à l’aide de l’algorithme de validation.
     * Si une classe échoue, une page correspondante est ajoutée.
     * @return true s’il y a au moins une erreur à corriger.
     */
    public boolean needToStart() {
        try {
            pages.clear();
            for (BaseDataModel base : FlyWeight.getFlyWeight(2).getValues()) {
                Classe classe = (Classe) base;
                CHCVer verificateur = new CHCVer(classe);
                try {
                    verificateur.verifier();
                } catch (CHCVerExc e) {
                    pages.add(new HCVerificationClassePage(e));
                }
            }
        } catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
        } catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }
        return !pages.isEmpty();
    }

    /**
     * Démarre l’affichage paginé des pages d’erreur générées.
     */
    public void start() {
        this.setPageCount(pages.size());
        this.setPageFactory(pages::get);
    }

    public ArrayList<HCVerificationClassePage> getPages() {
        return pages;
    }
}