package dribblesoft.flyWeight;


import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.horaireExamen.HoraireExamen;
import dribblesoft.DataRepresntation.horaireExamen.HoraireSurvExSurveillant;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.*;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;

public class FlyWeightHorSurvExSurveillantS1 extends FlyWeightBase {
    private static FlyWeightHorSurvExSurveillantS1 instance;

    private FlyWeightHorSurvExSurveillantS1() throws DatabaseAccessException, TriggerException {
        super();
    }

    @Override
    public BaseDataModel get(int key) throws DatabaseAccessException, TriggerException {
        HoraireSurvExSurveillant surv = (HoraireSurvExSurveillant) this.getTrack().get(key);
        if (surv == null) {
            surv = new HoraireSurvExSurveillant(key, HoraireExamen.SESSION_PREMIER_SEMESTRE);
            this.getTrack().put(key, surv);
        }
        return surv;
    }

    @Override
    public Collection<BaseDataModel> getValues() throws DatabaseAccessException, TriggerException {
        for (int key : this.getKeys()) {
            this.get(key);
        }
        return this.getTrack().values();
    }

    @Override
    public void selectKeys() throws DatabaseAccessException, TriggerException {
        Query query = new Query();
        query.setTableName(DatabaseObjects.SURVEILLANTS);
        query.setQueryType(QueryTypes.SELECT);
        query.putData(new Data<Integer>("ID"));
        QueryBuilderDirector.execute(query);

        ResultSet rs = query.getResultatSet();
        try {
            while (rs.next()) {
                this.getKeys().add(rs.getInt("ID"));
            }
        } catch (SQLException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e);
        }
    }

    public static FlyWeightHorSurvExSurveillantS1 getInstance() throws DatabaseAccessException, TriggerException {
        if (instance == null) {
            instance = new FlyWeightHorSurvExSurveillantS1();
        }
        return instance;
    }
}
