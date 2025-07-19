package dribblesoft.application.panes;

import dribblesoft.DataRepresntation.general.ProgressionMonitor;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.ErrorDialog;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.stages.MainStage;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.application.utilities.Fonts;
import dribblesoft.flyWeight.FlyWeight;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.ContentDisplay;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;

import java.util.Objects;

public class HomePane extends HBox {
    private static HomePane instance;

    private final Parent ecolePane = EcolePane.getInstance();
    private final Parent optionPane = OptionPane.getInstance();
    private final Parent classesPane = ClassePane.getInstance();
    private final Parent enseignantsPane = ProfPane.getInstance();
    private final Parent contactsPane = ContactPane.getInstance();

    private HomePane() {
        this.setAlignment(Pos.CENTER);
        this.setSpacing(60);
        this.setPadding(new Insets(70));
        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15, 0, 5, 5));

        this.getChildren().addAll(
                createMyTileButton("École", "/application/icons/ecole.png", CenterPanes.ECOLE_PANE),
                createMyTileButton("Options", "/application/icons/options.png", CenterPanes.OPTION_PANE),
                createMyTileButton("Classes", "/application/icons/classes.png", CenterPanes.CLASSE_PANE),
                createMyTileButton("Enseignants", "/application/icons/enseignants.png", CenterPanes.ENSEIGNANTS_PANE),
                createMyTileButton("Contactez-nous", "/application/icons/contacts.png", CenterPanes.CONTACT_PANE)
        );
    }

    public static HomePane getInstance() {
        if (instance == null) {
            instance = new HomePane();
        }
        return instance;
    }

    private MyButton createMyTileButton(String label, String iconPath, CenterPanes center) {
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

        button.setOnAction(event -> {
            switch (center) {
                case ECOLE_PANE:
                    if (ecolePane != null) {
                        MainStage.getInstance().setCenter(ecolePane);
                        MainStage.getInstance().setLeft(null);
                    }
                    break;
                case OPTION_PANE:
                    if (optionPane != null) {
                        try {
                            if(!ProgressionMonitor.get().isEcoleReady()){
                                new ErrorDialog("Erreur Ecole",
                                        "L'école n'a pas encore été enregistrée.",
                                        "Veuillez enregistrer l'école avant de consulter les options.").showAndWait();
                                event.consume();
                                return;
                            }
                        } catch (DatabaseAccessException e) {
                            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
                            return;
                        } catch (TriggerException e) {
                            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
                            return;
                        }

                        MainStage.getInstance().setCenter(optionPane);
                        MainStage.getInstance().setLeft(null);
                    }
                    break;
                case CLASSE_PANE:
                    if (classesPane != null) {
                        try {
                            if(FlyWeight.getFlyWeight(FlyWeight.OPTION).getValues().isEmpty()){
                                new ErrorDialog("Erreur option",
                                        "Aucune option n'a encore été enregistrée.",
                                        "Veuillez enregistrer les options avant de consulter les classes.").showAndWait();
                                event.consume();
                                return;
                            }
                        } catch (DatabaseAccessException e) {
                            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
                            return;
                        } catch (TriggerException e) {
                            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
                            return;
                        }

                        MainStage.getInstance().setCenter(classesPane);
                        MainStage.getInstance().setLeft(null);
                    }
                    break;
                case ENSEIGNANTS_PANE:
                    if (enseignantsPane != null) {
                        try {
                            if(!ProgressionMonitor.get().isEcoleReady()){
                                new ErrorDialog("Erreur Ecole",
                                        "L'école n'a pas encore été enregistrée.",
                                        "Veuillez enregistrer l'école avant de consulter les enseignants.").showAndWait();
                                event.consume();
                                return;
                            }
                        } catch (DatabaseAccessException e) {
                            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
                            return;
                        } catch (TriggerException e) {
                            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
                            return;
                        }

                        MainStage.getInstance().setCenter((Node) enseignantsPane);
                        MainStage.getInstance().setLeft(null);
                    }
                    break;
                case CONTACT_PANE:
                    if (contactsPane != null) {
                        MainStage.getInstance().setCenter((Node) contactsPane);
                        MainStage.getInstance().setLeft(null);
                    }
                    break;
            }
        });

        return button;
    }

    private enum CenterPanes {
        ECOLE_PANE,
        OPTION_PANE,
        CLASSE_PANE,
        ENSEIGNANTS_PANE,
        CONTACT_PANE
    }
}