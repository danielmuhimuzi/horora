/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.scene.layout.StackPane
 */
package dribblesoft.application.examScheduleView;


import javafx.scene.layout.StackPane;

import java.util.ArrayList;

public class ExSchComponent
extends StackPane {
    private final ArrayList<ExSchComponent> childrenList = new ArrayList();

    public ArrayList<ExSchComponent> getChildrenList() {
        return this.childrenList;
    }
}
