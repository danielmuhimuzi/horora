/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.geometry.Insets
 *  javafx.scene.Node
 *  javafx.scene.control.SelectionMode
 *  javafx.scene.control.TreeCell
 *  javafx.scene.control.TreeItem
 *  javafx.scene.control.TreeView
 *  javafx.scene.layout.Background
 *  javafx.scene.layout.BackgroundFill
 *  javafx.scene.layout.VBox
 *  javafx.scene.text.Text
 *  javafx.scene.text.TextAlignment
 *  javafx.scene.text.TextFlow
 */
package dribblesoft.application.menuDocuments;


import dribblesoft.DataRepresntation.DataModel.Prof;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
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

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public class HoraireCoursProfLeft
extends VBox {
    private TreeView<Prof> arbre;
    private TreeItem<Prof> rootItem;
    private TextFlow textFlow;
    private final Consumer<Prof> onProfSelected;
    private final String instructionText;

    public HoraireCoursProfLeft(String instructionText, Consumer<Prof> onProfSelected) {
        this.instructionText = instructionText;
        this.onProfSelected = onProfSelected;
        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.setPadding(new Insets(20.0));
        this.setSpacing(20.0);
        this.createTextFlow();
        this.createTree();
        this.populateProfs();
        this.getChildren().addAll(this.textFlow, this.arbre);
        this.getStylesheets().add(Objects.requireNonNull(this.getClass().getResource("/application/cssFiles/horaire-classe.css")).toExternalForm());
    }

    private void createTextFlow() {
        Text text = new Text(this.instructionText);
        text.setFont(Fonts.getFont(4));
        this.textFlow = new TextFlow(text);
        this.textFlow.setTextAlignment(TextAlignment.LEFT);
    }

    private void createTree() {
        this.arbre = new TreeView<>();
        this.arbre.setStyle("-fx-background-color: transparent;");
        this.arbre.setCellFactory(tree -> new TreeCell<>(){

            protected void updateItem(Prof item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    this.setText(null);
                } else {
                    String formatted = item.getNom().getValeur() + " " + item.getPostNom().getValeur().charAt(0) + ". " + item.getPrenom().getValeur();
                    this.setText(formatted);
                }
            }
        });
        this.arbre.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        this.rootItem = new TreeItem<>();
        this.rootItem.setExpanded(true);
        this.arbre.setRoot(this.rootItem);
        this.arbre.setShowRoot(false);
        this.arbre.getSelectionModel().selectedItemProperty().addListener((obs, oldItem, newItem) -> {
            if (newItem != null && newItem.getValue() != null) {
                this.onProfSelected.accept(newItem.getValue());
            }
        });
    }

    private void populateProfs() {
        try {
            List<Prof> profs = FlyWeight.getFlyWeight(3).getValues().stream().map(p -> (Prof)p).sorted(Comparator.comparing(p -> p.getNom().getValeur())).toList();
            for (Prof prof : profs) {
                TreeItem<Prof> item = new TreeItem<>(prof);
                this.rootItem.getChildren().add(item);
            }
            if (!this.rootItem.getChildren().isEmpty()) {
                TreeItem<Prof> first = this.rootItem.getChildren().get(0);
                first.setExpanded(true);
                this.arbre.getSelectionModel().select(first);
            }
        }
        catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
        }
        catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }
    }

    public TreeView<Prof> getArbre() {
        return this.arbre;
    }

    public void refresh() {
        this.arbre.setRoot(null);
        this.rootItem.getChildren().clear();
        this.populateProfs();
        this.arbre.getSelectionModel().clearSelection();
        this.arbre.setRoot(this.rootItem);
        this.arbre.refresh();
    }
}
