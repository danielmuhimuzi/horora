package dribblesoft.flyWeight;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.horaireExamen.HoraireExamen;
import dribblesoft.DataRepresntation.horaireExamen.HoraireExamenProf;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.Data;
import dribblesoft.DatabaseAccess.RootAccess.DatabaseObjects;
import dribblesoft.DatabaseAccess.RootAccess.Query;
import dribblesoft.DatabaseAccess.RootAccess.QueryBuilderDirector;
import dribblesoft.DatabaseAccess.RootAccess.QueryTypes;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;

public class FlyWeightHoraireExPrS2 extends FlyWeightBase {
    private static FlyWeightHoraireExPrS2 instance;

    private FlyWeightHoraireExPrS2() throws DatabaseAccessException, TriggerException {
        super();
    }

    @Override
    public BaseDataModel get(int key) throws DatabaseAccessException, TriggerException {
        HoraireExamenProf hExPr = (HoraireExamenProf) this.getTrack().get(key);
        if (hExPr == null) {
            hExPr = new HoraireExamenProf(key, HoraireExamen.SESSION_SECOND_SEMESTRE);
            this.getTrack().put(key, hExPr);
        }
        return hExPr;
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
        query.setTableName(DatabaseObjects.PROFS);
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

    public static FlyWeightHoraireExPrS2 getInstance() throws DatabaseAccessException, TriggerException {
        if (instance == null) {
            instance = new FlyWeightHoraireExPrS2();
        }
        return instance;
    }
}
