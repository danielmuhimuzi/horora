/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.geometry.Insets
 *  javafx.geometry.Pos
 *  javafx.scene.layout.Background
 *  javafx.scene.layout.BackgroundFill
 *  javafx.scene.layout.CornerRadii
 *  javafx.scene.layout.VBox
 *  javafx.scene.paint.Color
 *  javafx.scene.paint.Paint
 */
package dribblesoft.application.menuDocuments;


import dribblesoft.application.scheduleView.ScheduleView;
import dribblesoft.application.utilities.Backgrounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.Background;
import javafx.scene.layout.VBox;

public class HoraireCoursClasseCenter
extends VBox {
    private final ScheduleView scheduleView;

    public HoraireCoursClasseCenter(ScheduleView scheduleView) {
        setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.scheduleView = scheduleView;
        this.setAlignment(Pos.CENTER);
        this.setPadding(new Insets(20.0));
        this.getChildren().add(scheduleView);
    }

    public ScheduleView getScheduleView() {
        return this.scheduleView;
    }
}
