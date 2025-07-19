/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.geometry.Insets
 *  javafx.geometry.Pos
 *  javafx.scene.Node
 *  javafx.scene.layout.Background
 *  javafx.scene.layout.BackgroundFill
 *  javafx.scene.layout.CornerRadii
 *  javafx.scene.layout.Pane
 *  javafx.scene.layout.VBox
 *  javafx.scene.paint.Color
 *  javafx.scene.paint.Paint
 *  javafx.scene.shape.Rectangle
 *  javafx.stage.Screen
 */
package dribblesoft.application.scheduleView;

import dribblesoft.application.utilities.Borders;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Screen;

public class EmptyCell
extends Pane {
    private final Rectangle shape;
    private final VBox container;
    private double height;
    private double width;

    public EmptyCell() {
        this.computeSizes();
        this.shape = new Rectangle(this.width, this.height);
        this.container = new VBox();
        this.container.setPrefSize(this.width, this.height);
        this.container.setMaxSize(this.width, this.height);
        this.container.setMinSize(this.width, this.height);
        this.paint();
        this.getChildren().addAll(this.shape, this.container);
    }

    private void computeSizes() {
        double dpi = Screen.getPrimary().getDpi();
        this.width = 27/25.4*dpi;
        this.height = 1/25.4*dpi;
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
        this.container.setBackground(fill);
        this.shape.setFill(Color.TRANSPARENT);
        this.shape.setStroke(null);
        this.container.setBorder(null);
        this.container.setAlignment(Pos.CENTER);
    }

    public static EmptyCell getLeft() {
        EmptyCell retour = new EmptyCell();
        retour.setBorder(Borders.BOTTOM_LEFT_BORDER);
        return retour;
    }

    public static EmptyCell getRight() {
        EmptyCell retour = new EmptyCell();
        retour.setBorder(Borders.BOTTOM_RIGHT_BORDER);
        return retour;
    }

    public static EmptyCell getCenter() {
        EmptyCell retour = new EmptyCell();
        retour.setBorder(Borders.BOTTOM_BORDER);
        return retour;
    }
}
