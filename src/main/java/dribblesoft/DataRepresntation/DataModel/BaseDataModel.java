/*
 * Decompiled with CFR 0.152.
 */
package dribblesoft.DataRepresntation.DataModel;


import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.Query;

public abstract class BaseDataModel {
    private int id;
    private final Query query = new Query();

    public BaseDataModel() throws DatabaseAccessException, TriggerException {
        this.buildQuery();
    }

    public BaseDataModel(int id) throws DatabaseAccessException, TriggerException {
        this();
        this.setId(id);
        this.buildQuery();
    }

    public int getId() {
        return this.id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Query getQuery() {
        return this.query;
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }
        BaseDataModel comp = (BaseDataModel)o;
        return this.id == comp.id;
    }

    public int hashCode() {
        return Integer.hashCode(this.id);
    }

    public abstract void insert() throws DatabaseAccessException, TriggerException;

    public abstract void update() throws DatabaseAccessException, TriggerException;

    public abstract void select() throws DatabaseAccessException, TriggerException;

    public abstract void delete() throws DatabaseAccessException, TriggerException;

    public abstract void buildQuery();
}
