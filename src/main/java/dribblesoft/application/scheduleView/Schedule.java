package dribblesoft.application.scheduleView;

import dribblesoft.DataRepresntation.Horaire_Cours.*;
import dribblesoft.application.utilities.Borders;
import javafx.geometry.Insets;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.Screen;

import java.util.HashMap;

public class Schedule extends Pane implements ComponentVisitor {
    private double columnWidgth;

    StructHoraireCours struct;

    private ScheduleColumn heure;
    private ScheduleColumn lundi;
    private ScheduleColumn mardi;
    private ScheduleColumn mercredi;
    private ScheduleColumn jeudi;
    private ScheduleColumn vendredi;
    private ScheduleColumn samedi;

    private final int nbrH;
    private final int nbrHAvp;
    private final int nbrHApp;
    private final int nbrHSupp;

    private int type;
    private int jour;
    private int indice;

    private final boolean sd;

    private final HashMap<Integer, ScheduleColumn> week;

    public Schedule(StructHoraireCours struct) {
        this.struct = struct;
        this.nbrHAvp = struct.getNbrHAvp().getValeur();
        this.nbrHApp = struct.getNbrHApp().getValeur();
        this.nbrHSupp = struct.getNbrHSupp().getValeur();
        this.nbrH = this.nbrHAvp + this.nbrHApp + this.nbrHSupp;

        this.sd = struct.isSamediDisponible();
        this.week = new HashMap<>();

        this.computeSizes();
        this.createHeureColumn();
        this.createLundiColumn();
        this.createMardiColumn();
        this.createMercrediColumn();
        this.createJeudiColumn();
        this.createVendrediColumn();

        if (this.sd)
            this.createSamediColumn();

        this.layoutColumns();
    }

    private void computeSizes() {
        double dpi = Screen.getPrimary().getDpi();
        this.columnWidgth = 27 / 25.4 * dpi;
        int hTimes = this.nbrH + 1;
        if (this.nbrHSupp > 0)
            hTimes++;

        double height;
        double width;
        if (this.sd) {
            width = this.columnWidgth * 7 + 40;
            height = 12 / 25.4 * dpi * hTimes + 10 / 25.4 * dpi + 50;
        } else {
            width = this.columnWidgth * 6 + 40;
            height = 12 / 25.4 * dpi * hTimes + 10 / 25.4 * dpi + 50;
        }

        this.setPrefHeight(height);
        this.setPrefWidth(width);
        this.setMaxHeight(height);
        this.setMinHeight(height);
        this.setMaxWidth(width);
        this.setMinWidth(width);

        this.setBackground(new Background(new BackgroundFill(Color.WHITE, new CornerRadii(5), new Insets(0))));
    }

    private void createHeureColumn() {
        this.heure = new ScheduleColumn(HeadCell.getHeureHeader());

        for (int i = 1; i <= this.nbrH; i++) {
            HourCell cell = new HourCell(i);
            cell.setBorder(Borders.BOTTOM_RIGHT_LEFT_BORDER);
            if (i == this.nbrHAvp + 1 || i == this.nbrHAvp + this.nbrHApp + 1) {
                this.heure.addCell(new EmptyCell());
                cell.setBorder(Borders.FULL_BORDER);
            }

            if (i > this.struct.getLundi().getValeur()) {
                if (i == this.nbrHAvp + 1 || i == this.nbrHAvp + this.nbrHApp + 1)
                    cell.setBorder(Borders.LAST_COLUMN_FULL_BORDER);
                else
                    cell.setBorder(Borders.LAST_COLUMN_BORDER);
            }

            this.heure.addCell(cell);
        }
    }

    private void createDayColumn(HeadCell header, int day, int nextDayHours, int maxHour, java.util.function.IntFunction<ScheduleColumn> columnSetter) {
        ScheduleColumn column = new ScheduleColumn(header);
        for (int i = 1; i <= maxHour; i++) {
            ScheduleCell cell = new ScheduleCell();
            cell.setBorder(Borders.BOTTOM_RIGHT_LEFT_BORDER);
            if (i == this.nbrHAvp + 1 || i == this.nbrHAvp + this.nbrHApp + 1) {
                column.addCell(new EmptyCell());
                cell.setBorder(Borders.FULL_BORDER);
            }
            if (i > nextDayHours) {
                if (i == this.nbrHAvp + 1 || i == this.nbrHAvp + this.nbrHApp + 1)
                    cell.setBorder(Borders.LAST_COLUMN_FULL_BORDER);
                else
                    cell.setBorder(Borders.LAST_COLUMN_BORDER);
            }
            cell.setJour(day);
            column.addCell(cell);
        }
        column.setJour(day);
        this.week.put(day, column);
        columnSetter.apply(day);
    }

