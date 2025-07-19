/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.scene.text.Font
 *  javafx.scene.text.FontPosture
 *  javafx.scene.text.FontWeight
 */
package dribblesoft.application.utilities;

import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;

public class Fonts {
    private static Font mainTitle;
    private static Font subtitle;
    private static Font plainText;
    private static Font labels;
    private static Font controls;
    private static Font entete;
    public static final int MAIN_TITLE = 1;
    public static final int SUBTITLE = 2;
    public static final int PLAIN_TEXT = 3;
    public static final int LABELS = 4;
    public static final int CONTROLS = 5;
    public static final int ENTETE = 6;

    public static Font getFont(int arg) {
        return switch (arg) {
            case 1 -> {
                if (mainTitle == null) {
                    mainTitle = Font.font((String) "Arial", (FontWeight) FontWeight.BOLD, (double) 24.0);
                }
                yield mainTitle;
            }
            case 2 -> {
                if (subtitle == null) {
                    subtitle = Font.font((String) "Arial", (FontWeight) FontWeight.BOLD, (double) 20.0);
                }
                yield subtitle;
            }
            case 3 -> {
                if (plainText == null) {
                    plainText = Font.font((String) "Arial", (double) 16.0);
                }
                yield plainText;
            }
            case 4 -> {
                if (labels == null) {
                    labels = Font.font((String) "Arial", (FontWeight) FontWeight.BOLD, (double) 16.0);
                }
                yield labels;
            }
            case 5 -> {
                if (controls == null) {
                    controls = Font.font((String) "Arial", (FontWeight) FontWeight.BOLD, (double) 12.0);
                }
                yield controls;
            }
            case 6 -> {
                if (entete == null) {
                    entete = Font.font((String) "Arial", (FontWeight) FontWeight.NORMAL, (FontPosture) FontPosture.ITALIC, (double) 20.0);
                }
                yield entete;
            }
            default -> null;
        };
    }
}
