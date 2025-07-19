package dribblesoft.horaireCoursAlgorithm.utility;

import dribblesoft.DataRepresntation.Utility.Paire;
import dribblesoft.horaireCoursAlgorithm.basicsElements.HCACoursClassView;
import dribblesoft.horaireCoursAlgorithm.basicsElements.HCALocation;
import javafx.beans.property.DoubleProperty;
import javafx.collections.ObservableList;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

public class HCASynchronizer {
    private final HashMap<Paire<Integer, Integer>, HashSet<HCACoursClassView>> syncMap;

    public HCASynchronizer() {
        this.syncMap = new HashMap<>();
    }

    public void synchronize(ObservableList<HCACoursClassView> listCours) {
        for (HCACoursClassView cours : listCours) {
            if (!cours.basicElement().getCours().isSynchronizable()) continue;
            Paire<Integer, Integer> key = cours.basicElement().getCours().getSyncKey();
            HashSet<HCACoursClassView> value = this.syncMap.computeIfAbsent(key, k -> new HashSet<>());
            value.add(cours);
        }

        for (HashSet<HCACoursClassView> set : this.syncMap.values()) {
            this.bind(set);
        }
    }

    private void bind(HashSet<HCACoursClassView> listCours) {
        ArrayList<HCACoursClassView> list = new ArrayList<>(listCours);
        if (list.size() <= 1) return;

        HCALocation master = list.get(0).basicElement().getLocation();
        DoubleProperty masterTracker = list.get(0).basicElement().getLocationChangeTracker();

        for (int i = 1; i < list.size(); i++) {
            HCALocation loc = list.get(i).basicElement().getLocation();

            loc.journeeProperty().bindBidirectional(master.journeeProperty());
            loc.debutProperty().bindBidirectional(master.debutProperty());
            loc.finProperty().bindBidirectional(master.finProperty());

            list.get(i).basicElement().getLocationChangeTracker()
                    .bindBidirectional(masterTracker);
        }
    }

    public HashSet<HCACoursClassView> getCoursesForKey(Paire<Integer, Integer> key) {
        return this.syncMap.get(key);
    }
}
