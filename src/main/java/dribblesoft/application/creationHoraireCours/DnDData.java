/*
 * Decompiled with CFR 0.152.
 */
package dribblesoft.application.creationHoraireCours;

import java.io.Serializable;

class DnDData
implements Serializable {
    private final int coursId;

    public DnDData(int coursId) {
        this.coursId = coursId;
    }

    public int getCoursId() {
        return this.coursId;
    }
}