    private void createLundiColumn() {
        this.lundi = new ScheduleColumn(HeadCell.getLundiHeader());
        createDayColumn(HeadCell.getLundiHeader(), 1, this.struct.getMardi().getValeur(), this.struct.getLundi().getValeur(), d -> {
            this.lundi = this.week.get(d);
            return null;
        });
    }

    private void createMardiColumn() {
        createDayColumn(HeadCell.getMardiHeader(), 2, this.struct.getMercredi().getValeur(), this.struct.getMardi().getValeur(), d -> {
            this.mardi = this.week.get(d);
            return null;
        });
    }

    private void createMercrediColumn() {
        createDayColumn(HeadCell.getMercrediHeader(), 3, this.struct.getJeudi().getValeur(), this.struct.getMercredi().getValeur(), d -> {
            this.mercredi = this.week.get(d);
            return null;
        });
    }

    private void createJeudiColumn() {
        createDayColumn(HeadCell.getJeudiHeader(), 4, this.struct.getVendredi().getValeur(), this.struct.getJeudi().getValeur(), d -> {
            this.jeudi = this.week.get(d);
            return null;
        });
    }

    private void createVendrediColumn() {
        createDayColumn(HeadCell.getVendrediHeader(), 5, this.struct.getSamedi().getValeur(), this.struct.getJeudi().getValeur(), d -> {
            this.vendredi = this.week.get(d);
            return null;
        });
    }

    private void createSamediColumn() {
        ScheduleColumn column = new ScheduleColumn(HeadCell.getSamediHeader());
        for (int i = 1; i <= this.struct.getSamedi().getValeur(); i++) {
            ScheduleCell cell = new ScheduleCell();
            cell.setBorder(Borders.LAST_COLUMN_BORDER);
            if (i == this.nbrHAvp + 1 || i == this.nbrHAvp + this.nbrHApp + 1) {
                column.addCell(new EmptyCell());
                cell.setBorder(Borders.LAST_COLUMN_FULL_BORDER);
            }
            cell.setJour(6);
            column.addCell(cell);
        }
        column.setJour(6);
        this.week.put(6, column);
        this.samedi = column;
    }

    private void layoutColumns() {
        this.getChildren().addAll(this.heure, this.lundi, this.mardi, this.mercredi, this.jeudi, this.vendredi);
        if (this.sd)
            this.getChildren().add(this.samedi);

        this.heure.setTranslateX(30);
        this.heure.setTranslateY(20);
        this.lundi.layoutXProperty().bind(this.heure.layoutXProperty().add(this.columnWidgth).add(-2));
        this.lundi.setTranslateX(20);
        this.lundi.layoutYProperty().bind(heure.layoutYProperty().add(20));
        this.mardi.layoutXProperty().bind(this.lundi.layoutXProperty().add(this.columnWidgth).add(-2));
        this.mardi.setTranslateX(20);
        this.mardi.layoutYProperty().bind(heure.layoutYProperty().add(20));
        this.mercredi.layoutXProperty().bind(this.mardi.layoutXProperty().add(this.columnWidgth).add(-2));
        this.mercredi.setTranslateX(20);
        this.mercredi.layoutYProperty().bind(heure.layoutYProperty().add(20));
        this.jeudi.layoutXProperty().bind(this.mercredi.layoutXProperty().add(this.columnWidgth).add(-2));
        this.jeudi.setTranslateX(20);
        this.jeudi.layoutYProperty().bind(heure.layoutYProperty().add(20));
        this.vendredi.layoutXProperty().bind(this.jeudi.layoutXProperty().add(this.columnWidgth).add(-2));
        this.vendredi.setTranslateX(20);
        this.vendredi.layoutYProperty().bind(heure.layoutYProperty().add(20));

        if (this.sd) {
            this.samedi.layoutXProperty().bind(this.vendredi.layoutXProperty().add(this.columnWidgth).add(-2));
            this.samedi.setTranslateX(20);
            this.samedi.layoutYProperty().bind(this.heure.layoutYProperty().add(20));
        }
    }

    private void populate(HCours cours, int jour, int indice) {
        ScheduleCell cell = this.week.get(jour).getCell(indice);
        cell.populate(cours, this.type);
    }

    public void populate(HoraireCours horaire) {
        if (horaire != null) {
            this.type = horaire.getType();
            this.visit(horaire.getKernel());
        }
    }

    @Override
    public void visit(Week week) {
        this.jour = 0;

        if(week != null)
        for (Day day : week.getChildren()) {
            this.jour++;
            this.visit(day);
        }
    }

    @Override
    public void visit(Day day) {
        this.indice = 0;
        for (Hour hour : day.getChildren()) {
            this.indice++;
            this.visit(hour);
        }
    }

    @Override
    public void visit(Hour hour) {
        this.populate(hour.getCours(), jour, indice);
    }

    public void enableSelection() {
        for (ScheduleColumn col : this.week.values())
            col.enableSelection();
    }

    public HashMap<Integer, ScheduleColumn> getWeek() {
        return this.week;
    }
}