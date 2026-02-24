/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.scene.Node
 *  javafx.scene.layout.VBox
 */
package dribblesoft.application.examScheduleView;


import dribblesoft.DataRepresntation.DataModel.HoraireExamenData;
import dribblesoft.DataRepresntation.horaireExamen.CellEx;
import dribblesoft.DataRepresntation.horaireExamen.DayEx;
import dribblesoft.DataRepresntation.horaireExamen.HEComponent;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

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
                ArrayList<List<HEComponent>> list = new ArrayList<>(this.day.getChildren().values());

                List<HoraireExamenData> data1 = new ArrayList<>();
                List<HoraireExamenData> data2 = new ArrayList<>();

                for (HEComponent comp : list.get(0)) {
                    CellEx first = (CellEx) comp;
                    data1.add(first.toHorExData());
                }

                for (HEComponent comp : list.get(1)) {
                    CellEx last = (CellEx) comp;
                    data2.add(last.toHorExData());
                }

                this.cell1.populate(data1);
                this.cell2.populate(data2);
            } else if (this.day.getChildren().size() == 1) {
                ArrayList<List<HEComponent>> list = new ArrayList<>(this.day.getChildren().values());

                List<HoraireExamenData> data = new ArrayList<>();

                for (HEComponent comp : list.get(0)) {
                    CellEx cell = (CellEx) comp;
                    data.add(cell.toHorExData());
                }

                this.cell1.populate(data);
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
