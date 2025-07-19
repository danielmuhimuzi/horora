package dribblesoft.application.creationSallesExamens;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.SalleExamenData;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.panes.creation.CSalleExamen;
import dribblesoft.flyWeight.FlyWeight;
import javafx.scene.Node;
import javafx.scene.control.Pagination;

import java.util.ArrayList;
import java.util.List;

public class SECreationETConfigSalles extends Pagination {
    private int currentNbrSalles = -1;
    private final List<CSalleExamen> pages = new ArrayList<>();

    public void adaptedStart(int nbrSalles) {
        if (nbrSalles == this.currentNbrSalles) {
            return;
        }
        this.currentNbrSalles = nbrSalles;

        try {
            SalleExamenData.deleteAll();
            FlyWeight.getFlyWeight(FlyWeight.SALLE_EX).refresh();
            for (BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.SALLE_EX).getValues()) {
                base.delete();
            }

            FlyWeight.getFlyWeight(FlyWeight.SALLE_EX).refresh();
            FlyWeight.getFlyWeight(FlyWeight.ASS_PLACES_CLASSE).refresh();
            FlyWeight.getFlyWeight(FlyWeight.ASS_PLACES_SALLE).refresh();
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.DELETE, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }

        this.pages.clear();
        for (int i = 0; i < nbrSalles; i++) {
            this.pages.add(new CSalleExamen());
        }

        this.setPageCount(this.pages.size());
        this.setPageFactory(index -> (Node) this.pages.get(index));
    }

    public int getCurrentNbrSalles() {
        return this.currentNbrSalles;
    }

    public List<CSalleExamen> getPages() {
        return this.pages;
    }
}