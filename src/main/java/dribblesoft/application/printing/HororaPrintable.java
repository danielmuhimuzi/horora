/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.print.PageOrientation
 *  javafx.print.Paper
 *  javafx.scene.Node
 */
package dribblesoft.application.printing;

import javafx.print.PageOrientation;
import javafx.print.Paper;
import javafx.scene.Node;

import java.util.List;

public interface HororaPrintable {
    public List<Node> getPages();

    public Paper getPreferredPaperFormat();

    public PageOrientation getPreferredPageOrientation();
}
