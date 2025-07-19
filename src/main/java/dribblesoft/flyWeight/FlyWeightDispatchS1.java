package dribblesoft.flyWeight;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.horaireExamen.HoraireExamen;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.*;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.distributionExamens.Dispatching;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;

public class FlyWeightDispatchS1 extends FlyWeightBase {

    private static FlyWeightDispatchS1 instance;

    private FlyWeightDispatchS1() throws DatabaseAccessException, TriggerException {
        super();
    }

    @Override
    public BaseDataModel get(int key) throws DatabaseAccessException, TriggerException {
        Dispatching disp = (Dispatching) this.getTrack().get(key);
        if (disp == null) {
            disp = new Dispatching(key, HoraireExamen.SESSION_PREMIER_SEMESTRE);
            this.getTrack().put(key, disp);
        }
        return disp;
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
        query.setTableName(DatabaseObjects.SALLE_EXAMEN);
        query.setQueryType(QueryTypes.SELECT);
        query.putData(new Data<>("ID"));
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

    public static FlyWeightDispatchS1 getInstance() throws DatabaseAccessException, TriggerException {
        if (instance == null) {
            instance = new FlyWeightDispatchS1();
        }
        return instance;
    }
}