package dribblesoft.flyWeight;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.horaireExamen.HoraireExamen;
import dribblesoft.DataRepresntation.horaireExamen.HoraireExamenClasse;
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

public class FlyWeightHoraireExClS1 extends FlyWeightBase {
    private static FlyWeightHoraireExClS1 instance;

    private FlyWeightHoraireExClS1() throws DatabaseAccessException, TriggerException {
        super();
    }

    @Override
    public BaseDataModel get(int key) throws DatabaseAccessException, TriggerException {
        HoraireExamenClasse hExCl = (HoraireExamenClasse) this.getTrack().get(key);
        if (hExCl == null) {
            hExCl = new HoraireExamenClasse(key, HoraireExamen.SESSION_PREMIER_SEMESTRE);
            this.getTrack().put(key, hExCl);
        }
        return hExCl;
    }

    @Override
    public Collection<BaseDataModel> getValues() throws DatabaseAccessException, TriggerException {
        for (int key : this.getKeys())
            this.get(key);
        return this.getTrack().values();
    }

    @Override
    public void selectKeys() throws DatabaseAccessException, TriggerException {
        Query query = new Query();
        query.setTableName(DatabaseObjects.CLASSE);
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

    public static FlyWeightHoraireExClS1 getInstance() throws DatabaseAccessException, TriggerException {
        if (instance == null) {
            instance = new FlyWeightHoraireExClS1();
        }
        return instance;
    }
}