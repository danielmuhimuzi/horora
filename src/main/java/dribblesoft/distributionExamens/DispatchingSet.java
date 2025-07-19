package dribblesoft.distributionExamens;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.horaireExamen.AssignationPlacesClasse;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.flyWeight.FlyWeight;

import java.util.ArrayList;
import java.util.HashMap;

public class DispatchingSet {
    private static final HashMap<Integer, DispatchingSet> instances = new HashMap<>();
    private final int session;
    private final HashMap<Integer, Dispatching> dispatchingMap;
    private final HashMap<Integer, ArrayList<Integer>> classes;

    private DispatchingSet(int session) throws DatabaseAccessException, TriggerException {
        this.session = session;
        this.dispatchingMap = new HashMap<>();
        this.classes = new HashMap<>();

        int fwKey = (session == 1) ? FlyWeight.DISPATCHER_S1 : FlyWeight.DISPATCHER_S2;
        for (BaseDataModel base : FlyWeight.getFlyWeight(fwKey).getValues()) {
            Dispatching dispatching = (Dispatching) base;
            this.dispatchingMap.put(dispatching.getId(), dispatching);
        }

        for (BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.ASS_PLACES_CLASSE).getValues()) {
            AssignationPlacesClasse assClasse = (AssignationPlacesClasse) base;
            this.classes.put(assClasse.getId(), new ArrayList<>(assClasse.getListEleves().keySet()));
        }
    }

    public static DispatchingSet getInstance(int session) throws DatabaseAccessException, TriggerException {
        if (!instances.containsKey(session)) {
            instances.put(session, new DispatchingSet(session));
        }
        return instances.get(session);
    }

    public int getSession() {
        return this.session;
    }

    public HashMap<Integer, Dispatching> getDispatchingMap() {
        return this.dispatchingMap;
    }

    public HashMap<Integer, ArrayList<Integer>> getClasses() {
        return this.classes;
    }
}