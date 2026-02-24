package dribblesoft.application.creationHoraireExamen;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Option;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.flyWeight.FlyWeight;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.geometry.Insets;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.layout.Background;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.scene.text.TextFlow;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class HEContrainteExamenCreationLeft extends VBox {
    private TreeView<BaseDataModel> arbre;
    private TreeItem<BaseDataModel> rootItem;
    private TextFlow textFlow;

    public HEContrainteExamenCreationLeft() {
        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.setPadding(new Insets(20));
        this.setSpacing(20);
        createTextFlow();
        createTree();
        createOptionItems();
        this.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/application/cssFiles/horaire-classe.css")).toExternalForm());
        this.getChildren().addAll(textFlow, arbre);
    }

    private void createTextFlow() {
        Text text = new Text("Liste de cours");
        textFlow = new TextFlow(text);
        textFlow.setTextAlignment(TextAlignment.LEFT);
    }

    private void createTree() {
        arbre = new TreeView<>();
        arbre.setStyle("-fx-background-color: transparent;");
        arbre.setCellFactory(tree -> new CustomTreeCellHEContrainteCoursLeft());
        rootItem = new TreeItem<>();
        rootItem.setExpanded(true);
        arbre.setRoot(rootItem);
        arbre.setShowRoot(false);
        arbre.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
    }

    private void createOptionItems() {
        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(22).getValues()) {
                Option option = (Option) base;
                TreeItem<BaseDataModel> optionItem = new TreeItem<>(option);
                rootItem.getChildren().add(optionItem);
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
            // Use a map to track classes by degree - will only keep one class per degree
            Map<Classe.Degre, Classe> classesByDegree = new HashMap<>();

            for (BaseDataModel base : FlyWeight.getFlyWeight(2).getForEach(option.getClasses())) {
                Classe classe = (Classe) base;
                Classe.Degre degree = classe.getDegre().getValeur();

                // Only add this class if we haven't seen this degree before
                if (!classesByDegree.containsKey(degree)) {
                    classesByDegree.put(degree, classe);
                }
            }

            // Add only the filtered classes to the tree
            for (Classe classe : classesByDegree.values()) {
                TreeItem<BaseDataModel> classeItem = new TreeItem<>(classe);
                optionItem.getChildren().add(classeItem);
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }

    public ReadOnlyObjectProperty<TreeItem<BaseDataModel>> getSelectedItemProperty() {
        return arbre.getSelectionModel().selectedItemProperty();
    }

    public void selectFirstItem() {
        if (!rootItem.getChildren().isEmpty()) {
            TreeItem<BaseDataModel> opItem = rootItem.getChildren().get(0);
            if (!opItem.getChildren().isEmpty()) {
                TreeItem<BaseDataModel> clItem = opItem.getChildren().get(0);
                arbre.getSelectionModel().select(clItem);
            }
        }
    }
}