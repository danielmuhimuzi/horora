package dribblesoft.flyWeight;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;

public abstract class FlyWeightBase {
    private final HashMap<Integer, BaseDataModel> flyWeightTrack = new HashMap<>();
    private final ArrayList<Integer> keys = new ArrayList<>();

    public FlyWeightBase() throws DatabaseAccessException, TriggerException {
        this.selectKeys();
    }

    public abstract BaseDataModel get(int key) throws DatabaseAccessException, TriggerException;

    public abstract Collection<BaseDataModel> getValues() throws DatabaseAccessException, TriggerException;

    public ArrayList<BaseDataModel> getForEach(Collection<Integer> liste) throws DatabaseAccessException, TriggerException {
        ArrayList<BaseDataModel> returnValue = new ArrayList<>();
        for (int i : liste) {
            returnValue.add(this.get(i));
        }
        return returnValue;
    }

    public HashMap<Integer, BaseDataModel> getTrack() {
        return this.flyWeightTrack;
    }

    public abstract void selectKeys() throws DatabaseAccessException, TriggerException;

    public ArrayList<Integer> getKeys() {
        return this.keys;
    }

    public void refresh() throws DatabaseAccessException, TriggerException {
        this.keys.clear();
        this.flyWeightTrack.clear();
        this.selectKeys();
        this.getValues();
    }
}