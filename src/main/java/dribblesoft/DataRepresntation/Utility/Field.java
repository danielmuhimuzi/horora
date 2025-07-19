/*
 * Decompiled with CFR 0.152.
 */
package dribblesoft.DataRepresntation.Utility;

public class Field<V> {
    private final String attribut;
    private V valeur;
    private boolean updated;

    public Field(String attribut) {
        this.attribut = attribut;
    }

    public Field(String attribut, V valeur) {
        this.attribut = attribut;
        this.setValeur(valeur);
    }

    public String getAttribut() {
        return this.attribut;
    }

    public V getValeur() {
        return this.valeur;
    }

    public void setValeur(V valeur) {
        if (this.valeur == null || !this.valeur.equals(valeur)) {
            this.valeur = valeur;
            this.updated = true;
        }
    }

    public boolean isUpdated() {
        return this.updated;
    }
}
