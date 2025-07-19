/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.scene.control.Label
 */
package dribblesoft.application.myControls;


import dribblesoft.application.utilities.Fonts;
import javafx.scene.control.Label;

public class MyLabel
extends Label {
    public MyLabel() {
        this.setFont(Fonts.getFont(Fonts.LABELS));
    }

    public MyLabel(String text) {
        super(text);
        this.setFont(Fonts.getFont(Fonts.LABELS));
    }
}
