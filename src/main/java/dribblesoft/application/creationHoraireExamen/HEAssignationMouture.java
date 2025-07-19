package dribblesoft.application.creationHoraireExamen;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.StructHorEx;
import dribblesoft.DataRepresntation.DataModel.StructHorExAssigner;
import dribblesoft.DataRepresntation.Utility.Paire;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.value.ObservableValue;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.util.Callback;
import javafx.util.StringConverter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Set;
import java.util.stream.Collectors;

public class HEAssignationMouture extends GridPane {
    private Label lPrimo, lDeux, lTrois, lQuatre;
    private CheckBox sept, huit;
    private ListView<Classe> lvPrimo, lvDeux, lvTrois, lvQuatre;
    private HashMap<Classe, Paire<ObservableValue<Boolean>, BooleanProperty>> primoMap, deuxMap, troisMap, quatreMap;
    private final StructHorEx struct;
    private final ArrayList<StructHorExAssigner> assignerList;
    private StringConverter<Classe> converter;
    private final int session;

    public HEAssignationMouture(StructHorEx struct) {
        this.struct = struct;
        this.session = struct.getSession();
        this.assignerList = StructHorExAssigner.getAssignerList(session);
        createLabels();
        createStringConverter();
        createCheckBoxes();
        createPrimo();
        createDeux();
        createTrois();
        createQuatre();
        layingout();
    }

    private void createLabels() {
        lPrimo = new Label("Première des humanités : ");
        lDeux = new Label("Deuxième des humanités : ");
        lTrois = new Label("Troisième des humanités : ");
        lQuatre = new Label("Quatrième des humanités : ");
    }

    private void createCheckBoxes() {
        sept = new CheckBox("Septième éducation de base");
        sept.selectedProperty().addListener((obs, oldV, newV) -> {
            try {
                Set<Integer> ids = FlyWeight.getFlyWeight(2).getValues().stream()
                        .map(b -> (Classe) b)
                        .filter(c -> c.getDegre().getValeur().equals(Classe.Degre.SEPTIEME))
                        .map(BaseDataModel::getId)
                        .collect(Collectors.toSet());
                if (newV) {
                    for (Integer id : ids) {
                        StructHorExAssigner ass = new StructHorExAssigner();
                        ass.setClasse(id);
                        ass.setStruct(struct.getId());
                        ass.setSession(session);
                        assignerList.add(ass);
                    }
                } else {
                    assignerList.removeIf(ass -> ids.contains(ass.getClasse()));
                }
            } catch (DatabaseAccessException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
            } catch (TriggerException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
            }
        });

        huit = new CheckBox("Huitième éducation de base");
        huit.selectedProperty().addListener((obs, oldV, newV) -> {
            try {
                Set<Integer> ids = FlyWeight.getFlyWeight(2).getValues().stream()
                        .map(b -> (Classe) b)
                        .filter(c -> c.getDegre().getValeur().equals(Classe.Degre.HUITIEME))
                        .map(BaseDataModel::getId)
                        .collect(Collectors.toSet());
                if (newV) {
                    for (Integer id : ids) {
                        StructHorExAssigner ass = new StructHorExAssigner();
                        ass.setClasse(id);
                        ass.setStruct(struct.getId());
                        ass.setSession(session);
                        assignerList.add(ass);
                    }
                } else {
                    assignerList.removeIf(ass -> ids.contains(ass.getClasse()));
                }
            } catch (DatabaseAccessException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
            } catch (TriggerException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
            }
        });
    }

    private void createPrimo() {
        primoMap = new HashMap<>();
        lvPrimo = createClasseListView(primoMap, Classe.Degre.PREMIERE);
    }

    private void createDeux() {
        deuxMap = new HashMap<>();
        lvDeux = createClasseListView(deuxMap, Classe.Degre.DEUXIEME);
    }

    private void createTrois() {
        troisMap = new HashMap<>();
        lvTrois = createClasseListView(troisMap, Classe.Degre.TROISIEME);
    }

    private void createQuatre() {
        quatreMap = new HashMap<>();
        lvQuatre = createClasseListView(quatreMap, Classe.Degre.QUATRIEME);
    }

