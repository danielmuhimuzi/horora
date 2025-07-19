/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.geometry.Insets
 *  javafx.scene.layout.Border
 *  javafx.scene.layout.BorderStroke
 *  javafx.scene.layout.BorderStrokeStyle
 *  javafx.scene.layout.BorderWidths
 *  javafx.scene.layout.CornerRadii
 *  javafx.scene.paint.Color
 *  javafx.scene.paint.Paint
 */
package dribblesoft.application.utilities;

import javafx.geometry.Insets;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;

public class Borders {
    public static final Border TOP_BORDER = new Border(new BorderStroke[]{new BorderStroke((Paint)Color.BLACK, BorderStrokeStyle.SOLID, new CornerRadii(0.0), new BorderWidths(1.0, 0.0, 0.0, 0.0), new Insets(0.0))});
    public static final Border RIGHT_BORDER = new Border(new BorderStroke[]{new BorderStroke((Paint)Color.BLACK, BorderStrokeStyle.SOLID, new CornerRadii(0.0), new BorderWidths(0.0, 1.0, 0.0, 0.0), new Insets(0.0))});
    public static final Border BOTTOM_BORDER = new Border(new BorderStroke[]{new BorderStroke((Paint)Color.BLACK, BorderStrokeStyle.SOLID, new CornerRadii(0.0), new BorderWidths(0.0, 0.0, 1.0, 0.0), new Insets(1.0))});
    public static final Border LEFT_BORDER = new Border(new BorderStroke[]{new BorderStroke((Paint)Color.BLACK, BorderStrokeStyle.SOLID, new CornerRadii(0.0), new BorderWidths(0.0, 0.0, 0.0, 1.0), new Insets(0.0))});
    public static final Border TOP_BOTTOM_BORDER = new Border(new BorderStroke[]{new BorderStroke((Paint)Color.BLACK, BorderStrokeStyle.SOLID, new CornerRadii(0.0), new BorderWidths(1.0, 0.0, 1.0, 0.0), new Insets(0.0))});
    public static final Border RIGHT_LEFT_BORDER = new Border(new BorderStroke[]{new BorderStroke((Paint)Color.BLACK, BorderStrokeStyle.SOLID, new CornerRadii(0.0), new BorderWidths(0.0, 1.0, 0.0, 1.0), new Insets(0.0))});
    public static final Border BOTTOM_LEFT_BORDER = new Border(new BorderStroke[]{new BorderStroke((Paint)Color.BLACK, BorderStrokeStyle.SOLID, new CornerRadii(0.0), new BorderWidths(0.0, 0.0, 1.0, 2.0), new Insets(0.0))});
    public static final Border BOTTOM_RIGHT_BORDER = new Border(new BorderStroke[]{new BorderStroke((Paint)Color.BLACK, BorderStrokeStyle.SOLID, new CornerRadii(0.0), new BorderWidths(0.0, 1.0, 1.0, 0.0), new Insets(0.0))});
    public static final Border BOTTOM_RIGHT_LEFT_BORDER = new Border(new BorderStroke[]{new BorderStroke((Paint)Color.BLACK, BorderStrokeStyle.SOLID, new CornerRadii(0.0), new BorderWidths(0.0, 1.0, 1.0, 1.0), new Insets(0.0))});
    public static final Border FULL_BORDER = new Border(new BorderStroke[]{new BorderStroke((Paint)Color.BLACK, BorderStrokeStyle.SOLID, new CornerRadii(0.0), new BorderWidths(1.0, 1.0, 1.0, 1.0), new Insets(0.0))});
    public static final Border LAST_COLUMN_BORDER = new Border(new BorderStroke[]{new BorderStroke((Paint)Color.BLACK, BorderStrokeStyle.SOLID, new CornerRadii(0.0), new BorderWidths(0.0, 2.0, 1.0, 1.0), new Insets(0.0, -1.0, 0.0, 0.0))});
    public static final Border LAST_COLUMN_FULL_BORDER = new Border(new BorderStroke[]{new BorderStroke((Paint)Color.BLACK, BorderStrokeStyle.SOLID, new CornerRadii(0.0), new BorderWidths(1.0, 2.0, 1.0, 1.0), new Insets(0.0, -1.0, 0.0, 0.0))});
}
