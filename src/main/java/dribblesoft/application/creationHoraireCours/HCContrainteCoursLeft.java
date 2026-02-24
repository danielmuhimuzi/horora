package dribblesoft.application.creationHoraireCours;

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
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.scene.text.TextFlow;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class HCContrainteCoursLeft extends VBox {
    private final TreeView<BaseDataModel> arbre;
    private final TreeItem<BaseDataModel> rootItem;

    public HCContrainteCoursLeft() {
        BackgroundFill fill = Backgrounds.get(2);
        this.setBackground(new Background(fill));
        this.setPadding(new Insets(20.0));
        this.setSpacing(20.0);

        TextFlow textFlow = createTextFlow();
        this.arbre = createTree();
        this.rootItem = new TreeItem<>();
        this.rootItem.setExpanded(true);
        this.arbre.setRoot(this.rootItem);
        this.arbre.setShowRoot(false);
        this.arbre.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        this.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/application/cssFiles/horaire-classe.css")).toExternalForm());
        this.createOptionItems();
        this.getChildren().addAll(textFlow, this.arbre);
    }

    private TreeView<BaseDataModel> createTree() {
        TreeView<BaseDataModel> view = new TreeView<>();
        view.setStyle("-fx-background-color: transparent;");
        view.setCellFactory(tree -> new CustomTreeCellHCContrainteCoursLeft());
        return view;
    }

    private TextFlow createTextFlow() {
        Text text = new Text("Liste des cours par classe");
        text.setTextAlignment(TextAlignment.LEFT);
        return new TextFlow(text);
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
        } catch (Exception e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
        }
    }

    private void createClasseItems(TreeItem<BaseDataModel> optionItem) {
        Option option = (Option) optionItem.getValue();
        try {
            // Use a map to track classes by degree - will only keep one class per degree
            Map<Classe.Degre, Classe> classesByDegree = new HashMap<>();

            for (BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.CLASSE).getForEach(option.getClasses())) {
                Classe classe = (Classe) base;
                Classe.Degre degree = classe.getDegre().getValeur();

                // Only add this class if we haven't seen this degree before or if we want to replace the existing one
                // You can modify the condition here if you need a specific rule for which class to keep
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
        } catch (Exception e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
        }
    }

    public ReadOnlyObjectProperty<TreeItem<BaseDataModel>> getSelectedItemProperty() {
        return this.arbre.getSelectionModel().selectedItemProperty();
    }

    public void selectFirstItem() {
        if (!this.rootItem.getChildren().isEmpty()) {
            TreeItem<BaseDataModel> opItem = this.rootItem.getChildren().get(0);
            if (!opItem.getChildren().isEmpty()) {
                TreeItem<BaseDataModel> clItem = opItem.getChildren().get(0);
                this.arbre.getSelectionModel().select(clItem);
            }
        }
    }
}