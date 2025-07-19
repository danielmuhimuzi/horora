package dribblesoft.salleExamenAlgorithm.utility;

import dribblesoft.DataRepresntation.DataModel.SalleExamenData;
import dribblesoft.DataRepresntation.horaireExamen.AssignationPlacesSalle;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.flyWeight.FlyWeight;
import dribblesoft.salleExamenAlgorithm.algorithm.SEAAlgorithm;
import dribblesoft.salleExamenAlgorithm.basics.SEABanc;
import dribblesoft.salleExamenAlgorithm.basics.SEAPlace;
import dribblesoft.salleExamenAlgorithm.basics.SEARangee;
import dribblesoft.salleExamenAlgorithm.heavyComponents.SEASalle;

public class SEAConverter {

    public static SalleExamenData placeToData(SEAPlace place) throws DatabaseAccessException, TriggerException {
        if (place.getEleve() == null) {
            return null;
        }

        SalleExamenData data = new SalleExamenData(place.getEleve().getId());
        data.setSalle(place.getSalle());
        data.setNumRangee(place.getRangee());
        data.setNumBanc(place.getBanc());
        data.setNumPlace(place.getNum());
        data.setClasse(place.getEleve().getClasse());
        data.setNumero(place.getEleve().getNumOrdre());

        return data;
    }

    public static void salleToAssSalle(SEASalle salle) throws DatabaseAccessException, TriggerException {
        AssignationPlacesSalle ass = (AssignationPlacesSalle)
                FlyWeight.getFlyWeight(FlyWeight.ASS_PLACES_SALLE).get(salle.getId());

        for (SEARangee rangee : salle.getRangees().values()) {
            for (SEABanc banc : rangee.getBancs().values()) {
                for (SEAPlace place : banc.getPlaces().values()) {
                    SalleExamenData data = placeToData(place);
                    if (data != null) {
                        ass.putData(data);
                    }
                }
            }
        }

    }

    public static void convertAllSalles() throws DatabaseAccessException, TriggerException {
        for (SEASalle salle : SEAAlgorithm.getInstance().getSallesSet().getListSalles().values()) {
            salleToAssSalle(salle);
        }
    }
}