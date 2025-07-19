/*
 * Decompiled with CFR 0.152.
 */
package dribblesoft.DataRepresntation.Horaire_Cours;



public interface ComponentVisitor {
    public void visit(Week week);
    public void visit(Day day);
    public void visit(Hour hour);
}
