package dribblesoft.application.utilities;

import javafx.geometry.Insets;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;

public class Backgrounds {
    private static BackgroundFill fond;
    private static BackgroundFill containeur;
    private static BackgroundFill titleBar;
    private static BackgroundFill focus;
    private static BackgroundFill hovers;
    private static BackgroundFill nodes;
    private static BackgroundFill stageBorder;
    private static BackgroundFill warningsMinor;
    private static BackgroundFill warningsMajor;

    public static final int FOND = 1;
    public static final int CONTAINEUR = 2;
    public static final int TITLE_BAR = 3;
    public static final int FOCUS = 4;
    public static final int HOVERS = 5;
    public static final int NODES = 6;
    public static final int STAGE_BORDER = 7;
    public static final int WARNINGS_MINOR = 8;
    public static final int WARNINGS_MAJOR = 9;

    public static BackgroundFill get(int arg) {
        return switch (arg) {
            case FOND -> {
                if (fond == null) {
                    fond = new BackgroundFill(Color.rgb(246, 253, 254), new CornerRadii(5.0), new Insets(0.0));
                }
                yield fond;
            }
            case CONTAINEUR -> {
                if (containeur == null) {
                    Stop[] stops = new Stop[]{
                            new Stop(0.0, Color.rgb(180, 180, 180, 1.0)),
                            new Stop(1.0, Color.rgb(150, 150, 150, 1.0))
                    };
                    LinearGradient gradient = new LinearGradient(0.0, 0.0, 1.0, 0.0, true, CycleMethod.REFLECT, stops);
                    containeur = new BackgroundFill(gradient, new CornerRadii(0.0), new Insets(0.0));
                }
                yield containeur;
            }
            case TITLE_BAR -> {
                if (titleBar == null) {
                    titleBar = new BackgroundFill(Color.rgb(246, 253, 254), new CornerRadii(0.0), new Insets(0.0));
                }
                yield titleBar;
            }
            case FOCUS -> {
                if (focus == null) {
                    focus = new BackgroundFill(Color.rgb(0, 88, 250), new CornerRadii(0.0), new Insets(0.0));
                }
                yield focus;
            }
            case HOVERS -> {
                if (hovers == null) {
                    hovers = new BackgroundFill(Color.rgb(99, 203, 255), new CornerRadii(0.0), new Insets(0.0));
                }
                yield hovers;
            }
            case NODES -> {
                if (nodes == null) {
                    nodes = new BackgroundFill(Color.rgb(106, 173, 232), new CornerRadii(0.0), new Insets(0.0));
                }
                yield nodes;
            }
            case STAGE_BORDER -> {
                if (stageBorder == null) {
                    stageBorder = new BackgroundFill(Color.rgb(122, 151, 175), new CornerRadii(0.0), new Insets(0.0));
                }
                yield stageBorder;
            }
            case WARNINGS_MINOR -> {
                if (warningsMinor == null) {
                    warningsMinor = new BackgroundFill(Color.rgb(255, 121, 121), new CornerRadii(0.0), new Insets(0.0));
                }
                yield warningsMinor;
            }
            case WARNINGS_MAJOR -> {
                if (warningsMajor == null) {
                    warningsMajor = new BackgroundFill(Color.rgb(255, 0, 0), new CornerRadii(0.0), new Insets(0.0));
                }
                yield warningsMajor;
            }
            default -> null;
        };
    }
}
