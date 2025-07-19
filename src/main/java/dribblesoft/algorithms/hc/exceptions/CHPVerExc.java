/*
 * Decompiled with CFR 0.152.
 */
package dribblesoft.algorithms.hc.exceptions;

public class CHPVerExc
extends Exception {
    private final int prof;
    private final int chargeH;
    private final int heuresDispo;

    public CHPVerExc(int prof, int chargeH, int heuresDispo) {
        this.prof = prof;
        this.chargeH = chargeH;
        this.heuresDispo = heuresDispo;
    }

    public int getProf() {
        return this.prof;
    }

    public int getChargeH() {
        return this.chargeH;
    }

    public int getHeuresDispo() {
        return this.heuresDispo;
    }
}
