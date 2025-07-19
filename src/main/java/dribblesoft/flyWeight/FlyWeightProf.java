package dribblesoft.flyWeight;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Prof;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.*;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;

public class FlyWeightProf extends FlyWeightBase {
    private static FlyWeightProf instance;

    private FlyWeightProf() throws DatabaseAccessException, TriggerException {
        super();
    }

    @Override
    public BaseDataModel get(int key) throws DatabaseAccessException, TriggerException {
        Prof prof = (Prof) this.getTrack().get(key);
        if (prof == null) {
            prof = new Prof(key);
            this.getTrack().put(key, prof);
        }
        return prof;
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

    public static FlyWeightProf getInstance() throws DatabaseAccessException, TriggerException {
        if (instance == null) {
            instance = new FlyWeightProf();
        }
        return instance;
    }
}
