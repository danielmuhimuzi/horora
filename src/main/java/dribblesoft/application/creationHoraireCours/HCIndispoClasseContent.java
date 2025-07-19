package dribblesoft.application.creationHoraireCours;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.Horaire_Cours.Indisponibilite;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;
import javafx.scene.control.Pagination;

import java.util.ArrayList;

public class HCIndispoClasseContent extends Pagination {

    private final ArrayList<Classe> listClasses = new ArrayList<>();
    private final ArrayList<HCIndispoClassePage> pages = new ArrayList<>();

    public HCIndispoClasseContent() {
        try {
            Indisponibilite.deleteAll();
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.DELETE, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }

    public void init() {
        listClasses.clear();
        pages.clear();

        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(2).getValues()) {
                Classe classe = (Classe) base;
                listClasses.add(classe);
                pages.add(new HCIndispoClassePage(classe));
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }

        this.setPageCount(listClasses.size());
        this.setPageFactory(pages::get);
    }

    public Classe getClasse(int index) {
        return listClasses.get(index);
    }

    public HCIndispoClassePage getPage(int index) {
        return pages.get(index);
    }

    public ArrayList<HCIndispoClassePage> getPages() {
        return pages;
    }
}