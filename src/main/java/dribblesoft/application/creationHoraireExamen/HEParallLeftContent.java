package dribblesoft.application.creationHoraireExamen;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.utilities.Backgrounds;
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

public class HEParallLeftContent extends VBox {
    private final Classe.Degre degre;
    private TreeView<BaseDataModel> arbre;
    private TreeItem<BaseDataModel> rootItem;
    private TextFlow textFlow;

    public HEParallLeftContent(Classe.Degre degre) {
        this.degre = degre;

        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.setPadding(new Insets(20));
        this.setSpacing(20);

        createTextFlow();
        createTree();
        createClasseItems();

        this.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/application/cssFiles/horaire-classe.css")).toExternalForm());
        this.getChildren().addAll(textFlow, arbre);
    }

    private void createTextFlow() {
        Text text = new Text("Prenez les cours ici et glissez-les vers le tronc commun correspondant");
        this.textFlow = new TextFlow(text);
        this.textFlow.setTextAlignment(TextAlignment.LEFT);
    }

    private void createTree() {
        this.arbre = new TreeView<>();
        this.arbre.setStyle("-fx-background-color: transparent;");
        this.arbre.setCellFactory(tree -> new CustomTreeCell());
        this.rootItem = new TreeItem<>();
        this.rootItem.setExpanded(true);
        this.arbre.setRoot(rootItem);
        this.arbre.setShowRoot(false);
        this.arbre.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
    }

    private void createClasseItems() {
        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(2).getValues()) {
                Classe classe = (Classe) base;
                if (!classe.getDegre().getValeur().equals(this.degre)) continue;

                TreeItem<BaseDataModel> classeItem = new TreeItem<>(classe);
                rootItem.getChildren().add(classeItem);
                createCoursItems(classeItem);
            }
        } catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
        } catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }
    }

    private void createCoursItems(TreeItem<BaseDataModel> classeItem) {
        Classe classe = (Classe) classeItem.getValue();
        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(1).getForEach(classe.getListeCours())) {
                TreeItem<BaseDataModel> coursItem = new TreeItem<>(base);
                classeItem.getChildren().add(coursItem);
            }
        } catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
        } catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }
    }
}