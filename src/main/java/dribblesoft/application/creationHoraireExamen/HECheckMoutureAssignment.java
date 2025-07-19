package dribblesoft.application.creationHoraireExamen;

import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.Utility.Paire;
import javafx.beans.property.BooleanProperty;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ListView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HECheckMoutureAssignment {
    private final List<CheckBox> septieme = new ArrayList<>();
    private final List<CheckBox> huitieme = new ArrayList<>();
    private final Map<ListView<Classe>, Map<Classe, Paire<ObservableValue<Boolean>, BooleanProperty>>> primo = new HashMap<>();
    private final Map<ListView<Classe>, Map<Classe, Paire<ObservableValue<Boolean>, BooleanProperty>>> deux = new HashMap<>();
    private final Map<ListView<Classe>, Map<Classe, Paire<ObservableValue<Boolean>, BooleanProperty>>> trois = new HashMap<>();
    private final Map<ListView<Classe>, Map<Classe, Paire<ObservableValue<Boolean>, BooleanProperty>>> quatre = new HashMap<>();

    public HECheckMoutureAssignment(List<HEAssignationMouture> listeAssigners) {
        for (HEAssignationMouture ass : listeAssigners) {
            this.septieme.add(ass.getSeptieme());
            this.huitieme.add(ass.getHuitieme());
            this.primo.put(ass.getPrimo(), ass.getPrimoMap());
            this.deux.put(ass.getDeux(), ass.getDeuxMap());
            this.trois.put(ass.getTrois(), ass.getTroisMap());
            this.quatre.put(ass.getQuatre(), ass.getQuatreMap());
        }
    }

    private void createSeptListener() {
        EventHandler<ActionEvent> listener = event -> {
            CheckBox source = (CheckBox) event.getSource();
            boolean state = source.isSelected();
            for (CheckBox box : septieme) {
                if (box != source) {
                    box.setDisable(state);
                }
            }
        };
        septieme.forEach(box -> box.addEventHandler(ActionEvent.ACTION, listener));
    }

    private void createHuitListener() {
        EventHandler<ActionEvent> listener = event -> {
            CheckBox source = (CheckBox) event.getSource();
            boolean state = source.isSelected();
            for (CheckBox box : huitieme) {
                if (box != source) {
                    box.setDisable(state);
                }
            }
        };
        huitieme.forEach(box -> box.addEventHandler(ActionEvent.ACTION, listener));
    }

    private void createGroupListener(Map<ListView<Classe>, Map<Classe, Paire<ObservableValue<Boolean>, BooleanProperty>>> group) {
        for (Map.Entry<ListView<Classe>, Map<Classe, Paire<ObservableValue<Boolean>, BooleanProperty>>> entry : group.entrySet()) {
            ListView<Classe> sourceList = entry.getKey();
            Map<Classe, Paire<ObservableValue<Boolean>, BooleanProperty>> dataMap = entry.getValue();

            for (Map.Entry<Classe, Paire<ObservableValue<Boolean>, BooleanProperty>> cell : dataMap.entrySet()) {
                Classe classe = cell.getKey();
                BooleanProperty selectedProperty = (BooleanProperty) cell.getValue().getFirst();

                selectedProperty.addListener((obs, oldV, newV) -> {
                    for (Map.Entry<ListView<Classe>, Map<Classe, Paire<ObservableValue<Boolean>, BooleanProperty>>> entryOther : group.entrySet()) {
                        if (entryOther.getKey() != sourceList) {
                            Paire<ObservableValue<Boolean>, BooleanProperty> otherPaire = entryOther.getValue().get(classe);
                            if (otherPaire != null) {
                                otherPaire.getLast().set(newV);
                            }
                        }
                    }
                });
            }
        }
    }

    private void createPrimoListener() {
        createGroupListener(primo);
    }

    private void createDeuxListener() {
        createGroupListener(deux);
    }

    private void createTroisListener() {
        createGroupListener(trois);
    }

    private void createQuatreListener() {
        createGroupListener(quatre);
    }

    public void createListeners() {
        createSeptListener();
        createHuitListener();
        createPrimoListener();
        createDeuxListener();
        createTroisListener();
        createQuatreListener();
    }
}