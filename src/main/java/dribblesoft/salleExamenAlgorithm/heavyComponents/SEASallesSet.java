package dribblesoft.salleExamenAlgorithm.heavyComponents;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.SalleExamen;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.flyWeight.FlyWeight;

import java.util.ArrayList;
import java.util.HashMap;

public class SEASallesSet {
    private final HashMap<Integer, SEASalle> listSalles;


    private SEASallesSet() throws DatabaseAccessException, TriggerException {
        this.listSalles = new HashMap<>();

        for(BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.SALLE_EX).getValues()) {
            SalleExamen salle = (SalleExamen) base;

            this.listSalles.put(salle.getId(), new SEASalle(salle));
        }
    }


    public HashMap<Integer, SEASalle> getListSalles() {
        return listSalles;
    }


    public ArrayList<SEASalle> getOrderedSallesList(){
        ArrayList<SEASalle> retour = new ArrayList<SEASalle>(this.listSalles.values());
        retour.sort((salle1, salle2) ->
                Integer.compare(salle1.getNbrPlaces(), salle2.getNbrPlaces()));
        return retour;
    }


    public ArrayList<SEASalle> getRemainingList(){
        ArrayList<SEASalle> retour = new ArrayList<SEASalle>();

        for(SEASalle salle : this.listSalles.values())
            if(!salle.getFullProperty().get())
                retour.add(salle);

        retour.sort((salle1, salle2) -> Integer.compare(salle2.getRemainingProperty().get(),
                salle1.getRemainingProperty().get()));

        return retour;
    }


    private static SEASallesSet instance;


    public static SEASallesSet getInstance() throws DatabaseAccessException, TriggerException{
        //if(instance == null)
            instance = new SEASallesSet();

        return instance;
    }
}