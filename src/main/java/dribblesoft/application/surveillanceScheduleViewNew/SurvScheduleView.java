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
package dribblesoft.application.surveillanceScheduleViewNew;


import dribblesoft.application.printing.HororaPrintable;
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

public class SurvScheduleView
extends VBox
implements HororaPrintable {
    private final double dpi = Screen.getPrimary().getDpi();

    public SurvScheduleView(int session) {
        this.setPadding(new Insets(30.0));
        this.setSpacing(15.0);
        this.setAlignment(Pos.CENTER);
        this.setBackground(new Background(new BackgroundFill(Color.WHITE, new CornerRadii(0), new Insets(0))));
        SurvScheduleHeader header = new SurvScheduleHeader(session);
        Separator separator = new Separator(Orientation.HORIZONTAL);
        separator.setPadding(new Insets(0.0, 80.0, 0.0, 80.0));
        SurvScheduleTable scheduleTable = new SurvScheduleTable(session);
        this.getChildren().addAll(header, separator, scheduleTable);
    }

    @Override
    public List<Node> getPages() {
        ArrayList<Node> pages = new ArrayList<Node>();
        pages.add((Node)this);
        return pages;
    }

    @Override
    public Paper getPreferredPaperFormat() {
        double widthMM = this.getWidth() / this.dpi * 25.4;
        double heightMM = this.getHeight() / this.dpi * 25.4;
        if (widthMM <= 148.0 && heightMM <= 210.0) {
            return Paper.A5;
        }
        if (widthMM <= 210.0 && heightMM <= 148.0) {
            return Paper.A5;
        }
        if (widthMM <= 210.0 && heightMM <= 297.0) {
            return Paper.A4;
        }
        if (widthMM <= 297.0 && heightMM <= 210.0) {
            return Paper.A4;
        }
        if (widthMM <= 297.0 && heightMM <= 420.0) {
            return Paper.A3;
        }
        if (widthMM <= 420.0 && heightMM <= 297.0) {
            return Paper.A3;
        }
        return Paper.A3;
    }

    @Override
    public PageOrientation getPreferredPageOrientation() {
        double heightMM;
        double widthMM = this.getWidth() / this.dpi * 25.4;
        if (widthMM <= (heightMM = this.getHeight() / this.dpi * 25.4)) {
            return PageOrientation.PORTRAIT;
        }
        return PageOrientation.LANDSCAPE;
    }
}
