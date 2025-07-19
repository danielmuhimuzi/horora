package dribblesoft.application.creationHoraireCours;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.Horaire_Cours.StructHoraireCours;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;
import javafx.beans.property.BooleanProperty;
import javafx.scene.control.TabPane;

import java.util.ArrayList;

public class HCCreationMouture extends TabPane {
    private int currentNbrStruct = -1;

    public HCCreationMouture() {
        this.setTabClosingPolicy(TabClosingPolicy.ALL_TABS);
    }

    public void adaptedStart(int nbrStruct) {
        if (nbrStruct == this.currentNbrStruct) return;
        this.currentNbrStruct = nbrStruct;
        this.getTabs().clear();

        ArrayList<AssignationMouture> listAssigner = new ArrayList<>();

        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(23).getValues()) {
                base.delete();
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.DELETE, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }

        for (int i = 0; i <= nbrStruct; i++) {
            try {
                StructHoraireCours struct = new StructHoraireCours();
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
            FlyWeight.getFlyWeight(23).refresh();
            set.addAll(FlyWeight.getFlyWeight(23).getValues());
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }

        int i = 0;
        for (BaseDataModel base : set) {
            i++;
            boolean single = nbrStruct == 1;
            StructHoraireCours struct = (StructHoraireCours) base;
            if (struct.getProf().getValeur()) break;

            HCCreationMoutureTab tab = new HCCreationMoutureTab(i, single, struct);
            tab.setClosable(false);
            this.getTabs().add(tab);

            AssignationMouture ass = tab.getAssigner();
            listAssigner.add(ass);

            tab.setOnClosed(event -> {
                if (tab.getAssigner().getSeptieme().isSelected()) {
                    tab.getAssigner().getSeptieme().fire();
                }
                if (tab.getAssigner().getHuitieme().isSelected()) {
                    tab.getAssigner().getHuitieme().fire();
                }

                tab.getAssigner().getPrimoMap().values().forEach(v -> {
                    BooleanProperty selectedProperty = (BooleanProperty) v.getFirst();
                    if (selectedProperty.get()) selectedProperty.set(false);
                });
                tab.getAssigner().getDeuxMap().values().forEach(v -> {
                    BooleanProperty selectedProperty = (BooleanProperty) v.getFirst();
                    if (selectedProperty.get()) selectedProperty.set(false);
                });
                tab.getAssigner().getTroisMap().values().forEach(v -> {
                    BooleanProperty selectedProperty = (BooleanProperty) v.getFirst();
                    if (selectedProperty.get()) selectedProperty.set(false);
                });
                tab.getAssigner().getQuatreMap().values().forEach(v -> {
                    BooleanProperty selectedProperty = (BooleanProperty) v.getFirst();
                    if (selectedProperty.get()) selectedProperty.set(false);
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

        CheckMoutureAssignment check = new CheckMoutureAssignment(listAssigner);
        check.createListeners();
    }
}