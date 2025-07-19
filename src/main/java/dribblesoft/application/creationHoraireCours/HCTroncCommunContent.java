package dribblesoft.application.creationHoraireCours;

import dribblesoft.DataRepresntation.DataModel.Classe;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.collections.ObservableList;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

import java.util.ArrayList;
import java.util.List;

public class HCTroncCommunContent extends TabPane {

    private BooleanBinding saved;

    public HCTroncCommunContent() {
        System.out.println(">>> HCTroncCommunContent appelé");
        for (Classe.Degre degre : Classe.Degre.values()) {
            if (degre != Classe.Degre.SEPTIEME && degre != Classe.Degre.HUITIEME) {
                HCTroncCommunTab tab = new HCTroncCommunTab(degre);
                this.getTabs().add(tab);
            }
        }
        buildSavedBinding();
    }

    private void buildSavedBinding() {
        ObservableList<Tab> tabs = this.getTabs();
        List<ReadOnlyBooleanProperty> properties = new ArrayList<>();

        for (Tab tab : tabs) {
            HCTroncCommunTab tct = (HCTroncCommunTab) tab;

            if(tct.wasLastTCSaved() != null)
                properties.add(tct.wasLastTCSaved());
        }

        System.out.println("last saved properties : ");
        System.out.println(properties);

        this.saved = properties.get(0).and(properties.get(1)).and(properties.get(2).and(properties.get(3)));
    }

    public BooleanBinding savedProperty() {
        return saved;
    }
}