package dribblesoft.application.creationHoraireExamen;

import dribblesoft.DataRepresntation.DataModel.*;
import dribblesoft.DataRepresntation.horaireExamen.HoraireExamenClasse;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.examScheduleView.DateManipulator;
import dribblesoft.application.examScheduleView.ScheduleExam;
import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.myControls.MyLabel;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.application.utilities.Fonts;
import dribblesoft.flyWeight.FlyWeight;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Screen;

import java.sql.Date;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Locale;

public class HECreationMoutureTab extends Tab {
    private final ScrollPane contentPane;
    private final VBox content;
    private final GridPane creationPane;
    private final StackPane scheduleWrapper;
    private final Label structureGenerale;
    private final Label typeSemaine;
    private final Label nbrExParJour;
    private final ComboBox<String> cbTypeSemaine;
    private final ComboBox<Integer> cbNbrExParJour;
    private final Label lDebut;
    private final Label lFin;
    private final Label lDebutHorsSession;
    private final DatePicker dpDebut;
    private final DatePicker dpFin;
    private final DatePicker dpDebutHorsSession;
    private final Label lBlocus;
    private final DatePicker dpBlocus;
    private final ListView<LocalDate> lvBlocus;
    private final Button eraseBlocus;
    private final StackPane blocusHeader;
    private final BorderPane blocusContainer;
    private final Button save;
    private final Label title;
    private final HEAssignationMouture assigner;
    private final boolean single;
    private final StructHorEx struct;
    private ScheduleExam schedule;

    public HECreationMoutureTab(int num, boolean single, StructHorEx struct) {
        super("Mouture " + num);
        this.single = single;
        this.struct = struct;
        this.assigner = new HEAssignationMouture(this.struct);
        this.contentPane = new ScrollPane();
        this.content = new VBox();
        this.creationPane = new GridPane();
        this.scheduleWrapper = new StackPane();
        this.structureGenerale = new Label("Structure générale de la mouture : ");
        this.typeSemaine = new Label("Type de semaine");
        this.cbTypeSemaine = new ComboBox<>();
        this.cbNbrExParJour = new ComboBox<>();
        this.nbrExParJour = new Label("Nombre maximum d'examens par jour : ");
        this.lDebut = new Label("Début des examens : ");
        this.lFin = new Label("Fin des examens : ");
        this.lDebutHorsSession = new Label("Début des examens hors-sessions : ");
        this.dpDebut = new DatePicker();
        this.dpFin = new DatePicker();
        this.dpDebutHorsSession = new DatePicker();
        this.lBlocus = new Label("Insérer un blocus : ");
        this.dpBlocus = new DatePicker();
        this.eraseBlocus = new MyButton("Annuler tous les blocus");
        this.lvBlocus = new ListView<>();
        this.blocusHeader = new StackPane();
        this.blocusContainer = new BorderPane();
        this.save = new MyButton("Valider");
        this.title = new Label("Assigner la mouture aux classe");

        createPanes();
        createGeneralStructure();
        saveButton();
    }

