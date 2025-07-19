package dribblesoft.application.creationHoraireCours;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Option;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.application.utilities.Fonts;
import dribblesoft.flyWeight.FlyWeight;
import javafx.geometry.Insets;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.layout.Background;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.scene.text.TextFlow;

import java.util.Objects;

public class HCAssChargeHorProfLeft extends VBox {

    private TreeView<BaseDataModel> arbre;
    private TreeItem<BaseDataModel> rootItem;
    private TextFlow textFlow;

    public HCAssChargeHorProfLeft() {
        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.setPadding(new Insets(20.0));
        this.setSpacing(20.0);
        this.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/application/cssFiles/horaire-classe.css")).toExternalForm());

        createTextFlow();
        createTree();
        createOptionItems();

        this.getChildren().addAll(textFlow, arbre);

        HCAssChargeHorProf6DnDManager.setSource(this.arbre);
    }

    private void createTextFlow() {
        Text text = new Text("Liste de cours");
        text.setFont(Fonts.getFont(5));
        this.textFlow = new TextFlow(text);
        this.textFlow.setTextAlignment(TextAlignment.LEFT);
    }

    private void createTree() {
        this.arbre = new TreeView<>();
        this.arbre.setStyle("-fx-background-color: transparent;");
        this.arbre.setCellFactory(tree -> new CustomTreeCellAssChargeHor());

        this.rootItem = new TreeItem<>();
        this.rootItem.setExpanded(true);
        this.arbre.setRoot(rootItem);
        this.arbre.setShowRoot(false);
        this.arbre.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
    }

    private void createOptionItems() {
        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(22).getValues()) {
                Option option = (Option) base;
                TreeItem<BaseDataModel> optionItem = new TreeItem<>(option);
                this.rootItem.getChildren().add(optionItem);
                createClasseItems(optionItem);
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }

    private void createClasseItems(TreeItem<BaseDataModel> optionItem) {
        Option option = (Option) optionItem.getValue();
        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(2).getForEach(option.getClasses())) {
                Classe classe = (Classe) base;
                TreeItem<BaseDataModel> classeItem = new TreeItem<>(classe);
                optionItem.getChildren().add(classeItem);
                createCoursItems(classeItem);
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }

    private void createCoursItems(TreeItem<BaseDataModel> classeItem) {
        Classe classe = (Classe) classeItem.getValue();
        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(1).getForEach(classe.getListeCours())) {
                TreeItem<BaseDataModel> coursItem = new TreeItem<>(base);
                classeItem.getChildren().add(coursItem);
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }
}