package dribblesoft.application.stages;

import dribblesoft.DatabaseAccess.RootAccess.HororaConnection;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.panes.*;
import dribblesoft.application.panes.creation.CClasse;
import dribblesoft.application.panes.creation.CEcole;
import dribblesoft.application.panes.creation.COption;
import dribblesoft.application.panes.creation.CProf;
import dribblesoft.application.printing.HororaPrintUtils;
import dribblesoft.application.printing.ImpressionHandler;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.application.utilities.CustomMenuBar;
import dribblesoft.application.utilities.CustomMenuBar.MenuAction;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Background;
import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Color;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.sql.SQLException;

public class MainStage extends Stage {
    private static MainStage instance;
    private final BorderPane root = new BorderPane();
    private final CustomMenuBar menuBar = new CustomMenuBar();
    public final HomePane homePane;

    public MainStage() {
        this.homePane = new HomePane();

        this.setOnCloseRequest(event -> {
            try {
                HororaConnection.getConnectionInstance().shutdownDatabase();
            } catch (SQLException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
            }
        });

        this.root.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.root.setTop(this.menuBar);
        this.root.centerProperty().addListener((obs, oldNode, newNode) -> {
            if (newNode != null) {
                Node printable = HororaPrintUtils.findPrintable(newNode);
                ImpressionHandler.getInstance().setPrintable(printable);
            } else {
                ImpressionHandler.getInstance().setPrintable(null);
            }
        });

        this.setCenter(homePane);

        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        Scene scene = new Scene(this.root, screenBounds.getWidth(), screenBounds.getHeight());
        this.setScene(scene);
        this.setX(screenBounds.getMinX());
        this.setY(screenBounds.getMinY());
        this.setWidth(screenBounds.getWidth());
        this.setHeight(screenBounds.getHeight());
        this.setTitle("HORORA SOFTWARE by dribblesoft.com");
        this.getIcons().add(new Image("/application/icons/logo_horora_titlebar.png"));

        Platform.runLater(() -> {
            int accueilIndex = this.menuBar.getMenus().indexOf(this.menuBar.getMenuAcceuil());
            int i = 0;
            for (Node node : this.menuBar.lookupAll(".menu")) {
                if (i == accueilIndex) {
                    node.addEventHandler(MouseEvent.MOUSE_CLICKED, event -> {
                        this.setLeft(null);
                        this.setCenter(homePane);
                        event.consume();
                    });
                    break;
                }
                ++i;
            }
        });

        Platform.runLater(() -> {
            int sallesIndex = this.menuBar.getMenus().indexOf(this.menuBar.getMenuSalleDExamens());
            int i = 0;
            for (Node node : this.menuBar.lookupAll(".menu")) {
                if (i == sallesIndex) {
                    node.addEventHandler(MouseEvent.MOUSE_CLICKED, event -> {
                        this.setLeft(null);
                        this.setCenter(new SalleExamenPane());
                        event.consume();
                    });
                    break;
                }
                ++i;
            }
        });

        this.menuBar.setAction(MenuAction.CREATION_ECOLE, event -> {
            CEcole cEcolePane = new CEcole();
            DropShadow shadow = new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15.0, 0.0, 5.0, 5.0);
            cEcolePane.setEffect(shadow);
            cEcolePane.setAlignment(Pos.CENTER);
            this.setLeft(null);
            this.setCenter(cEcolePane);
        });

        this.menuBar.setAction(MenuAction.CREATION_OPTION, event -> {
            COption cOptionPane = new COption();
            DropShadow shadow = new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15.0, 0.0, 5.0, 5.0);
            cOptionPane.setEffect(shadow);
            cOptionPane.setAlignment(Pos.CENTER);
            this.setLeft(null);
            this.setCenter(cOptionPane);
        });

        this.menuBar.setAction(MenuAction.CREATION_CLASSE, event -> {
            CClasse cClassePane = new CClasse();
            DropShadow shadow = new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15.0, 0.0, 5.0, 5.0);
            cClassePane.setEffect(shadow);
            cClassePane.setAlignment(Pos.CENTER);
            this.setLeft(null);
            this.setCenter(cClassePane);
        });

        this.menuBar.setAction(MenuAction.CREATION_PROF, event -> {
            CProf cProfPane = new CProf();
            DropShadow shadow = new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15.0, 0.0, 5.0, 5.0);
            cProfPane.setEffect(shadow);
            cProfPane.setAlignment(Pos.CENTER);
            this.setLeft(null);
            this.setCenter(cProfPane);
        });

        Platform.runLater(() -> {
            int horairesIndex = this.menuBar.getMenus().indexOf(this.menuBar.getMenuHorairesCours());
            int i = 0;
            for (Node node : this.menuBar.lookupAll(".menu")) {
                if (i == horairesIndex) {
                    node.addEventHandler(MouseEvent.MOUSE_CLICKED, event -> {
                        this.setLeft(null);
                        this.setCenter(new HoraireMenuPane());
                        event.consume();
                    });
                    break;
                }
                ++i;
            }
        });

        Platform.runLater(() -> {
            int imprimerIndex = this.menuBar.getMenus().indexOf(this.menuBar.getMenuImprimer());
            int i = 0;
            for (Node node : this.menuBar.lookupAll(".menu")) {
                if (i == imprimerIndex) {
                    node.addEventHandler(MouseEvent.MOUSE_CLICKED, event -> {
                        ImpressionHandler.getInstance().print();
                        event.consume();
                    });
                    break;
                }
                ++i;
            }
        });

        this.menuBar.setAction(MenuAction.PREMIER_SEMESTRE, event -> {
            this.setLeft(null);
            this.setCenter(new HoraireExamS1MenuPane());
        });

        this.menuBar.setAction(MenuAction.SECOND_SEMESTRE, event -> {
            this.setLeft(null);
            this.setCenter(new HoraireExamS2MenuPane());
        });

        this.menuBar.setAction(MenuAction.COPIES_EX_S1, event -> {
            this.setLeft(null);
            this.setCenter(new GestionCopiesExS1());
        });

        this.menuBar.setAction(MenuAction.COPIES_EX_S2, event -> {
            this.setLeft(null);
            this.setCenter(new GestionCopiesExS2());
        });

        this.menuBar.setAction(MenuAction.SURV_EX_S1, event -> {
            this.setLeft(null);
            this.setCenter(new HorSurvExS1Pane());
        });

        this.menuBar.setAction(MenuAction.SURV_EX_S2, event -> {
            this.setLeft(null);
            this.setCenter(new HorSurvExS2Pane());
        });
    }

    public static MainStage getInstance() {
        if (instance == null) {
            instance = new MainStage();
        }
        return instance;
    }

    public CustomMenuBar getMenuBar() {
        return this.menuBar;
    }

    public void setCenter(Node node) {
        this.root.setCenter(node);
    }

    public void setLeft(Node node) {
        this.root.setLeft(node);
    }

    public void setRight(Node node) {
        this.root.setRight(node);
    }

    public void setBottom(Node node) {
        this.root.setBottom(node);
    }

    public Node getCenter() {
        return this.root.getCenter();
    }

    public Node getLeft() {
        return this.root.getLeft();
    }

    public Node getRight() {
        return this.root.getRight();
    }

    public Node getBottom() {
        return this.root.getBottom();
    }
}