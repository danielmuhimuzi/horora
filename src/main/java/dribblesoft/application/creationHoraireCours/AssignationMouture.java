package dribblesoft.application.creationHoraireCours;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Option;
import dribblesoft.DataRepresntation.Horaire_Cours.StructHoraireCours;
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
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.util.Callback;
import javafx.util.StringConverter;

import java.util.HashMap;

public class AssignationMouture extends GridPane {

    private Label lPrimo, lDeux, lTrois, lQuatre;
    private CheckBox sept, huit;
    private ListView<Classe> lvPrimo, lvDeux, lvTrois, lvQuatre;
    private HashMap<Classe, Paire<ObservableValue<Boolean>, BooleanProperty>> primoMap, deuxMap, troisMap, quatreMap;
    private final StructHoraireCours struct;
    private StringConverter<Classe> converter;

    public AssignationMouture(StructHoraireCours struct) {
        this.struct = struct;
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
                for (BaseDataModel base : FlyWeight.getFlyWeight(2).getValues()) {
                    Classe classe = (Classe) base;
                    if (Classe.Degre.SEPTIEME.equals(classe.getDegre().getValeur())) {
                        classe.setStruct_horaire(newV ? struct.getId() : 0);
                    }
                }
            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
            }
        });

        huit = new CheckBox("Huitième éducation de base");
        huit.selectedProperty().addListener((obs, oldV, newV) -> {
            try {
                for (BaseDataModel base : FlyWeight.getFlyWeight(2).getValues()) {
                    Classe classe = (Classe) base;
                    if (Classe.Degre.HUITIEME.equals(classe.getDegre().getValeur())) {
                        classe.setStruct_horaire(newV ? struct.getId() : 0);
                    }
                }
            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
            }
        });
    }

    private void createPrimo() {
        primoMap = new HashMap<>();
        lvPrimo = new ListView<>();
        lvPrimo.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        lvPrimo.setEditable(true);
        lvPrimo.setPrefSize(70, 100);

        Callback<Classe, ObservableValue<Boolean>> itemToBoolean = item -> primoMap.get(item).getFirst();
        Callback<Classe, BooleanProperty> disabled = item -> primoMap.get(item).getLast();

        lvPrimo.setCellFactory(list -> new CustomCheckBoxListCell(itemToBoolean, disabled, converter));

        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(2).getValues()) {
                Classe classe = (Classe) base;
                if (Classe.Degre.PREMIERE.equals(classe.getDegre().getValeur())) {
                    SimpleBooleanProperty selected = new SimpleBooleanProperty(false);
                    selected.addListener((obs, oldV, newV) -> {
                        classe.setStruct_horaire(newV ? struct.getId() : 0);
                    });
                    primoMap.put(classe, new Paire<>(selected, new SimpleBooleanProperty(false)));
                }
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }

        lvPrimo.getItems().addAll(primoMap.keySet());
    }

    private void createDeux() {
        deuxMap = new HashMap<>();
        lvDeux = new ListView<>();
        lvDeux.setEditable(true);
        lvDeux.setPrefSize(70, 100);

        Callback<Classe, ObservableValue<Boolean>> itemToBoolean = item -> deuxMap.get(item).getFirst();
        Callback<Classe, BooleanProperty> disabled = item -> deuxMap.get(item).getLast();

        lvDeux.setCellFactory(list -> new CustomCheckBoxListCell(itemToBoolean, disabled, converter));

        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(2).getValues()) {
                Classe classe = (Classe) base;
                if (Classe.Degre.DEUXIEME.equals(classe.getDegre().getValeur())) {
                    SimpleBooleanProperty selected = new SimpleBooleanProperty(false);
                    selected.addListener((obs, oldV, newV) -> {
                        classe.setStruct_horaire(newV ? struct.getId() : 0);
                    });
                    deuxMap.put(classe, new Paire<>(selected, new SimpleBooleanProperty(false)));
                }
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }

        lvDeux.getItems().addAll(deuxMap.keySet());
    }

    private void createTrois() {
        troisMap = new HashMap<>();
        lvTrois = new ListView<>();
        lvTrois.setEditable(true);
        lvTrois.setPrefSize(70, 100);

        Callback<Classe, ObservableValue<Boolean>> itemToBoolean = item -> troisMap.get(item).getFirst();
        Callback<Classe, BooleanProperty> disabled = item -> troisMap.get(item).getLast();

        lvTrois.setCellFactory(list -> new CustomCheckBoxListCell(itemToBoolean, disabled, converter));

        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(2).getValues()) {
                Classe classe = (Classe) base;
                if (Classe.Degre.TROISIEME.equals(classe.getDegre().getValeur())) {
                    SimpleBooleanProperty selected = new SimpleBooleanProperty(false);
                    selected.addListener((obs, oldV, newV) -> {
                        classe.setStruct_horaire(newV ? struct.getId() : 0);
                    });
                    troisMap.put(classe, new Paire<>(selected, new SimpleBooleanProperty(false)));
                }
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }

        lvTrois.getItems().addAll(troisMap.keySet());
    }

    private void createQuatre() {
        quatreMap = new HashMap<>();
        lvQuatre = new ListView<>();
        lvQuatre.setEditable(true);
        lvQuatre.setPrefSize(70, 100);

        Callback<Classe, ObservableValue<Boolean>> itemToBoolean = item -> quatreMap.get(item).getFirst();
        Callback<Classe, BooleanProperty> disabled = item -> quatreMap.get(item).getLast();

        lvQuatre.setCellFactory(list -> new CustomCheckBoxListCell(itemToBoolean, disabled, converter));

        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(2).getValues()) {
                Classe classe = (Classe) base;
                if (Classe.Degre.QUATRIEME.equals(classe.getDegre().getValeur())) {
                    SimpleBooleanProperty selected = new SimpleBooleanProperty(false);
                    selected.addListener((obs, oldV, newV) -> {
                        classe.setStruct_horaire(newV ? struct.getId() : 0);
                    });
                    quatreMap.put(classe, new Paire<>(selected, new SimpleBooleanProperty(false)));
                }
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }

        lvQuatre.getItems().addAll(quatreMap.keySet());
    }

    private void createStringConverter() {
        converter = new StringConverter<>() {
            @Override
            public Classe fromString(String string) {
                return null;
            }

            @Override
            public String toString(Classe classe) {
                if (classe.getId() >= 0) {
                    StringBuilder sb = new StringBuilder();
                    sb.append(classe.getDegre().getValeur().chiffre()).append("e ");
                    try {
                        Option opt = (Option) FlyWeight.getFlyWeight(22).get(classe.getOption().getValeur());
                        sb.append(opt.getAbreviation().getValeur());
                    } catch (DatabaseAccessException dae) {
                        HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
                    } catch (TriggerException te) {
                        HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                    }
                    String ordre = classe.getOrdre().getValeur();
                    if (ordre != null && !ordre.isEmpty()) {
                        sb.append(" ").append(ordre);
                    }
                    return sb.toString();
                }
                return "";
            }
        };
    }

    private void layingout() {
        this.setAlignment(Pos.CENTER);
        this.setHgap(50);
        this.setVgap(10);
        this.add(sept, 0, 0);
        this.add(huit, 1, 0);

        VBox primoBox = new VBox(lvPrimo);
        primoBox.setPadding(new Insets(0, 0, 0, 30));
        this.add(lPrimo, 0, 1);
        this.add(primoBox, 0, 2);

        VBox deuxBox = new VBox(lvDeux);
        deuxBox.setPadding(new Insets(0, 0, 0, 30));
        this.add(lDeux, 1, 1);
        this.add(deuxBox, 1, 2);

        VBox troisBox = new VBox(lvTrois);
        troisBox.setPadding(new Insets(0, 0, 0, 30));
        this.add(lTrois, 0, 3);
        this.add(troisBox, 0, 4);

        VBox quatreBox = new VBox(lvQuatre);
        quatreBox.setPadding(new Insets(0, 0, 0, 30));
        this.add(lQuatre, 1, 3);
        this.add(quatreBox, 1, 4);
    }

    public ListView<Classe> getPrimo() {
        return lvPrimo;
    }

    public ListView<Classe> getDeux() {
        return lvDeux;
    }

    public ListView<Classe> getTrois() {
        return lvTrois;
    }

    public ListView<Classe> getQuatre() {
        return lvQuatre;
    }

    public HashMap<Classe, Paire<ObservableValue<Boolean>, BooleanProperty>> getPrimoMap() {
        return primoMap;
    }

    public HashMap<Classe, Paire<ObservableValue<Boolean>, BooleanProperty>> getDeuxMap() {
        return deuxMap;
    }

    public HashMap<Classe, Paire<ObservableValue<Boolean>, BooleanProperty>> getTroisMap() {
        return troisMap;
    }

    public HashMap<Classe, Paire<ObservableValue<Boolean>, BooleanProperty>> getQuatreMap() {
        return quatreMap;
    }

    public CheckBox getSeptieme() {
        return sept;
    }

    public CheckBox getHuitieme() {
        return huit;
    }
}