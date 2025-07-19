package dribblesoft.application.creationHoraireCours;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.Horaire_Cours.StructHoraireCours;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.scheduleView.Schedule;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.application.utilities.Fonts;
import dribblesoft.flyWeight.FlyWeight;
import javafx.application.Platform;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.value.ChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.util.StringConverter;

import java.util.ArrayList;

public class HCCreationMoutureTab extends Tab {
    private ScrollPane contentPane;
    private VBox content;
    private GridPane creationPane;
    private StackPane scheduleWrapper;
    private ComboBox<String> cbTypeSemaine;
    private ComboBox<Integer> cbAvp, cbApp, cbSupp;
    private Label lundi;
    private Label mardi;
    private Label mercredi;
    private Label jeudi;
    private Label vendredi;
    private Label samedi;
    private ComboBox<Integer> cbLundi, cbMardi, cbMercredi, cbJeudi, cbVendredi, cbSamedi;
    private final StructHoraireCours struct;
    private Schedule schedule;
    private IntegerProperty nbrHJ;
    private final AssignationMouture assigner;
    private final boolean single;

    public HCCreationMoutureTab(int num, boolean single, StructHoraireCours struct) {
        super("Mouture " + num);
        this.single = single;
        this.struct = struct;
        this.assigner = new AssignationMouture(this.struct);
        this.createPanes();
        this.createGeneralStructure();
        this.saveButton();
    }

