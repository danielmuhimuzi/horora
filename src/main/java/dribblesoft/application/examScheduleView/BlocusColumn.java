/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.scene.control.Label
 */
package dribblesoft.application.examScheduleView;

import dribblesoft.DataRepresntation.horaireExamen.DayEx;
import javafx.scene.control.Label;

public class BlocusColumn
extends ExScColumn {
    public BlocusColumn(DayEx day) {
        super(day, 0);
    }

    @Override
    public void setCells() {
        super.setCells();
        this.cell1.getChildren().add(new Label("BLOCUS"));
        if (this.cell2 != null) {
            this.cell2.getChildren().add(new Label("BLOCUS"));
        }
    }
}
