package dribblesoft.flyWeight;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.ContrainteClasse;
import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.*;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;

public class FlyWeightTroncCommun extends FlyWeightBase {

    private static FlyWeightTroncCommun instance;

    private FlyWeightTroncCommun() throws DatabaseAccessException, TriggerException {
        super();
    }

    @Override
    public BaseDataModel get(int key) throws DatabaseAccessException, TriggerException {
        return this.getTrack().computeIfAbsent(key, k -> {
            try {
                Cours cours = (Cours) FlyWeightCours.getInstance().get(k);
                return ContrainteClasse.selectContr(cours, ContrainteClasse.TypeContrCl.TRONC_COMMUN);
            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
            }
            return null; // Avoid this if using ConcurrentHashMap
        });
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
        query.setTableName(DatabaseObjects.COURS);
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

    @Override
    public void refresh(){
        System.out.println("Refreshing Tronc Commun FlyWeight");
         this.getTrack().clear();
         this.getKeys().clear();
         try {
            this.selectKeys();
            this.getValues();
            System.out.println("Tronc Commun FlyWeight size: " + this.getTrack().size());
         } catch (DatabaseAccessException | TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e);
         }
         System.out.println("Tronc Commun FlyWeight refreshed");
         System.out.println("Tronc Commun FlyWeight size: " + this.getTrack().size());
    }

    public static FlyWeightTroncCommun getInstance() throws DatabaseAccessException, TriggerException {
        if (instance == null) {
            instance = new FlyWeightTroncCommun();
        }
        return instance;
    }
}
