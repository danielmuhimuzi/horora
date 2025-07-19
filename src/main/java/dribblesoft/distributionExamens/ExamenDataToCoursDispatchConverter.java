package dribblesoft.distributionExamens;

import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DataRepresntation.DataModel.HoraireExamenData;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.flyWeight.FlyWeight;

public class ExamenDataToCoursDispatchConverter {
    private static int session;

    public static CoursDispatch convert(HoraireExamenData data) throws DatabaseAccessException, TriggerException {
        if (data == null) {
            return null;
        }
        Cours cours = (Cours) FlyWeight.getFlyWeight(FlyWeight.COURS).get(data.getCours());
        CoursDispatch retour = new CoursDispatch(cours, session);
        return retour;
    }

    public static int getSession() {
        return session;
    }

    public static void setSession(int session) {
        ExamenDataToCoursDispatchConverter.session = session;
    }
}