    private void createPanes() {
        contentPane.setFitToWidth(true);
        content.setSpacing(20);
        content.setAlignment(Pos.TOP_CENTER);
        content.setPadding(new Insets(10, 0, 10, 0));
        BackgroundFill fill = Backgrounds.get(2);
        content.setBackground(new Background(fill));
        contentPane.setBackground(new Background(fill));
        creationPane.prefWidthProperty().bind(content.widthProperty());
        creationPane.setAlignment(Pos.CENTER);
        creationPane.setBackground(Background.EMPTY);
        content.getChildren().add(creationPane);
        contentPane.setContent(content);
        content.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15, 0, 5, 5));
        setContent(contentPane);
        scheduleWrapper.setBackground(Background.EMPTY);
        Platform.runLater(() -> content.setMinHeight(contentPane.getHeight()));
    }

    private void createGeneralStructure() {
        Locale.setDefault(Locale.FRANCE);
        structureGenerale.setFont(Fonts.getFont(4));
        creationPane.add(structureGenerale, 0, 0, 3, 1);
        GridPane.setHalignment(structureGenerale, HPos.CENTER);

        cbTypeSemaine.getItems().addAll("Semaine française", "Semaine anglaise");
        cbTypeSemaine.getSelectionModel().select(0);

        creationPane.add(typeSemaine, 0, 1);
        creationPane.add(cbTypeSemaine, 1, 1);

        creationPane.add(lDebut, 0, 2);
        creationPane.add(dpDebut, 1, 2);

        creationPane.add(lFin, 0, 3);
        creationPane.add(dpFin, 1, 3);

        creationPane.add(lDebutHorsSession, 0, 4);
        creationPane.add(dpDebutHorsSession, 1, 4);

        cbNbrExParJour.getItems().addAll(1, 2);
        cbNbrExParJour.getSelectionModel().select(Integer.valueOf(1));

        creationPane.add(nbrExParJour, 0, 5);
        creationPane.add(cbNbrExParJour, 1, 5);

        creationPane.add(lBlocus, 0, 6);
        creationPane.add(dpBlocus, 1, 6);
        creationPane.add(eraseBlocus, 0, 7, 2, 1);
        GridPane.setHalignment(eraseBlocus, HPos.CENTER);

        lvBlocus.setPlaceholder(new MyLabel("Pas de blocus"));
        lvBlocus.setPrefHeight(120);
        lvBlocus.setPrefWidth(200);
        lvBlocus.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : DateManipulator.jourDeLaSemaine(item) + ", " + DateManipulator.formatJJMMAAAA(item));
            }
        });

        dpBlocus.setOnAction(event -> lvBlocus.getItems().add(dpBlocus.getValue()));
        eraseBlocus.setOnAction(event -> lvBlocus.getItems().clear());

        blocusHeader.getChildren().add(new MyLabel("Liste de blocus"));
        blocusHeader.setBorder(new Border(new BorderStroke(Color.BLACK, BorderStrokeStyle.SOLID, CornerRadii.EMPTY, new BorderWidths(0, 0, 2, 0))));
        blocusHeader.setPadding(new Insets(1.5));
        blocusContainer.setBackground(new Background(new BackgroundFill(Color.WHITE, CornerRadii.EMPTY, Insets.EMPTY)));
        blocusContainer.setTop(blocusHeader);
        blocusContainer.setCenter(lvBlocus);
        creationPane.add(blocusContainer, 2, 6, 1, 2);

        ColumnConstraints col0 = new ColumnConstraints();
        col0.setHalignment(HPos.LEFT);
        col0.setHgrow(Priority.ALWAYS);
        col0.setMinWidth(1.968 * Screen.getPrimary().getDpi());

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setHalignment(HPos.LEFT);
        col1.setHgrow(Priority.ALWAYS);
        col1.setMinWidth(1.181 * Screen.getPrimary().getDpi());

        ColumnConstraints col2 = new ColumnConstraints();
        col2.setHalignment(HPos.LEFT);
        col2.setHgrow(Priority.ALWAYS);
        col2.setMinWidth(1.181 * Screen.getPrimary().getDpi());

        creationPane.getColumnConstraints().addAll(col0, col1, col2);
        creationPane.setVgap(10);
        creationPane.setHgap(20);
        creationPane.setPadding(new Insets(20, 40, 20, 40));

        configureDatePickers();
    }

    private void configureDatePickers() {
        updateDayCellFactory(dpDebut, true);
        updateDayCellFactory(dpFin, true);
        updateDayCellFactory(dpDebutHorsSession, true);
        updateDayCellFactory(dpBlocus, true);

        cbTypeSemaine.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            boolean french = "Semaine française".equals(newV);
            updateDayCellFactory(dpDebut, french);
            updateDayCellFactory(dpFin, french);
            updateDayCellFactory(dpDebutHorsSession, french);
            updateDayCellFactory(dpBlocus, french);
        });
    }

    private void updateDayCellFactory(DatePicker dp, boolean saturdayIncluded) {
        dp.setDayCellFactory(arg -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if (item != null && !empty) {
                    boolean disable = saturdayIncluded
                            ? item.getDayOfWeek() == DayOfWeek.SUNDAY
                            : item.getDayOfWeek() == DayOfWeek.SUNDAY || item.getDayOfWeek() == DayOfWeek.SATURDAY;
                    setDisable(disable);
                }
            }
        });
    }

    private void datePickerCheck(ActionEvent event) {
        StringBuilder errorText = new StringBuilder("Des erreurs existent dans les données que vous avez saisies. Pour corriger, veuillez vérifier les champs suivants :\n");
        boolean valid = true;

        if (dpDebut.getValue() == null) {
            errorText.append("\nIl est obligatoire de sélectionner une date pour le début des examens");
            valid = false;
        }
        if (dpFin.getValue() == null) {
            errorText.append("\nIl est obligatoire de sélectionner une date pour la fin des examens");
            valid = false;
        }
        if (dpDebutHorsSession.getValue() == null) {
            errorText.append("\nIl est obligatoire de sélectionner une date pour le début des examens hors-session");
            valid = false;
        }
        if (dpDebutHorsSession.getValue() != null && dpDebut.getValue() != null &&
                ChronoUnit.DAYS.between(dpDebutHorsSession.getValue(), dpDebut.getValue()) < 7) {
            errorText.append("\nLes examens hors-session doivent commencer au moins une semaine avant le début de la session ordinaire.");
            valid = false;
        }
        if (dpDebut.getValue() != null && dpFin.getValue() != null &&
                !dpDebut.getValue().isBefore(dpFin.getValue())) {
            errorText.append("\nLa date de fin des examens doit venir après celle du début.");
            valid = false;
        }
        if (dpDebut.getValue() != null && dpFin.getValue() != null) {
            for (LocalDate date : lvBlocus.getItems()) {
                if (!(dpDebut.getValue().isBefore(date) || dpDebut.getValue().isEqual(date)) || !date.isBefore(dpFin.getValue())) {
                    errorText.append("\nLa date d'une journée de blocus doit se trouver entre le début et la fin des examens.");
                    valid = false;
                    break;
                }
            }
        }

        if (!valid) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreurs de saisie");
            alert.setHeaderText("Veuillez corriger les erreurs suivantes");
            alert.setContentText(errorText.toString());
            alert.showAndWait();
            event.consume();
        }
    }

    private void saveButton() {
        content.getChildren().addAll(save, scheduleWrapper);
        createAssignerPane();

        save.addEventFilter(ActionEvent.ACTION, this::datePickerCheck);
        save.setOnAction(event -> {
            createStruct();
            createSchedule();

            ArrayList<StructHorExAssigner> assignerList = StructHorExAssigner.getAssignerList(struct.getSession());

            if (single) {
                try {
                    assignerList.clear();
                    for (BaseDataModel base : FlyWeight.getFlyWeight(2).getValues()) {
                        Classe classe = (Classe) base;
                        StructHorExAssigner ass = new StructHorExAssigner();
                        ass.setClasse(classe.getId());
                        ass.setStruct(struct.getId());
                        ass.setSession(struct.getSession());
                        assignerList.add(ass);
                    }
                } catch (DatabaseAccessException dae) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
                } catch (TriggerException te) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                }
            }
        });
    }

    private void createStruct() {
        struct.setDebut(Date.valueOf(dpDebut.getValue()));
        struct.setFin(Date.valueOf(dpFin.getValue()));
        struct.setNbrExParJour(cbNbrExParJour.getValue());
        struct.setSaturday("Semaine française".equals(cbTypeSemaine.getValue()));
        System.out.println("Saturday : " + struct.getSaturday());

        try {
            struct.update();
            for (LocalDate date : lvBlocus.getItems()) {
                BlocusExamen blocus = new BlocusExamen();
                blocus.setJour(Date.valueOf(date));
                blocus.setSession(struct.getSession());
                blocus.setOssature(struct.getId());
                blocus.insert();
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.UPDATE, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }

    private void createSchedule() {
        try {
            if (schedule != null) {
                scheduleWrapper.getChildren().remove(schedule);
            }
            HoraireExamenClasse horaire = new HoraireExamenClasse(struct.getSession());
            horaire.setStruct(struct);
            for (LocalDate date : lvBlocus.getItems()) {
                BlocusExamen blocus = new BlocusExamen();
                blocus.setJour(Date.valueOf(date));
                blocus.setSession(struct.getSession());
                blocus.setOssature(struct.getId());
                horaire.getBlocusList().add(blocus);
            }
            horaire.buildKernel();
            schedule = new ScheduleExam(horaire);
            scheduleWrapper.getChildren().add(schedule);
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }

    private void createAssignerPane() {
        title.setFont(Fonts.getFont(4));
        content.getChildren().add(title);
        if (!single) {
            content.getChildren().add(assigner);
        }
    }

    public StructHorEx getStruct() {
        return struct;
    }

    public HEAssignationMouture getAssigner() {
        return assigner;
    }
}