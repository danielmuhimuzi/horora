package dribblesoft.salleExamenAlgorithms.utility;

import dribblesoft.DataRepresntation.DataModel.SalleExamenData;
import dribblesoft.DataRepresntation.horaireExamen.AssignationPlacesSalle;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.flyWeight.FlyWeight;
import dribblesoft.salleExamenAlgorithms.model.SEDCache;
import dribblesoft.salleExamenAlgorithms.model.SEDPlace;
import dribblesoft.salleExamenAlgorithms.model.SEDSalle;

import java.util.List;

/**
 * Convertisseur pour transformer les objets du modèle SED en objets de données persistantes
 * Cette classe remplace l'approche statique de SEAConverter par une approche orientée objet
 */
public class SEDConverter {
    private final SEDCache cache;

    public SEDConverter(SEDCache cache) {
        this.cache = cache;
    }

    /**
     * Convertit une place SED en objet de données SalleExamenData
     * @param place la place à convertir
     * @return l'objet SalleExamenData ou null si aucun élève n'est assigné à la place
     */
    public SalleExamenData placeToData(SEDPlace place) throws DatabaseAccessException, TriggerException {
        if (place.getEleve() == null || !place.isOccupied()) {
            return null;
        }

        SalleExamenData data = new SalleExamenData(place.getEleve().getId());
        data.setSalle(place.getIdSalle());
        data.setNumRangee(place.getNumRangee());
        data.setNumBanc(place.getNumBanc());
        data.setNumPlace(place.getNumPlace());
        data.setClasse(place.getEleve().getClasse());
        data.setNumero(place.getEleve().getNumOrdre());

        cache.getConversionOutcome().add(data);

        return data;
    }

    /**
     * Convertit une salle SED en assignation de places pour cette salle
     * @param salle la salle à convertir
     */
    public void salleToAssSalle(SEDSalle salle) throws DatabaseAccessException, TriggerException {
        AssignationPlacesSalle ass = (AssignationPlacesSalle)
                FlyWeight.getFlyWeight(FlyWeight.ASS_PLACES_SALLE).get(salle.getId());

        List<SEDPlace> places = salle.getPlaces();
        for (SEDPlace place : places) {
            SalleExamenData data = placeToData(place);
            if (data != null) {
                ass.putData(data);
            }
        }
    }

    /**
     * Convertit toutes les salles en assignations
     * @param salles map des salles à convertir
     */
    public void convertAllSalles(List<SEDSalle> salles) throws DatabaseAccessException, TriggerException {
        for (SEDSalle salle : salles) {
            salleToAssSalle(salle);
        }
    }
}
