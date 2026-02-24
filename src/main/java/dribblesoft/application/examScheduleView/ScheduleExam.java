/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.geometry.Pos
 *  javafx.scene.layout.TilePane
 */
package dribblesoft.application.examScheduleView;


import dribblesoft.DataRepresntation.horaireExamen.DayEx;
import dribblesoft.DataRepresntation.horaireExamen.HEComponent;
import dribblesoft.DataRepresntation.horaireExamen.HoraireExamen;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import javafx.geometry.Pos;
import javafx.scene.layout.TilePane;

import java.time.LocalDate;
import java.util.List;
import java.util.TreeMap;

public class ScheduleExam
extends TilePane {
    private final TreeMap<LocalDate, ExScColumn> data;
    private final HoraireExamen horaire;
    private final int type;

    public ScheduleExam(HoraireExamen horaire) {
        this.horaire = horaire;
        this.type = horaire.getType();
        this.data = new TreeMap<>();
        this.setPrefColumns(6);
        this.setPrefRows(2);
        this.setHgap(0.0);
        this.setVgap(3.0);
        this.setAlignment(Pos.CENTER);
        this.createView();
    }

    private void createView() {
        try {
            this.horaire.select();
        }
        catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
        }
        catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }
        for (List<HEComponent> comp : this.horaire.getKernel().getChildren().values()) {
            DayEx day = (DayEx) comp.get(0);

            boolean isEmpty = true;
            for(int i = 1; i <= horaire.getStruct().getNbrExParJour(); i++){
                if(!day.getChildren().get(i).isEmpty())
                    isEmpty = false;
            }

            if(isEmpty) {
                continue; // Skip empty days
            }

            ExScColumn column = null;
            if (!day.isBlocus()) {
                column = new ExScColumn(day, this.type);
                column.populate();
            } else {
                column = new BlocusColumn(day);
            }
            this.data.put(day.getDate(), column);
            this.getChildren().add(column);
        }
    }

    public HoraireExamen getHoraire() {
        return this.horaire;
    }
}
