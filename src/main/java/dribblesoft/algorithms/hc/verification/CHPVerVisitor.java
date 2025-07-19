/*
 * Decompiled with CFR 0.152.
 */
package dribblesoft.algorithms.hc.verification;

import dribblesoft.DataRepresntation.Horaire_Cours.ComponentVisitor;
import dribblesoft.DataRepresntation.Horaire_Cours.Day;
import dribblesoft.DataRepresntation.Horaire_Cours.Hour;
import dribblesoft.DataRepresntation.Horaire_Cours.Week;

public class CHPVerVisitor
implements ComponentVisitor {
    private int nbrHDispo = 0;

    @Override
    public void visit(Week week) {
        for (Day day : week.getChildren()) {
            day.acceptVisit(this);
        }
    }

    @Override
    public void visit(Day day) {
        if (day.isDisponible()) {
            for (Hour hour : day.getChildren()) {
                hour.acceptVisit(this);
            }
        }
    }

    @Override
    public void visit(Hour hour) {
        if (hour.isDisponible()) {
            ++this.nbrHDispo;
        }
    }

    public int getNbrHDispo() {
        return this.nbrHDispo;
    }
}
