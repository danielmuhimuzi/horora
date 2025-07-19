/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.scene.Node
 *  javafx.scene.layout.VBox
 */
package dribblesoft.application.examScheduleView;


import dribblesoft.DataRepresntation.horaireExamen.CellEx;
import dribblesoft.DataRepresntation.horaireExamen.DayEx;
import dribblesoft.DataRepresntation.horaireExamen.HEComponent;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import javafx.scene.layout.VBox;

import java.util.ArrayList;

public class ExScColumn
extends VBox {
    private final ExCellHeader header;
    protected ExScheduleCell cell1;
    protected ExScheduleCell cell2;
    private final DayEx day;
    private final int type;

    public ExScColumn(DayEx day, int type) {
        this.day = day;
        this.type = type;
        this.header = new ExCellHeader(this.day.getDate());
        this.getChildren().add(this.header);
        this.setCells();
    }

    public void populate() {
        try {
            if (this.day.getChildren().size() > 1) {
                ArrayList<HEComponent> list = new ArrayList<HEComponent>(this.day.getChildren().values());
                CellEx first = (CellEx)list.get(0);
                CellEx last = (CellEx)list.get(1);
                this.cell1.populate(first.toHorExData());
                this.cell2.populate(last.toHorExData());
            } else if (this.day.getChildren().size() == 1) {
                ArrayList<HEComponent> list = new ArrayList<HEComponent>(this.day.getChildren().values());
                CellEx first = (CellEx)list.get(0);
                this.cell1.populate(first.toHorExData());
            }
        }
        catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
        }
        catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }
    }

    public void setCells() {
        if (this.day.getChildren().size() > 1) {
            this.cell1 = new ExScheduleCell();
            this.cell1.setType(this.type);
            this.cell2 = new ExScheduleCell();
            this.cell2.setType(this.type);
            this.getChildren().addAll(this.cell1, this.cell2);
        } else if (this.day.getChildren().size() == 1) {
            this.cell1 = new ExScheduleCell();
            this.cell1.setType(this.type);
            this.getChildren().add(this.cell1);
        }
    }

    public ExCellHeader getHeader() {
        return this.header;
    }
}
