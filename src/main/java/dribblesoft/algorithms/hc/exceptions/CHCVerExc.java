/*
 * Decompiled with CFR 0.152.
 */
package dribblesoft.algorithms.hc.exceptions;

public class CHCVerExc
extends Exception {
    private final int classe;
    private final int chargeHor;
    private final int nombreHeures;

    public CHCVerExc(int classe, int chargeHor, int nbrHeures) {
        this.classe = classe;
        this.chargeHor = chargeHor;
        this.nombreHeures = nbrHeures;
    }

    public int getClasse() {
        return this.classe;
    }

    public int getChargeHor() {
        return this.chargeHor;
    }

    public int getNombreHeures() {
        return this.nombreHeures;
    }
}
