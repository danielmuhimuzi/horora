package dribblesoft.application.creationHoraireCours;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Prof;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.algorithms.hc.exceptions.CHPVerExc;
import dribblesoft.algorithms.hc.verification.CHPVer;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;
import javafx.scene.control.Pagination;

import java.util.ArrayList;

public class HCVerificationProfContent extends Pagination {

    private final ArrayList<HCVerificationProfPage> pages = new ArrayList<>();

    public boolean needToStart() {
        try {
            pages.clear();
            for (BaseDataModel base : FlyWeight.getFlyWeight(3).getValues()) {
                Prof prof = (Prof) base;
                CHPVer ver = new CHPVer(prof);
                try {
                    ver.verifier();
                } catch (CHPVerExc e) {
                    HCVerificationProfPage page = new HCVerificationProfPage(e);
                    pages.add(page);
                }
            }
        } catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
        } catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }
        return !pages.isEmpty();
    }

    public void start() {
        this.setPageCount(pages.size());
        this.setPageFactory(pages::get);
    }

    public ArrayList<HCVerificationProfPage> getPages() {
        return pages;
    }
}