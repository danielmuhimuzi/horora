/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.scene.control.Button
 *  javafx.scene.control.Tooltip
 *  javafx.util.Duration
 */
package dribblesoft.application.myControls;


import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;
import javafx.util.Duration;

public class InfoButton
extends Button {
    public InfoButton(String title, String content) {
        super("ℹ En savoir plus");
        this.setTooltip(this.createTooltip(title, content));
        this.setFocusTraversable(false);
        this.getStyleClass().add("info-button");
        this.setStyle("-fx-font-size: 16px; -fx-background-color: transparent; -fx-text-fill: #0066cc;");
    }

    private Tooltip createTooltip(String title, String content) {
        Tooltip tooltip = new Tooltip();
        String styledText = String.format("%s\n\n%s", title.toUpperCase(), content);
        tooltip.setText(styledText);
        tooltip.setWrapText(true);
        tooltip.setMaxWidth(350);
        tooltip.setStyle("-fx-font-size: 12px;-fx-background-color: #f0f8ff;-fx-text-fill: #000000;-fx-padding: 10px;-fx-border-color: #b0c4de;-fx-border-radius: 5;-fx-background-radius: 5;");
        tooltip.setShowDelay(Duration.millis(100.0));
        tooltip.setHideDelay(Duration.millis(100.0));
        return tooltip;
    }
}
