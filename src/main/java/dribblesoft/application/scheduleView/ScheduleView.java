/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.geometry.Insets
 *  javafx.geometry.Orientation
 *  javafx.geometry.Pos
 *  javafx.print.PageOrientation
 *  javafx.print.Paper
 *  javafx.scene.Node
 *  javafx.scene.control.Separator
 *  javafx.scene.layout.Background
 *  javafx.scene.layout.BackgroundFill
 *  javafx.scene.layout.CornerRadii
 *  javafx.scene.layout.VBox
 *  javafx.scene.paint.Color
 *  javafx.scene.paint.Paint
 *  javafx.stage.Screen
 */
package dribblesoft.application.scheduleView;

import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Prof;
import dribblesoft.DataRepresntation.Horaire_Cours.HoraireCours;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.printing.HororaPrintable;
import dribblesoft.flyWeight.FlyWeight;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.print.PageOrientation;
import javafx.print.Paper;
import javafx.scene.Node;
import javafx.scene.control.Separator;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Screen;

import java.util.ArrayList;
import java.util.List;

public class ScheduleView
extends VBox
implements HororaPrintable {
    private final HoraireCours horaire;
    private Schedule schedule;
    private ScheduleHeader header;
    private Separator separator;

    public ScheduleView(HoraireCours horaire) {
        this.horaire = horaire;
        this.ComputeSize();
        this.createHeader();
        this.createSchedule();
        this.createSeparator();
        this.getChildren().addAll(this.header, this.separator, this.schedule);
    }

    private void ComputeSize() {
        double dpi = Screen.getPrimary().getDpi();
        double height = 5.826771653543307 * dpi;
        double width = 8.267716535433072 * dpi;
        this.setPrefHeight(height);
        this.setPrefWidth(width);
        this.setMaxHeight(height);
        this.setMinHeight(height);
        this.setMaxWidth(width);
        this.setMinWidth(width);
        this.setBackground(new Background(new BackgroundFill(Color.WHITE, new CornerRadii(0), new Insets(0))));
        this.setAlignment(Pos.CENTER);
        this.setSpacing(15.0);
    }

    private void createHeader() {
        try {
            if(this.horaire.getType() == HoraireCours.TYPE_CLASSE) {
                Classe classe = (Classe) FlyWeight.getFlyWeight(FlyWeight.CLASSE).get(this.horaire.getId());
                this.header = new ScheduleHeader(classe);
            } else if(this.horaire.getType() == HoraireCours.TYPE_PROF) {
                Prof prof = (Prof)FlyWeight.getFlyWeight(FlyWeight.PROF).get(this.horaire.getId());
                this.header = new ScheduleHeader(prof);
            }
        }catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }


    private void createSchedule() {
        this.schedule = new Schedule(this.horaire.getStruct());
    }

    private void createSeparator() {
        this.separator = new Separator(Orientation.HORIZONTAL);
        this.separator.setPadding(new Insets(0.0, 80.0, 0.0, 80.0));
    }

    public void enableSelection() {
        this.schedule.enableSelection();
    }

    public void populate() {
        this.schedule.populate(this.horaire);
    }

    public Schedule getSchedule() {
        return this.schedule;
    }

    @Override
    public List<Node> getPages() {
        ArrayList<Node> pages = new ArrayList<Node>();
        pages.add(this);
        return pages;
    }

    @Override
    public Paper getPreferredPaperFormat() {
        return Paper.A5;
    }

    @Override
    public PageOrientation getPreferredPageOrientation() {
        return PageOrientation.LANDSCAPE;
    }
}
