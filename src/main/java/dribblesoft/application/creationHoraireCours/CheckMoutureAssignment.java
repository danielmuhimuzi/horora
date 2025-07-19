package dribblesoft.application.creationHoraireCours;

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
import java.util.Map;

public class CheckMoutureAssignment {

    private final ArrayList<CheckBox> septieme = new ArrayList<>();
    private final ArrayList<CheckBox> huitieme = new ArrayList<>();
    private final HashMap<ListView<Classe>, HashMap<Classe, Paire<ObservableValue<Boolean>, BooleanProperty>>> primo;
    private final HashMap<ListView<Classe>, HashMap<Classe, Paire<ObservableValue<Boolean>, BooleanProperty>>> deux;
    private final HashMap<ListView<Classe>, HashMap<Classe, Paire<ObservableValue<Boolean>, BooleanProperty>>> trois;
    private final HashMap<ListView<Classe>, HashMap<Classe, Paire<ObservableValue<Boolean>, BooleanProperty>>> quatre;

    public CheckMoutureAssignment(ArrayList<AssignationMouture> listeAssigners) {
        for (AssignationMouture ass : listeAssigners) {
            this.septieme.add(ass.getSeptieme());
            this.huitieme.add(ass.getHuitieme());
        }

        this.primo = new HashMap<>();
        this.deux = new HashMap<>();
        this.trois = new HashMap<>();
        this.quatre = new HashMap<>();

        for (AssignationMouture ass : listeAssigners) {
            this.primo.put(ass.getPrimo(), ass.getPrimoMap());
            this.deux.put(ass.getDeux(), ass.getDeuxMap());
            this.trois.put(ass.getTrois(), ass.getTroisMap());
            this.quatre.put(ass.getQuatre(), ass.getQuatreMap());
        }
    }

    private void createSeptListener() {
        EventHandler<ActionEvent> listener = event -> {
            CheckBox source = (CheckBox) event.getSource();
            boolean selected = source.isSelected();
            for (CheckBox box : septieme) {
                if (box != source) {
                    box.setDisable(selected);
                }
            }
        };

        for (CheckBox box : septieme) {
            box.addEventHandler(ActionEvent.ACTION, listener);
        }
    }

    private void createHuitListener() {
        EventHandler<ActionEvent> listener = event -> {
            CheckBox source = (CheckBox) event.getSource();
            boolean selected = source.isSelected();
            for (CheckBox box : huitieme) {
                if (box != source) {
                    box.setDisable(selected);
                }
            }
        };

        for (CheckBox box : huitieme) {
            box.addEventHandler(ActionEvent.ACTION, listener);
        }
    }

    private void createGroupListener(
            HashMap<ListView<Classe>, HashMap<Classe, Paire<ObservableValue<Boolean>, BooleanProperty>>> group
    ) {
        for (Map.Entry<ListView<Classe>, HashMap<Classe, Paire<ObservableValue<Boolean>, BooleanProperty>>> entry : group.entrySet()) {
            ListView<Classe> currentList = entry.getKey();
            for (Map.Entry<Classe, Paire<ObservableValue<Boolean>, BooleanProperty>> subEntry : entry.getValue().entrySet()) {
                Classe classe = subEntry.getKey();
                BooleanProperty state = (BooleanProperty) subEntry.getValue().getFirst();
                state.addListener((obs, oldVal, newVal) -> {
                    for (ListView<Classe> otherList : group.keySet()) {
                        if (otherList != currentList) {
                            group.get(otherList).get(classe).getLast().set(newVal);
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