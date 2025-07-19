/*
 * Decompiled with CFR 0.152.
 */
package dribblesoft.algorithms.hc.verification;

import dribblesoft.DataRepresntation.Horaire_Cours.ComponentVisitor;
import dribblesoft.DataRepresntation.Horaire_Cours.Day;
import dribblesoft.DataRepresntation.Horaire_Cours.Hour;
import dribblesoft.DataRepresntation.Horaire_Cours.Week;

public class CHCVerVisitor
implements ComponentVisitor {
    private int volumeHoraire = 0;

    @Override
    public void visit(Week week) {
        for (Day day : week.getChildren()) {
            this.visit(day);
        }
    }

    @Override
    public void visit(Day day) {
        for (Hour hour : day.getChildren()) {
            this.visit(hour);
        }
    }

    @Override
    public void visit(Hour hour) {
        if (hour.isDisponible()) {
            ++this.volumeHoraire;
        }
    }

    public int getVolumeHoraire() {
        return this.volumeHoraire;
    }
}
