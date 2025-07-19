/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.scene.control.Label
 */
package dribblesoft.application.examScheduleView;

import javafx.scene.control.Label;

public class ExBlocusCell
extends ExScheduleCell {
    @Override
    public void paint() {
        super.paint();
        Label label = new Label("BLOCUS");
        this.getContainer().getChildren().add(label);
    }
}
