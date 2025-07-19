/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.scene.control.Label
 */
package dribblesoft.application.myControls;

import dribblesoft.application.utilities.Fonts;
import javafx.scene.control.Label;

public class WarningLabel
extends Label {
    private final String text1;
    private final String text2;

    public WarningLabel(String text1) {
        super(text1);
        this.text1 = text1;
        this.text2 = "";
        this.setFont(Fonts.getFont(5));
        this.style();
    }

    public WarningLabel(String text1, String text2) {
        super(text1);
        this.text1 = text1;
        this.text2 = text2;
        this.style();
    }

    private void style() {
        this.setStyle("-fx-text-fill : rgb(255, 0, 0)");
    }

    public void setText1() {
        this.setText(this.text1);
    }

    public void setText2() {
        this.setText(this.text2);
    }
}
