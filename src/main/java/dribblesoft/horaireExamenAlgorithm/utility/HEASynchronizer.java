package dribblesoft.horaireExamenAlgorithm.utility;

import dribblesoft.horaireExamenAlgorithm.basics.HEACours;
import dribblesoft.horaireExamenAlgorithm.basics.HEALocation;

import java.util.ArrayList;
import java.util.HashMap;

public class HEASynchronizer {
    private final HashMap<Integer, ArrayList<HEACours>> syncMap = new HashMap<>();
    private static HEASynchronizer instance;

    private HEASynchronizer() {
    }

    public void synchronize(ArrayList<HEACours> listCours) {
        for (HEACours hEACours : listCours) {
            if (!hEACours.getECours().isParallele()) continue;

            int idParallel = hEACours.getECours().getIdParallele();
            ArrayList<HEACours> value = this.syncMap.computeIfAbsent(idParallel, k -> new ArrayList<>());

            value.add(hEACours);
        }

        for (ArrayList<HEACours> arrayList : this.syncMap.values()) {
            this.bind(arrayList);
        }
    }

    private void bind(ArrayList<HEACours> list) {
        int i = 0;
        while (i < list.size() - 1) {
            HEALocation location1 = list.get(i).getLocation();
            HEALocation location2 = list.get(i + 1).getLocation();

            location1.getDayProperty().bindBidirectional(location2.getDayProperty());
            location1.getIndicePropery().bindBidirectional(location2.getIndicePropery());
            location1.getLocationChangeTracker().bindBidirectional(location2.getLocationChangeTracker());

            ++i;
        }
    }

    public ArrayList<HEACours> getCoursesForKey(int key) {
        return this.syncMap.get(key);
    }

    public static HEASynchronizer getInstance() {
        if (instance == null) {
            instance = new HEASynchronizer();
        }
        return instance;
    }
}