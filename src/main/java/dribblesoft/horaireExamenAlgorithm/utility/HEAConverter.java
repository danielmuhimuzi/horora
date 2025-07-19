package dribblesoft.horaireExamenAlgorithm.utility;

import dribblesoft.DataRepresntation.DataModel.HoraireExamenData;
import dribblesoft.DataRepresntation.horaireExamen.DayEx;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.horaireExamenAlgorithm.basics.HEACours;
import dribblesoft.horaireExamenAlgorithm.basics.HEALocation;

import java.sql.Date;
import java.time.LocalDate;

public class HEAConverter {

    public static HoraireExamenData convertToHoraireExamenData(HEACours heaCours, int session)
            throws DatabaseAccessException, TriggerException {

        HoraireExamenData data = new HoraireExamenData();
        data.setClasse(heaCours.getECours().getClasse());
        data.setProf(heaCours.getECours().getProf());
        data.setCours(heaCours.getECours().getId());
        data.setSession(session);

        HEALocation location = heaCours.getLocation();
        DayEx day = location.getDayEx();
        LocalDate localDate = day.getDate();
        data.setJour(Date.valueOf(localDate));
        data.setIndice(location.getIndice());

        return data;
    }
}
