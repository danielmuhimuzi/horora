/*
 * Decompiled with CFR 0.152.
 */
package dribblesoft.application.tabulation;

public abstract class TabCellUpdater<T> {
    public void update(TabCell<T> cell, boolean empty) {
        RowValue<T> value = cell.getValue();
        if (value == null || empty) {
            cell.getLabel().setText("");
        }
    }
}
