package dribblesoft.application.creationHoraireExamen;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.StructHorEx;
import dribblesoft.DataRepresntation.DataModel.StructHorExAssigner;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;
import javafx.beans.property.BooleanProperty;
import javafx.scene.control.TabPane;

import java.util.ArrayList;

public class HECreationMoutureContent extends TabPane {
    private final int session;
    private int currentNbrStruct = -1;

    public HECreationMoutureContent(int session) {
        this.session = session;
        this.setTabClosingPolicy(TabPane.TabClosingPolicy.ALL_TABS);
    }

    public void adaptedStart(int nbrStruct) {
        if (nbrStruct == this.currentNbrStruct) return;

        this.currentNbrStruct = nbrStruct;
        this.getTabs().clear();
        ArrayList<HEAssignationMouture> listAssigner = new ArrayList<>();
        int fwArg = (session == 1) ? 25 : 26;

        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(fwArg).getValues()) {
                StructHorEx struct = (StructHorEx) base;
                struct.delete();
            }
            StructHorExAssigner assigner = new StructHorExAssigner();
            assigner.setSession(session);
            assigner.delete();
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.DELETE, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }

        for (int i = 0; i <= nbrStruct; i++) {
            try {
                StructHorEx struct = new StructHorEx();
                struct.setSession(session);
                if (i == nbrStruct) {
                    struct.setProf(true);
                }
                struct.insert();
            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.INSERT, dae.getSource());
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
            }
        }

        ArrayList<BaseDataModel> set = new ArrayList<>();
        try {
            FlyWeight.getFlyWeight(fwArg).refresh();
            set.addAll(FlyWeight.getFlyWeight(fwArg).getValues());
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }

        int index = 0;
        for (BaseDataModel base : set) {
            StructHorEx struct = (StructHorEx) base;
            if (struct.getProf()) break;

            boolean single = nbrStruct == 1;
            index++;
            HECreationMoutureTab tab = new HECreationMoutureTab(index, single, struct);
            tab.setClosable(false);
            this.getTabs().add(tab);

            HEAssignationMouture ass = tab.getAssigner();
            listAssigner.add(ass);

            tab.setOnClosed(event -> {
                if (ass.getSeptieme().isSelected()) ass.getSeptieme().fire();
                if (ass.getHuitieme().isSelected()) ass.getHuitieme().fire();

                ass.getPrimoMap().values().forEach(v -> {
                    BooleanProperty prop = (BooleanProperty) v.getFirst();
                    if (prop.get()) prop.set(false);
                });
                ass.getDeuxMap().values().forEach(v -> {
                    BooleanProperty prop = (BooleanProperty) v.getFirst();
                    if (prop.get()) prop.set(false);
                });
                ass.getTroisMap().values().forEach(v -> {
                    BooleanProperty prop = (BooleanProperty) v.getFirst();
                    if (prop.get()) prop.set(false);
                });
                ass.getQuatreMap().values().forEach(v -> {
                    BooleanProperty prop = (BooleanProperty) v.getFirst();
                    if (prop.get()) prop.set(false);
                });

                try {
                    tab.getStruct().delete();
                } catch (DatabaseAccessException dae) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.DELETE, dae.getSource());
                } catch (TriggerException te) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                }
            });
        }

        HECheckMoutureAssignment check = new HECheckMoutureAssignment(listAssigner);
        check.createListeners();
        this.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
    }
}