package dribblesoft.application.menuDocuments;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Option;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.dialogBoxes.HororaErrorAlert.HororaErrorType;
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

import java.util.*;
import java.util.function.Consumer;

public class HoraireCoursClasseLeft extends VBox {

    private TreeView<BaseDataModel> arbre;
    private TreeItem<BaseDataModel> rootItem;
    private TextFlow textFlow;
    private final Consumer<Classe> onClasseSelected;
    private final String instructionText;

    public HoraireCoursClasseLeft(String instructionText, Consumer<Classe> onClasseSelected) {
        this.instructionText = instructionText;
        this.onClasseSelected = onClasseSelected;

        setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        setPadding(new Insets(20));
        setSpacing(20);

        createTextFlow();
        createTree();
        createOptionItems();

        getChildren().addAll(textFlow, arbre);
        getStylesheets().add(Objects.requireNonNull(getClass().getResource("/application/cssFiles/horaire-classe.css")).toExternalForm());
    }

    private void createTextFlow() {
        Text text = new Text(this.instructionText);
        text.setFont(Fonts.getFont(3));
        this.textFlow = new TextFlow(text);
        this.textFlow.setTextAlignment(TextAlignment.LEFT);
    }

    private void createTree() {
        this.arbre = new TreeView<>();
        this.arbre.setCellFactory(tree -> new CustomTreeCell());
        this.arbre.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        this.rootItem = new TreeItem<>();
        this.rootItem.setExpanded(true);
        this.arbre.setRoot(this.rootItem);
        this.arbre.setShowRoot(false);

        this.arbre.getSelectionModel().selectedItemProperty().addListener((obs, oldItem, newItem) -> {
            if (newItem != null && newItem.getValue() instanceof Classe selectedClasse) {
                this.onClasseSelected.accept(selectedClasse);
            }
        });

        this.arbre.setStyle("-fx-background-color: transparent;");
    }

    private void createOptionItems() {
        try {
            FlyWeight.getFlyWeight(FlyWeight.OPTION).refresh();
            FlyWeight.getFlyWeight(FlyWeight.CLASSE).refresh();
            List<Option> options = FlyWeight.getFlyWeight(FlyWeight.OPTION).getValues().stream()
                    .map(model -> (Option) model)
                    .toList();

            if (options.isEmpty()) return;

            TreeItem<BaseDataModel> firstClasseItem = null;
            TreeItem<BaseDataModel> optionWithFirstClass = null;

            for (Option option : options) {
                TreeItem<BaseDataModel> optionItem = new TreeItem<>(option);
                this.rootItem.getChildren().add(optionItem);

                ArrayList<Classe> classes = new ArrayList<>();
                for (int idCl : option.getClasses()) {
                    try {
                        Classe classe = (Classe) FlyWeight.getFlyWeight(FlyWeight.CLASSE).get(idCl);
                        classes.add(classe);
                    } catch (DatabaseAccessException dae) {
                        HororaErrorAlert.showError(HororaErrorType.SELECT, dae.getSource());
                    } catch (TriggerException te) {
                        HororaErrorAlert.showError(HororaErrorType.TRIGGER, te);
                    }
                }

                classes.sort(
                        Comparator.comparing((Classe c) -> c.getDegre().getValeur().chiffre())
                                .thenComparing(c -> Optional.ofNullable(c.getOrdre().getValeur()).orElse(""))
                );

                for (Classe classe : classes) {
                    TreeItem<BaseDataModel> classeItem = new TreeItem<>(classe);
                    optionItem.getChildren().add(classeItem);

                    if (firstClasseItem == null) {
                        firstClasseItem = classeItem;
                        optionWithFirstClass = optionItem; // mémoriser son parent
                    }
                }
            }

            // ouvrir l’option qui contient la première classe rencontrée
            if (optionWithFirstClass != null) {
                optionWithFirstClass.setExpanded(true);
            }

            // ensuite sélectionner la classe
            if (firstClasseItem != null) {
                arbre.getSelectionModel().select(firstClasseItem);
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorType.TRIGGER, te);
        }
    }

    public TreeView<BaseDataModel> getArbre() {
        return this.arbre;
    }

    public void refresh() {
        this.arbre.setRoot(null);
        this.rootItem.getChildren().clear();
        this.createOptionItems();
        // Don't clear the selection here as createOptionItems already sets proper selection
        this.arbre.setRoot(this.rootItem);
        this.arbre.refresh();
    }
}