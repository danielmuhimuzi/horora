/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.geometry.Insets
 *  javafx.scene.control.Label
 *  javafx.scene.layout.Background
 *  javafx.scene.layout.BackgroundFill
 *  javafx.scene.layout.CornerRadii
 *  javafx.scene.layout.Pane
 *  javafx.scene.layout.StackPane
 *  javafx.scene.paint.Color
 *  javafx.scene.paint.Paint
 *  javafx.scene.shape.Rectangle
 *  javafx.stage.Screen
 */
package dribblesoft.application.scheduleView;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Screen;

public class HourCell
extends Pane {
    private final Rectangle shape;
    private StackPane container;
    private double height;
    private double width;

    public HourCell(int header) {
        this.computeSizes();
        this.shape = new Rectangle(this.width, this.height);
        this.paint();
        this.populate(header);
        this.getChildren().add(this.container);
    }

    private void computeSizes() {
        double dpi = Screen.getPrimary().getDpi();
        this.width = 27/25.4*dpi;
        this.height = 12/25.4*dpi;
        this.setPrefHeight(this.height);
        this.setPrefWidth(this.width);
        this.setMaxHeight(Double.NEGATIVE_INFINITY);
        this.setMinHeight(Double.NEGATIVE_INFINITY);
        this.setMaxWidth(Double.NEGATIVE_INFINITY);
        this.setMinWidth(Double.NEGATIVE_INFINITY);
    }

    private void paint() {
        Background fill = new Background(new BackgroundFill[]{new BackgroundFill(Color.WHITE, new CornerRadii(0.0), new Insets(0.0))});
        this.setBackground(fill);
        this.shape.setFill(Color.TRANSPARENT);
        this.shape.setStroke(null);
        this.container = new StackPane();
        this.container.setBorder(null);
        this.container.getChildren().add(this.shape);
        this.container.setPrefSize(this.width, this.height);
        this.container.setMaxSize(this.width, this.height);
        this.container.setMinSize(this.width, this.height);
    }

    private void populate(int header) {
        String heure = null;
        heure = String.valueOf(header) + "e heure";
        Label lHeader = new Label(heure);
        this.container.getChildren().add(lHeader);
    }
}
