package dribblesoft.application.panes;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.horaireExamen.AssignationPlacesSalle;
import dribblesoft.DataRepresntation.horaireExamen.HoraireExamenClasse;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.ErrorDialog;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.menuDocuments.DateExamenLeftPane;
import dribblesoft.application.menuDocuments.SalleExamenLeftPane;
import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.stages.MainStage;
import dribblesoft.application.tabulation.distribution.DistributionPerDate;
import dribblesoft.application.tabulation.distribution.DistributionPerSalle;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.application.utilities.Fonts;
import dribblesoft.distributionExamens.Dispatch;
import dribblesoft.distributionExamens.Dispatching;
import dribblesoft.distributionExamens.DispatchingSet;
import dribblesoft.distributionExamens.DistributionAlgorithm;
import dribblesoft.flyWeight.FlyWeight;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.util.Objects;

public class GestionCopiesExS1 extends VBox {
    private final int session;
    private final MyButton btnParDate;
    private final MyButton btnParSalle;

    public GestionCopiesExS1() {
        this.session = 1;

        this.setSpacing(80.0);
        this.setPadding(new Insets(70.0));
        this.setAlignment(Pos.CENTER);
        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));

        DropShadow shadow = new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15.0, 0.0, 5.0, 5.0);
        this.setEffect(shadow);

        Label title = new Label("Gestion des copies d'examens / Premier semestre");
        title.setFont(Fonts.getFont(1));
        this.getChildren().add(title);

        HBox buttonBox = new HBox();
        buttonBox.setBackground(Background.EMPTY);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setSpacing(60.0);
        this.getChildren().add(buttonBox);

        this.btnParDate = createTileButton("Nombre de copies\npar date d'examen", "/application/icons/copies_par_date.png");
        this.btnParSalle = createTileButton("Nombre de copies\npar salle d'examen", "/application/icons/copies_par_salle.png");

        buttonBox.getChildren().addAll(this.btnParDate, this.btnParSalle);

        this.copiesParDateButtonHandler();
        this.copiesParSalleButtonHandler();
    }

    private MyButton createTileButton(String label, String iconPath) {
        Image icon = new Image(Objects.requireNonNull(getClass().getResourceAsStream(iconPath)));
        ImageView iconView = new ImageView(icon);
        iconView.setFitWidth(48.0);
        iconView.setFitHeight(48.0);

        MyButton button = new MyButton(label);
        button.setGraphic(iconView);
        button.setContentDisplay(ContentDisplay.TOP);
        button.setPrefSize(180.0, 120.0);
        button.setFont(Fonts.getFont(5));

        DropShadow effect = new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15.0, 0.0, 5.0, 5.0);
        button.setEffect(effect);
        return button;
    }

    public MyButton getBtnParDate() {
        return this.btnParDate;
    }

    public MyButton getBtnParSalle() {
        return this.btnParSalle;
    }

    public int getSession() {
        return this.session;
    }

    private void copiesParDateButtonHandler() {
        this.btnParDate.setOnAction(event -> {
            try {
                if (!validateHoraireAndAssignation()) {
                    event.consume();
                    return;
                }

                try {
                    DistributionAlgorithm.getInstance(session).process();
                } catch (DatabaseAccessException e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
                    return;
                } catch (TriggerException e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
                    return;
                }

                if (isDispatchEmpty()) {
                    showError("Aucune distribution trouvée", "Pas de distribution de copies disponible pour le moment", "Veuillez vérifier l'affectation des cours aux dates d'examen.");
                    event.consume();
                    return;
                }

                DateExamenLeftPane leftPane = getDateExamenLeftPane();
                MainStage.getInstance().setLeft(leftPane);

            } catch (DatabaseAccessException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
            } catch (TriggerException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
            } catch (Exception e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
            }
        });
    }

    private DateExamenLeftPane getDateExamenLeftPane() {
        DateExamenLeftPane leftPane = new DateExamenLeftPane(date -> {
            DistributionPerDate view = new DistributionPerDate(date, session);
            view.setPadding(new Insets(20));
            view.setFitToWidth(true);
            view.setFitToHeight(true);
            view.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15, 0, 5, 5));
            MainStage.getInstance().setCenter(view);
        }, session);

        leftPane.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15, 0, 5, 5));
        leftPane.setMaxWidth(MainStage.getInstance().getWidth() * 0.25);
        return leftPane;
    }

    private void copiesParSalleButtonHandler() {
        this.btnParSalle.setOnAction(event -> {
            try {
                if (!validateHoraireAndAssignation()) {
                    event.consume();
                    return;
                }

                try {
                    DistributionAlgorithm.getInstance(session).process();
                } catch (DatabaseAccessException e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
                    return;
                } catch (TriggerException e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
                    return;
                }

                if (isDispatchEmpty()) {
                    showError("Aucune distribution trouvée", "Aucune distribution de copies n'a été réalisée.", "Veuillez vérifier l'affectation des cours aux dates d'examen.");
                    event.consume();
                    return;
                }

                SalleExamenLeftPane leftPane = getSalleExamenLeftPane();
                MainStage.getInstance().setLeft(leftPane);

            } catch (DatabaseAccessException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
            } catch (TriggerException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
            }
        });
    }

    private SalleExamenLeftPane getSalleExamenLeftPane() {
        SalleExamenLeftPane leftPane = new SalleExamenLeftPane(
                "Sélectionnez une salle pour voir la distribution des copies",
                salle -> {
                    int idSalle = salle.getId();
                    DistributionPerSalle view = new DistributionPerSalle(idSalle, session);
                    view.setFitToWidth(true);
                    view.setFitToHeight(true);
                    view.setPadding(new Insets(20));
                    view.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
                    view.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15, 0, 5, 5));
                    MainStage.getInstance().setCenter(view);
                }
        );

        leftPane.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15, 0, 5, 5));
        leftPane.setMaxWidth(MainStage.getInstance().getWidth() * 0.25);
        return leftPane;
    }

    private boolean validateHoraireAndAssignation() throws DatabaseAccessException, TriggerException {
        int flyweightHoraireKey = session == 1 ? 8 : 9;
        boolean noStructHoraire = true;
        for (BaseDataModel base : FlyWeight.getFlyWeight(flyweightHoraireKey).getValues()) {
            HoraireExamenClasse horaire = (HoraireExamenClasse) base;
            if (horaire.getStruct() != null && horaire.getStruct().getId() != 0) {
                noStructHoraire = false;
                break;
            }
        }
        if (noStructHoraire) {
            showError("Aucun horaire d'examen disponible", "Aucune structure horaire d'examen n'a encore été définie pour les classes.", "Veuillez créer les horaires avant de consulter la distribution des copies.");
            return false;
        }

        boolean noAssignations = true;
        for (BaseDataModel base : FlyWeight.getFlyWeight(18).getValues()) {
            AssignationPlacesSalle assign = (AssignationPlacesSalle) base;
            if (!assign.getEleves().isEmpty()) {
                noAssignations = false;
                break;
            }
        }
        if (noAssignations) {
            showError("Aucune assignation trouvée", "Aucun élève n'a été affecté aux salles d'examen.", "Veuillez affecter les élèves avant de consulter la distribution des copies.");
            return false;
        }
        return true;
    }

    private boolean isDispatchEmpty() {
        try {
            for (Dispatching dispatching : DispatchingSet.getInstance(session).getDispatchingMap().values()) {
                for (Dispatch dispatch : dispatching.getDispatchData().values()) {
                    if (!dispatch.getListCours().isEmpty()) {
                        return false;
                    }
                }
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }

        return true;
    }

    private void showError(String title, String header, String content) {
        ErrorDialog errorDialog = new ErrorDialog(title, header, content);
        errorDialog.showAndWait();
    }
}
