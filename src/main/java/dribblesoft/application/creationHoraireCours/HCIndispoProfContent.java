package dribblesoft.application.creationHoraireCours;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Prof;
import dribblesoft.DataRepresntation.Horaire_Cours.Indisponibilite;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;
import javafx.scene.control.Pagination;

import java.util.ArrayList;

public class HCIndispoProfContent extends Pagination {

    private final ArrayList<Prof> listProfs = new ArrayList<>();
    private final ArrayList<HCIndispoProfPage> pages = new ArrayList<>();

    public HCIndispoProfContent() {
        try {
            Indisponibilite.deleteAll();
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.DELETE, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }

    public void init() {
        listProfs.clear();
        pages.clear();
        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(3).getValues()) {
                Prof prof = (Prof) base;
                listProfs.add(prof);
                pages.add(new HCIndispoProfPage(prof));
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }

        this.setPageCount(listProfs.size());
        this.setPageFactory(pages::get);
    }

    public Prof getProf(int index) {
        return listProfs.get(index);
    }

    public HCIndispoProfPage getPage(int index) {
        return pages.get(index);
    }

    public ArrayList<HCIndispoProfPage> getPages() {
        return pages;
    }
}