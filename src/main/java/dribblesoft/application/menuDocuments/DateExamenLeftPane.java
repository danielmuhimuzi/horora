package dribblesoft.application.menuDocuments;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.Utility.SessionExamen;
import dribblesoft.DataRepresntation.horaireExamen.DayEx;
import dribblesoft.DataRepresntation.horaireExamen.HEComponent;
import dribblesoft.DataRepresntation.horaireExamen.HoraireExamenProf;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.dialogBoxes.HororaErrorAlert.HororaErrorType;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.application.utilities.Fonts;
import dribblesoft.flyWeight.FlyWeight;
import javafx.geometry.Insets;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.layout.Background;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.scene.text.TextFlow;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.*;
import java.util.function.Consumer;

public class DateExamenLeftPane extends VBox {

    private final TreeView<LocalDate> arbre;
    private final TreeItem<LocalDate> rootItem;
    private final TextFlow textFlow;
    private final Consumer<LocalDate> onDateSelected;
    private final int session;

    public DateExamenLeftPane(Consumer<LocalDate> onDateSelected, int session) {
        this.onDateSelected = onDateSelected;
        this.session = session;

        setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        setPadding(new Insets(20));
        setSpacing(20);

        this.textFlow = new TextFlow();
        createTextFlow();

        this.arbre = createTree();
        this.rootItem = new TreeItem<>();
        this.rootItem.setExpanded(true);
        this.arbre.setRoot(this.rootItem);
        this.arbre.setShowRoot(false);

        populateDates();

        getChildren().addAll(textFlow, arbre);
        getStylesheets().add(Objects.requireNonNull(getClass().getResource("/application/cssFiles/horaire-classe.css")).toExternalForm());
    }

    private void createTextFlow() {
        Text text = new Text("Sélectionnez une date pour voir la distribution des copies");
        text.setFont(Fonts.getFont(4));
        this.textFlow.getChildren().add(text);
        this.textFlow.setTextAlignment(TextAlignment.LEFT);
    }

    private TreeView<LocalDate> createTree() {
        TreeView<LocalDate> tree = new TreeView<>();
        tree.setStyle("-fx-background-color: transparent;");

        tree.setCellFactory(tv -> new TreeCell<>() {
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    String dayOfWeek = item.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.FRENCH);
                    String month = item.getMonth().getDisplayName(TextStyle.FULL, Locale.FRENCH);
                    setText(dayOfWeek + " " + item.getDayOfMonth() + " " + month + " " + item.getYear());
                    setStyle("-fx-font-size: 15px; -fx-text-fill: black;");
                }
            }
        });

        tree.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        tree.getSelectionModel().selectedItemProperty().addListener((obs, oldItem, newItem) -> {
            if (newItem != null && newItem.getValue() != null) {
                onDateSelected.accept(newItem.getValue());
            }
        });

        return tree;
    }

    private void populateDates() {
        try {
            int flyWeightArg = session == SessionExamen.PREMIER_SEMESTRE ? FlyWeight.HORAIRE_EX_PR_S1 : FlyWeight.HORAIRE_EX_PR_S2;

            Collection<BaseDataModel> profs = FlyWeight.getFlyWeight(flyWeightArg).getValues();
            Optional<BaseDataModel> any = profs.stream().findAny();
            if (any.isEmpty()) return;

            HoraireExamenProf horaire = (HoraireExamenProf) any.get();
            horaire.selectStruct();
            horaire.buildKernel();

            for(List<HEComponent> listComponent : horaire.getKernel().getChildren().values()){
                DayEx day = (DayEx) listComponent.get(0);
                if (!day.isBlocus()) {
                    TreeItem<LocalDate> item = new TreeItem<>(day.getDate());
                    rootItem.getChildren().add(item);
                }
            }

            if (!rootItem.getChildren().isEmpty()) {
                arbre.getSelectionModel().select(rootItem.getChildren().get(0));
            }

        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorType.TRIGGER, te);
        }
    }
}