    private void createPanes() {
        this.contentPane = new ScrollPane();
        this.contentPane.setFitToWidth(true);
        this.content = new VBox(20);
        this.content.setAlignment(Pos.TOP_CENTER);
        this.content.setPadding(new Insets(10));
        BackgroundFill fill = Backgrounds.get(2);
        this.content.setBackground(new Background(fill));
        this.contentPane.setBackground(new Background(fill));
        this.creationPane = new GridPane();
        this.creationPane.prefWidthProperty().bind(this.content.widthProperty());
        this.creationPane.setAlignment(Pos.CENTER);
        this.content.getChildren().add(this.creationPane);
        this.contentPane.setContent(this.content);
        this.content.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15, 0, 5, 5));
        this.setContent(this.contentPane);
        this.scheduleWrapper = new StackPane();
        this.scheduleWrapper.setBackground(Background.EMPTY);
        Platform.runLater(() -> this.content.setMinHeight(this.contentPane.getHeight()));
    }

    private void createGeneralStructure() {
        this.nbrHJ = new SimpleIntegerProperty(7);
        final ArrayList<Integer> cbValues = new ArrayList<>();
        for (int i = 1; i <= 7; i++) cbValues.add(i);

        Label structureGenerale = new Label("Structure générale de la mouture : ");
        structureGenerale.setFont(Fonts.getFont(4));
        this.creationPane.add(structureGenerale, 0, 0, 2, 1);

        Label typeSemaine = new Label("Type de semaine");
        this.cbTypeSemaine = new ComboBox<>();
        this.cbTypeSemaine.getItems().addAll("Semaine française", "Semaine anglaise");
        this.cbTypeSemaine.getSelectionModel().select(1);
        this.creationPane.add(typeSemaine, 0, 1);
        this.creationPane.add(this.cbTypeSemaine, 1, 1);

        Label lHavp = new Label("Heures avant la récréation");
        this.cbAvp = new ComboBox<>();
        this.cbAvp.getItems().addAll(1, 2, 3, 4, 5);
        this.cbAvp.getSelectionModel().select(3);
        this.creationPane.add(lHavp, 0, 2);
        this.creationPane.add(this.cbAvp, 1, 2);

        Label lHapp = new Label("Heures après la récréation");
        this.cbApp = new ComboBox<>();
        this.cbApp.getItems().addAll(1, 2, 3, 4, 5);
        this.cbApp.getSelectionModel().select(2);
        this.creationPane.add(lHapp, 0, 3);
        this.creationPane.add(this.cbApp, 1, 3);

        Label lHsupp = new Label("Heures supplémentaires");
        this.cbSupp = new ComboBox<>();
        this.cbSupp.getItems().addAll(0, 1, 2, 3, 4, 5);
        this.cbSupp.getSelectionModel().select(0);
        this.creationPane.add(lHsupp, 0, 4);
        this.creationPane.add(this.cbSupp, 1, 4);

        Label jours = new Label("Volumes horaires journaliers : ");
        jours.setFont(Fonts.getFont(4));
        this.creationPane.add(jours, 3, 0, 2, 1);

        this.cbLundi = createDayComboBox(cbValues, "Lundi", 1);
        this.cbMardi = createDayComboBox(cbValues, "Mardi", 2);
        this.cbMercredi = createDayComboBox(cbValues, "Mercredi", 3);
        this.cbJeudi = createDayComboBox(cbValues, "Jeudi", 4);
        this.cbVendredi = createDayComboBox(cbValues, "Vendredi", 5);
        this.cbSamedi = createDayComboBox(cbValues, "Samedi", 6);
        this.cbSamedi.setDisable(true);

        ChangeListener<Number> hoursListener = (obs, oldVal, newVal) ->
                nbrHJ.set(cbAvp.getValue() + cbApp.getValue() + cbSupp.getValue());

        cbAvp.valueProperty().addListener(hoursListener);
        cbApp.valueProperty().addListener(hoursListener);
        cbSupp.valueProperty().addListener(hoursListener);

        nbrHJ.addListener((obs, oldVal, newVal) -> {
            cbValues.clear();
            for (int i = 1; i <= newVal.intValue(); i++) cbValues.add(i);
            updateDayComboBox(cbLundi, cbValues);
            updateDayComboBox(cbMardi, cbValues);
            updateDayComboBox(cbMercredi, cbValues);
            updateDayComboBox(cbJeudi, cbValues);
            updateDayComboBox(cbVendredi, cbValues);
            updateDayComboBox(cbSamedi, cbValues);
        });

        cbTypeSemaine.valueProperty().addListener((obs, oldVal, newVal) -> {
            boolean anglaise = "Semaine anglaise".equals(newVal);
            cbSamedi.setDisable(anglaise);
            if (anglaise) cbSamedi.getSelectionModel().clearSelection();
            else cbSamedi.getSelectionModel().select(cbValues.get(cbValues.size() - 1));
        });

        StringConverter<Integer> converter = new StringConverter<>() {
            public String toString(Integer val) {
                return (val == null) ? null : val + (val == 1 ? " Heure" : " Heures");
            }
            public Integer fromString(String s) { return null; }
        };

        cbAvp.setConverter(converter);
        cbApp.setConverter(converter);
        cbSupp.setConverter(converter);
        cbLundi.setConverter(converter);
        cbMardi.setConverter(converter);
        cbMercredi.setConverter(converter);
        cbJeudi.setConverter(converter);
        cbVendredi.setConverter(converter);
        cbSamedi.setConverter(converter);

        this.creationPane.setVgap(10);
        this.creationPane.setHgap(20);
        this.creationPane.setPadding(new Insets(20, 40, 20, 40));
    }

    private ComboBox<Integer> createDayComboBox(ArrayList<Integer> values, String label, int row) {
        Label dayLabel = new Label(label);
        ComboBox<Integer> cb = new ComboBox<>();
        cb.getItems().addAll(values);
        cb.getSelectionModel().select(values.get(values.size() - 1));
        this.creationPane.add(dayLabel, 3, row);
        this.creationPane.add(cb, 3 + 1, row);
        return cb;
    }

    private void updateDayComboBox(ComboBox<Integer> cb, ArrayList<Integer> values) {
        cb.getItems().setAll(values);
        cb.getSelectionModel().select(values.get(values.size() - 1));
    }

    private void saveButton() {
        Button save = new MyButton("Valider");
        this.content.getChildren().addAll(save, this.scheduleWrapper);
        this.createAssignerPane();
        save.setOnAction(event -> {
            this.createStruct();
            this.createSchedule();
            if (this.single) {
                try {
                    for (BaseDataModel base : FlyWeight.getFlyWeight(2).getValues()) {
                        ((Classe) base).setStruct_horaire(this.struct.getId());
                    }
                } catch (DatabaseAccessException e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
                } catch (TriggerException e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
                }
            }
        });
    }

    private void createStruct() {
        struct.setNbrHAvp(cbAvp.getValue());
        struct.setNbrHApp(cbApp.getValue());
        struct.setNbrHSupp(cbSupp.getValue());
        struct.setLundi(cbLundi.getValue());
        struct.setMardi(cbMardi.getValue());
        struct.setMercredi(cbMercredi.getValue());
        struct.setJeudi(cbJeudi.getValue());
        struct.setVendredi(cbVendredi.getValue());
        struct.setSamedi(cbTypeSemaine.getValue().equals("Semaine anglaise") ? 0 : cbSamedi.getValue());
        try {
            struct.update();
        } catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.UPDATE, e.getSource());
        } catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }
    }

    private void createSchedule() {
        if (this.schedule != null) {
            this.scheduleWrapper.getChildren().remove(this.schedule);
        }
        this.schedule = new Schedule(this.struct);
        this.scheduleWrapper.getChildren().add(this.schedule);
    }

    private void createAssignerPane() {
        Label title = new Label("Assigner la mouture aux classes");
        title.setFont(Fonts.getFont(4));
        this.content.getChildren().add(title);
        if (!this.single) {
            this.content.getChildren().add(this.assigner);
        }
    }

    public StructHoraireCours getStruct() {
        return this.struct;
    }

    public AssignationMouture getAssigner() {
        return this.assigner;
    }
}