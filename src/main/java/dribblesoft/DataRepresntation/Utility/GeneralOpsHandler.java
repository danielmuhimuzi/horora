/*
 * Decompiled with CFR 0.152.
 */
package dribblesoft.DataRepresntation.Utility;

import java.util.ArrayList;

public class GeneralOpsHandler
implements GeneralOps {
    private final ArrayList<GeneralOps> saveList = new ArrayList<>();
    private final ArrayList<GeneralOps> updateList = new ArrayList<>();
    private final ArrayList<GeneralOps> deleteList = new ArrayList<>();

    public void addToSave(GeneralOps x) {
        this.saveList.add(x);
    }

    public void addToUpdate(GeneralOps x) {
        this.updateList.add(x);
    }

    public void addToDelete(GeneralOps x) {
        this.deleteList.add(x);
    }

    @Override
    public void save() {
        for (GeneralOps x : this.saveList) {
            x.save();
        }
    }

    @Override
    public void update() {
        for (GeneralOps x : this.saveList) {
            x.update();
        }
    }

    @Override
    public void delete() {
        for (GeneralOps x : this.saveList) {
            x.delete();
        }
    }
}
