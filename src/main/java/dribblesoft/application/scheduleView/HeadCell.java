/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.beans.property.ReadOnlyBooleanProperty
 *  javafx.beans.property.ReadOnlyBooleanWrapper
 *  javafx.event.EventHandler
 *  javafx.geometry.Insets
 *  javafx.scene.control.Label
 *  javafx.scene.input.MouseButton
 *  javafx.scene.input.MouseEvent
 *  javafx.scene.layout.Background
 *  javafx.scene.layout.BackgroundFill
 *  javafx.scene.layout.Border
 *  javafx.scene.layout.BorderStroke
 *  javafx.scene.layout.BorderStrokeStyle
 *  javafx.scene.layout.BorderWidths
 *  javafx.scene.layout.CornerRadii
 *  javafx.scene.layout.Pane
 *  javafx.scene.layout.StackPane
 *  javafx.scene.paint.Color
 *  javafx.scene.paint.Paint
 *  javafx.scene.shape.Rectangle
 *  javafx.stage.Screen
 */
package dribblesoft.application.scheduleView;

import dribblesoft.application.utilities.Backgrounds;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Screen;

public class HeadCell
extends Pane {
    private final Rectangle shape;
    private StackPane container;
    private Background fill;
    private double height;
    private double width;
    private final ReadOnlyBooleanWrapper selected = new ReadOnlyBooleanWrapper(false);

    private HeadCell(String header) {
        this.computeSizes();
        this.shape = new Rectangle(this.width, this.height);
        this.paint();
        this.populate(header);
        this.getChildren().add(this.container);
    }

    private void computeSizes() {
        double dpi = Screen.getPrimary().getDpi();
        this.width = 27/25.4*dpi - 1;
        this.height = 10/25.4*dpi;
        this.setPrefHeight(this.height);
        this.setPrefWidth(this.width);
        this.setMaxHeight(Double.NEGATIVE_INFINITY);
        this.setMinHeight(Double.NEGATIVE_INFINITY);
        this.setMaxWidth(Double.NEGATIVE_INFINITY);
        this.setMinWidth(Double.NEGATIVE_INFINITY);
    }

    private void paint() {
        this.fill = new Background(new BackgroundFill[]{new BackgroundFill(Color.WHITE, new CornerRadii(0.0), new Insets(0.0))});
        this.setBackground(this.fill);
        this.shape.setFill(Color.TRANSPARENT);
        BorderStroke stroke = new BorderStroke(Color.BLACK, BorderStrokeStyle.SOLID, new CornerRadii(0.0), new BorderWidths(2.0), new Insets(0.0));
        Border border = new Border(new BorderStroke[]{stroke});
        this.setBorder(border);
        this.shape.setStroke(null);
        this.container = new StackPane();
        this.container.setBorder(null);
        this.container.getChildren().add(shape);
        this.container.setPrefSize(this.width, this.height);
        this.container.setMaxSize(this.width, this.height);
        this.container.setMinSize(this.width, this.height);
    }

    private void populate(String header) {
        Label lHeader = new Label(header);
        this.container.getChildren().add(lHeader);
    }

    public static HeadCell getHeureHeader() {
        return new HeadCell("HEURE");
    }

    public static HeadCell getLundiHeader() {
        return new HeadCell("LUNDI");
    }

    public static HeadCell getMardiHeader() {
        return new HeadCell("MARDI");
    }

    public static HeadCell getMercrediHeader() {
        return new HeadCell("MERCREDI");
    }

    public static HeadCell getJeudiHeader() {
        return new HeadCell("JEUDI");
    }

    public static HeadCell getVendrediHeader() {
        return new HeadCell("VENDREDI");
    }

    public static HeadCell getSamediHeader() {
        return new HeadCell("SAMEDI");
    }

    public ReadOnlyBooleanProperty selectedProperty() {
        return this.selected.getReadOnlyProperty();
    }

    public boolean getSelected() {
        return this.selected.get();
    }

    public void setSelected(boolean selected) {
        this.selected.set(selected);
    }

    public void enableSelection() {
        this.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                // TODO Auto-generated method stub
                if(event.getButton() == MouseButton.PRIMARY) {
                    selected.set(!selected.get());
                }
            }
        });

        this.selected.addListener((obs, oldV, newV) -> {
            if(newV) {
                Background bg = new Background(Backgrounds.get(Backgrounds.NODES));
                this.setBackground(bg);
            } else this.setBackground(fill);
        });
    }

}
