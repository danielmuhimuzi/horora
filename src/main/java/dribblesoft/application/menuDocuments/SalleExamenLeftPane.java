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


import dribblesoft.DataRepresntation.DataModel.SalleExamen;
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
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.scene.text.TextFlow;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public class SalleExamenLeftPane
extends VBox {
    private TreeView<SalleExamen> arbre;
    private TreeItem<SalleExamen> rootItem;
    private TextFlow textFlow;
    private final Consumer<SalleExamen> onSalleSelected;
    private final String instructionText;

    public SalleExamenLeftPane(String instructionText, Consumer<SalleExamen> onSalleSelected) {
        this.instructionText = instructionText;
        this.onSalleSelected = onSalleSelected;
        this.setBackground(new Background(new BackgroundFill[]{Backgrounds.get(2)}));
        this.setPadding(new Insets(20.0));
        this.setSpacing(20.0);
        this.createTextFlow();
        this.createTree();
        this.populateSalles();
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
        this.arbre.setCellFactory(tree -> new TreeCell<SalleExamen>(){

            protected void updateItem(SalleExamen item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    this.setText(null);
                } else {
                    String label = item.getNom();
                    if (item.getAbrege() != null) {
                        label = String.valueOf(label) + " (" + item.getAbrege() + ")";
                    }
                    this.setText(label);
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
                this.onSalleSelected.accept(newItem.getValue());
            }
        });
    }

    private void populateSalles() {
        try {
            List<SalleExamen> salles = FlyWeight.getFlyWeight(12).getValues().stream().map(s -> (SalleExamen)s).sorted(Comparator.comparing(SalleExamen::getNom, SalleExamenLeftPane::compareAlphanumerically)).toList();
            for (SalleExamen salle : salles) {
                TreeItem<SalleExamen> item = new TreeItem<>(salle);
                this.rootItem.getChildren().add(item);
            }
            if (!this.rootItem.getChildren().isEmpty()) {
                TreeItem<SalleExamen> first = this.rootItem.getChildren().get(0);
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

    private static int compareAlphanumerically(String s1, String s2) {
        int i = 0;
        int j = 0;
        while (i < s1.length() && j < s2.length()) {
            char c1 = s1.charAt(i);
            char c2 = s2.charAt(j);
            if (Character.isDigit(c1) && Character.isDigit(c2)) {
                int startI = i;
                while (i < s1.length() && Character.isDigit(s1.charAt(i))) {
                    ++i;
                }
                int num1 = Integer.parseInt(s1.substring(startI, i));
                int startJ = j;
                while (j < s2.length() && Character.isDigit(s2.charAt(j))) {
                    ++j;
                }
                int num2 = Integer.parseInt(s2.substring(startJ, j));
                if (num1 == num2) continue;
                return Integer.compare(num1, num2);
            }
            if (c1 != c2) {
                return Character.compare(Character.toLowerCase(c1), Character.toLowerCase(c2));
            }
            ++i;
            ++j;
        }
        return Integer.compare(s1.length(), s2.length());
    }
}
