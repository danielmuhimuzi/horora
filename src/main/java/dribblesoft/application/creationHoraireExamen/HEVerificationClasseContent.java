package dribblesoft.application.creationHoraireExamen;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.algorithms.hc.verification.HECVer;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;
import javafx.scene.control.Pagination;

import java.util.ArrayList;

public class HEVerificationClasseContent extends Pagination {
    private final int session;
    private final ArrayList<HEVerificationClassePage> pages;

    public HEVerificationClasseContent(int session) {
        this.session = session;
        this.pages = new ArrayList<>();
    }

    public boolean needToStart() {
        try {
            this.pages.clear();
            for (BaseDataModel base : FlyWeight.getFlyWeight(2).getValues()) {
                Classe classe = (Classe) base;
                try {
                    HECVer ver = new HECVer(classe, this.session);
                    ver.computeValidity();
                    if (!ver.isInvalid()) continue;
                    HEVerificationClassePage page = new HEVerificationClassePage(ver);
                    this.pages.add(page);
                } catch (DatabaseAccessException e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
                } catch (TriggerException e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
                }
            }
        } catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
        } catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }

        return !this.pages.isEmpty();
    }

    public void start() {
        this.setPageCount(this.pages.size());
        this.setPageFactory(pages::get);
    }

    public ArrayList<HEVerificationClassePage> getPages() {
        return this.pages;
    }
}