    private ListView<Classe> createClasseListView(HashMap<Classe, Paire<ObservableValue<Boolean>, BooleanProperty>> map, Classe.Degre degre) {
        ListView<Classe> listView = new ListView<>();
        listView.setEditable(true);
        listView.setPrefSize(70, 100);
        Callback<Classe, ObservableValue<Boolean>> itemToBoolean = item -> map.get(item).getFirst();
        Callback<Classe, BooleanProperty> disabled = item -> map.get(item).getLast();
        listView.setCellFactory(list -> new CustomCheckBoxListCell(itemToBoolean, disabled, converter));

        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(2).getValues()) {
                Classe classe = (Classe) base;
                if (!classe.getDegre().getValeur().equals(degre)) continue;

                SimpleBooleanProperty selected = new SimpleBooleanProperty(false);
                StructHorExAssigner ass = new StructHorExAssigner();
                ass.setClasse(classe.getId());
                ass.setStruct(struct.getId());
                ass.setSession(session);

                selected.addListener((obs, oldV, newV) -> {
                    if (newV) assignerList.add(ass);
                    else assignerList.remove(ass);
                });

                map.put(classe, new Paire<>(selected, new SimpleBooleanProperty(false)));
            }
        } catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
        } catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }

        listView.getItems().addAll(map.keySet());
        return listView;
    }

    private void createStringConverter() {
        converter = new StringConverter<>() {
            @Override
            public Classe fromString(String string) {
                return null;
            }

            @Override
            public String toString(Classe classe) {
                if (classe.getId() < 0) return "";
                StringBuilder sb = new StringBuilder();
                sb.append(classe.getDegre().getValeur().chiffre()).append("e ");
                try {
                    var opt = (dribblesoft.DataRepresntation.DataModel.Option) FlyWeight.getFlyWeight(22).get(classe.getOption().getValeur());
                    sb.append(opt.getAbreviation().getValeur());
                } catch (DatabaseAccessException e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
                } catch (TriggerException e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
                }
                String ordre = classe.getOrdre().getValeur();
                if (ordre != null && !ordre.isEmpty()) {
                    sb.append(" ").append(ordre);
                }
                return sb.toString();
            }
        };
    }

    private void layingout() {
        setAlignment(Pos.CENTER);
        setHgap(50);
        setVgap(10);

        add(sept, 0, 0);
        add(huit, 1, 0);

        add(lPrimo, 0, 1);
        VBox wrapper1 = new VBox(lvPrimo);
        wrapper1.setPadding(new Insets(0, 0, 0, 30));
        add(wrapper1, 0, 2);

        add(lDeux, 1, 1);
        VBox wrapper2 = new VBox(lvDeux);
        wrapper2.setPadding(new Insets(0, 0, 0, 30));
        add(wrapper2, 1, 2);

        add(lTrois, 0, 3);
        VBox wrapper3 = new VBox(lvTrois);
        wrapper3.setPadding(new Insets(0, 0, 0, 30));
        add(wrapper3, 0, 4);

        add(lQuatre, 1, 3);
        VBox wrapper4 = new VBox(lvQuatre);
        wrapper4.setPadding(new Insets(0, 0, 0, 30));
        add(wrapper4, 1, 4);
    }

    public ListView<Classe> getPrimo() { return lvPrimo; }
    public ListView<Classe> getDeux() { return lvDeux; }
    public ListView<Classe> getTrois() { return lvTrois; }
    public ListView<Classe> getQuatre() { return lvQuatre; }
    public HashMap<Classe, Paire<ObservableValue<Boolean>, BooleanProperty>> getPrimoMap() { return primoMap; }
    public HashMap<Classe, Paire<ObservableValue<Boolean>, BooleanProperty>> getDeuxMap() { return deuxMap; }
    public HashMap<Classe, Paire<ObservableValue<Boolean>, BooleanProperty>> getTroisMap() { return troisMap; }
    public HashMap<Classe, Paire<ObservableValue<Boolean>, BooleanProperty>> getQuatreMap() { return quatreMap; }
    public CheckBox getSeptieme() { return sept; }
    public CheckBox getHuitieme() { return huit; }
    public ArrayList<StructHorExAssigner> getAssignerList() { return assignerList; }
}