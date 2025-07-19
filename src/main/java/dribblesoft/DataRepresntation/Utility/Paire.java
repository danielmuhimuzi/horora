/*
 * Decompiled with CFR 0.152.
 */
package dribblesoft.DataRepresntation.Utility;

import java.util.Objects;

public class Paire<U, V> {
    private U first;
    private V last;

    public Paire() {
    }

    public Paire(U first, V last) {
        this.first = first;
        this.last = last;
    }

    public U getFirst() {
        return this.first;
    }

    public void setFirst(U first) {
        this.first = first;
    }

    public V getLast() {
        return this.last;
    }

    public void setLast(V last) {
        this.last = last;
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }
        Paire comp = (Paire)o;
        return Objects.equals(this.first, comp.first) && Objects.equals(this.last, comp.last);
    }

    public int hashCode() {
        return Objects.hash(this.first, this.last);
    }

    public String toString() {
        return "first : " + this.first + ", last : " + this.last;
    }
}
