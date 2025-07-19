/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.event.ActionEvent
 *  javafx.event.EventHandler
 */
package dribblesoft.application.hcStepsNavigationHandler;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public abstract class HCStepsNavigationHandler
implements EventHandler<ActionEvent> {
    private boolean toExecute = true;

    public boolean isToExecute() {
        return this.toExecute;
    }

    public void setToExecute(boolean toExecute) {
        this.toExecute = toExecute;
    }

    public final void handle(ActionEvent event) {
        if (this.toExecute) {
            this.handleAction(event);
        }
    }

    public abstract void handleAction(ActionEvent var1);
}
