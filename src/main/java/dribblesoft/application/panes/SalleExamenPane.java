package dribblesoft.application.panes;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.SalleExamen;
import dribblesoft.DataRepresntation.DataModel.SalleExamenData;
import dribblesoft.DataRepresntation.horaireExamen.AssignationPlacesClasse;
import dribblesoft.DataRepresntation.horaireExamen.AssignationPlacesSalle;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.ErrorDialog;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.menuDocuments.HoraireCoursClasseLeft;
import dribblesoft.application.menuDocuments.SalleExamenLeftPane;
import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.sallesExamens.SalleGraphicView;
import dribblesoft.application.stages.MainStage;
import dribblesoft.application.stages.SalleExamenStage;
import dribblesoft.application.tabulation.ListElevesParClasseSalle;
import dribblesoft.application.tabulation.ListElevesSalleExamen;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.application.utilities.Fonts;
import dribblesoft.flyWeight.FlyWeight;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class SalleExamenPane extends VBox {

    private final MyButton btnCreationAssignation;
    private final MyButton btnRepartitionParClasse;
    private final MyButton btnRepartitionParSalle;
    private final MyButton btnVueGraphiqueSalle;
    private final MyButton btnVueGraphiqueGlobale;

    private final Map<Integer, ListElevesParClasseSalle> cacheRepartitionParClasse = new HashMap<>();
    private final Map<Integer, ListElevesSalleExamen> cacheRepartitionParSalle = new HashMap<>();

    public SalleExamenPane() {
        setSpacing(80);
        setPadding(new Insets(70));
        setAlignment(Pos.CENTER);
        setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15, 0, 5, 5));

        Label title = new Label("Salles d'examens");
        title.setFont(Fonts.getFont(1));
        getChildren().add(title);

        HBox buttonBox = new HBox(60);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setBackground(Background.EMPTY);
        getChildren().add(buttonBox);

        this.btnCreationAssignation = createTileButton("Création des salles &\nAssignation aux élèves", "/application/icons/creation_salle.png");
        this.btnRepartitionParClasse = createTileButton("Liste répartition\npar classe", "/application/icons/repartition_classe.png");
        this.btnRepartitionParSalle = createTileButton("Liste répartition\npar salle", "/application/icons/repartition_salle.png");
        this.btnVueGraphiqueSalle = createTileButton("Vue graphique\nd'une salle", "/application/icons/vue_graphique_salle.png");
        this.btnVueGraphiqueGlobale = createTileButton("Vue graphique\n(toutes les salles)", "/application/icons/vue_graphique_salle.png");

        buttonBox.getChildren().addAll(
                btnCreationAssignation,
                btnRepartitionParClasse,
                btnRepartitionParSalle,
                btnVueGraphiqueSalle,
                btnVueGraphiqueGlobale
        );

        creationButtonHandler();
        repartitionParClasseButtonHandler();
        repartitionParSalleButtonHandler();
        vueGraphiqueSalleButtonHandler();
        vueGraphiqueGlobaleButtonHandler();
    }

    private void creationButtonHandler() {
        btnCreationAssignation.setOnAction(event -> {
            SalleExamenStage.getInstance().initialiseSteps();
        });
    }

    private void repartitionParClasseButtonHandler() {
        btnRepartitionParClasse.setOnAction(event -> {
            try {
                if (FlyWeight.getFlyWeight(19).getValues().isEmpty()) {
                    new ErrorDialog("Aucune classe disponible",
                            "Aucune classe n'a encore été enregistrée.",
                            "Veuillez enregistrer les classes avant de consulter la répartition.").showAndWait();
                    event.consume();
                    return;
                }

                boolean allEmpty = true;
                for (BaseDataModel base : FlyWeight.getFlyWeight(19).getValues()) {
                    AssignationPlacesClasse assign = (AssignationPlacesClasse) base;
                    for (ArrayList<SalleExamenData> list : assign.getListEleves().values()) {
                        if (!list.isEmpty()) {
                            allEmpty = false;
                            break;
                        }
                    }
                    if (!allEmpty) break;
                }

                if (allEmpty) {
                    new ErrorDialog("Aucune affectation réalisée",
                            "Aucune répartition d'élèves dans les salles n'a encore été réalisée.",
                            "Veuillez effectuer l'assignation avant de consulter la répartition.").showAndWait();
                    event.consume();
                    return;
                }

                HoraireCoursClasseLeft leftPane = new HoraireCoursClasseLeft(
                        "Sélectionnez une classe pour voir la répartition de ses élèves dans les salles d'examens",
                        classe -> {
                            int id = classe.getId();
                            ListElevesParClasseSalle view = cacheRepartitionParClasse.computeIfAbsent(id, ListElevesParClasseSalle::new);
                            ScrollPane scrollPane = new ScrollPane(view);
                            scrollPane.setFitToWidth(true);
                            scrollPane.setFitToHeight(true);
                            scrollPane.setPadding(new Insets(20));
                            scrollPane.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
                            scrollPane.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15, 0, 5, 5));
                            MainStage.getInstance().setCenter(scrollPane);
                        });
                leftPane.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15, 0, 5, 5));
                leftPane.setMaxWidth(MainStage.getInstance().getWidth() * 0.25);
                MainStage.getInstance().setLeft(leftPane);
            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
            }
        });
    }

    private void repartitionParSalleButtonHandler() {
        btnRepartitionParSalle.setOnAction(event -> {
            try {
                if (FlyWeight.getFlyWeight(12).getValues().isEmpty()) {
                    new ErrorDialog("Aucune salle disponible",
                            "Aucune salle d'examen n'a encore été créée.",
                            "Veuillez effectuer l'assignation avant de consulter la répartition.").showAndWait();
                    event.consume();
                    return;
                }

                boolean allEmpty = true;
                for (BaseDataModel base : FlyWeight.getFlyWeight(18).getValues()) {
                    AssignationPlacesSalle assign = (AssignationPlacesSalle) base;
                    if (!assign.getEleves().isEmpty()) {
                        allEmpty = false;
                        break;
                    }
                }

                if (allEmpty) {
                    new ErrorDialog("Aucune affectation réalisée",
                            "Aucune affectation d'élèves aux salles n'a encore été réalisée.",
                            "Veuillez effectuer l'assignation avant de consulter la répartition.").showAndWait();
                    event.consume();
                    return;
                }

                SalleExamenLeftPane leftPane = new SalleExamenLeftPane(
                        "Sélectionnez une salle pour voir la liste des élèves qui y sont affectés",
                        salle -> {
                            int idSalle = salle.getId();
                            ListElevesSalleExamen view = cacheRepartitionParSalle.computeIfAbsent(idSalle, ListElevesSalleExamen::new);
                            ScrollPane scrollPane = new ScrollPane(view);
                            scrollPane.setFitToWidth(true);
                            scrollPane.setFitToHeight(true);
                            scrollPane.setPadding(new Insets(20));
                            scrollPane.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
                            scrollPane.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15, 0, 5, 5));
                            MainStage.getInstance().setCenter(scrollPane);
                        });
                leftPane.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15, 0, 5, 5));
                leftPane.setMaxWidth(MainStage.getInstance().getWidth() * 0.25);
                MainStage.getInstance().setLeft(leftPane);
            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
            }
        });
    }

    private void vueGraphiqueSalleButtonHandler() {
        btnVueGraphiqueSalle.setOnAction(event -> {
            try {
                if (FlyWeight.getFlyWeight(12).getValues().isEmpty()) {
                    new ErrorDialog("Aucune salle disponible",
                            "Aucune salle d'examen n'a encore été créée.",
                            "Veuillez créer les salles avant de consulter la vue graphique.").showAndWait();
                    event.consume();
                    return;
                }

                SalleExamenLeftPane leftPane = new SalleExamenLeftPane(
                        "Sélectionnez une salle pour voir sa vue graphique",
                        salle -> {
                            try {
                                AssignationPlacesSalle data = (AssignationPlacesSalle) FlyWeight.getFlyWeight(18).get(salle.getId());
                                if (data == null || data.getEleves().isEmpty()) {
                                    new ErrorDialog("Aucune assignation disponible",
                                            "Aucun élève n'a été assigné à une salle d'examens.",
                                            "Veuillez générer l'assignation avant de consulter la vue graphique.").showAndWait();
                                    event.consume();
                                    return;
                                }
                                SalleGraphicView graphicView = new SalleGraphicView(salle);
                                graphicView.populate(data);
                                graphicView.setPadding(new Insets(20));
                                graphicView.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
                                graphicView.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15, 0, 5, 5));
                                MainStage.getInstance().setCenter(graphicView);
                            } catch (DatabaseAccessException dae) {
                                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
                            } catch (TriggerException te) {
                                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                            }
                        });
                leftPane.setPadding(new Insets(20));
                leftPane.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
                leftPane.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15, 0, 5, 5));
                leftPane.setMaxWidth(MainStage.getInstance().getWidth() * 0.25);
                MainStage.getInstance().setLeft(leftPane);
            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
            }
        });
    }

    private void vueGraphiqueGlobaleButtonHandler() {
        btnVueGraphiqueGlobale.setOnAction(event -> {
            try {
                if (FlyWeight.getFlyWeight(12).getValues().isEmpty()) {
                    new ErrorDialog("Aucune salle disponible",
                            "Aucune salle d'examen n'a encore été créée.",
                            "Veuillez créer les salles avant de consulter la vue graphique globale.").showAndWait();
                    event.consume();
                    return;
                }

                boolean allEmpty = true;
                for (BaseDataModel base : FlyWeight.getFlyWeight(18).getValues()) {
                    AssignationPlacesSalle assign = (AssignationPlacesSalle) base;
                    if (!assign.getEleves().isEmpty()) {
                        allEmpty = false;
                        break;
                    }
                }

                if (allEmpty) {
                    new ErrorDialog("Aucune affectation réalisée",
                            "Aucune affectation d'élèves aux salles n'a encore été réalisée.",
                            "Veuillez effectuer les assignations avant de consulter la vue graphique globale.").showAndWait();
                    event.consume();
                    return;
                }

                VBox container = new VBox(30);
                container.setAlignment(Pos.TOP_CENTER);
                container.setPadding(new Insets(20));
                container.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));

                for (BaseDataModel base : FlyWeight.getFlyWeight(12).getValues()) {
                    SalleExamen salle = (SalleExamen) base;
                    AssignationPlacesSalle assign = (AssignationPlacesSalle) FlyWeight.getFlyWeight(18).get(salle.getId());
                    if (assign == null || assign.getEleves().isEmpty()) continue;

                    SalleGraphicView view = new SalleGraphicView(salle);
                    view.populate(assign);
                    view.setFitToWidth(true);
                    view.setFitToHeight(true);
                    view.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
                    view.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
                    container.getChildren().add(view);
                }

                ScrollPane scrollPane = new ScrollPane(container);
                scrollPane.setFitToWidth(true);
                scrollPane.setPadding(new Insets(10));
                scrollPane.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
                scrollPane.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15, 0, 5, 5));

                MainStage.getInstance().setLeft(null);
                MainStage.getInstance().setCenter(scrollPane);

            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
            }
        });
    }

    private MyButton createTileButton(String label, String iconPath) {
        Image icon = new Image(Objects.requireNonNull(getClass().getResourceAsStream(iconPath)));
        ImageView iconView = new ImageView(icon);
        iconView.setFitWidth(48);
        iconView.setFitHeight(48);
        MyButton button = new MyButton(label);
        button.setGraphic(iconView);
        button.setContentDisplay(ContentDisplay.TOP);
        button.setPrefSize(180, 120);
        button.setFont(Fonts.getFont(5));
        button.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15, 0, 5, 5));
        return button;
    }

    public MyButton getBtnCreationAssignation() {
        return btnCreationAssignation;
    }

    public MyButton getBtnRepartitionParClasse() {
        return btnRepartitionParClasse;
    }

    public MyButton getBtnRepartitionParSalle() {
        return btnRepartitionParSalle;
    }

    public MyButton getBtnVueGraphiqueSalle() {
        return btnVueGraphiqueSalle;
    }

    public MyButton getBtnVueGraphiqueGlobale() {
        return btnVueGraphiqueGlobale;
    }
}