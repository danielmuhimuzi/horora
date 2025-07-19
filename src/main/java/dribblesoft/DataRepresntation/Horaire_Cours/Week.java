/*
 * Decompiled with CFR 0.152.
 */
package dribblesoft.DataRepresntation.Horaire_Cours;

import java.util.LinkedList;

public class Week
        extends HComponent {
    private final LinkedList<Day> children = new LinkedList<>();
    private int nbrJours;

    public Week() {
    }

    public Week(int nbrJours) {
        this.nbrJours = nbrJours;
    }

    @Override
    public void acceptVisit(ComponentVisitor visitor) {
        visitor.visit(this);
    }

    public LinkedList<Day> getChildren() {
        return this.children;
    }

    public int getNbrJours() {
        return this.nbrJours;
    }

    public void setNbrJours(int nbrJours) {
        this.nbrJours = nbrJours;
    }

    public void addDay(Day day) {
        int indice = this.children.size();
        day.setIndice(indice);
        day.setParent(this);
        this.children.add(day);
    }

    public Day getDay(int indice) {
        return this.children.get(indice);
    }
}