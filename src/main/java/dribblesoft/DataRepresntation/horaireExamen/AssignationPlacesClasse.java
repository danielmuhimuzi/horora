package dribblesoft.DataRepresntation.horaireExamen;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.SalleExamenData;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.DatabaseObjects;
import dribblesoft.DatabaseAccess.RootAccess.Query;
import dribblesoft.DatabaseAccess.RootAccess.QueryBuilderDirector;
import dribblesoft.DatabaseAccess.RootAccess.QueryTypes;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;

public class AssignationPlacesClasse extends BaseDataModel {
    private final HashMap<Integer, ArrayList<SalleExamenData>> listEleves = new HashMap<>();

    public AssignationPlacesClasse() throws DatabaseAccessException, TriggerException {
        super();
    }

    public AssignationPlacesClasse(int classe) throws DatabaseAccessException, TriggerException {
        super(classe);
        this.select();
    }

    @Override
    public void insert() throws DatabaseAccessException, TriggerException {
        for (ArrayList<SalleExamenData> list : this.listEleves.values()) {
            for (SalleExamenData data : list) {
                data.insert();
            }
        }
    }

    @Override
    public void update() throws DatabaseAccessException, TriggerException {
        // Méthode vide (structure du décompilé respectée)
    }

    @Override
    public void select() throws DatabaseAccessException, TriggerException {
        ArrayList<Integer> idEleves = ((Classe) FlyWeight.getFlyWeight(FlyWeight.CLASSE).get(this.getId())).getListeEleves();
        for (int idEleve : idEleves) {
            Query query = this.getQuery();
            query.eraseData();
            query.setQueryType(QueryTypes.SELECT);
            query.setWhereClause("WHERE ELEVE = " + idEleve);
            QueryBuilderDirector.execute(query);
            ResultSet rs = query.getResultatSet();
            try {
                while (rs.next()) {
                    SalleExamenData data = new SalleExamenData();
                    data.setEleve(rs.getInt("ELEVE"));
                    data.setSalle(rs.getInt("SALLE"));
                    data.setNumRangee(rs.getInt("NUMERO_RANGE"));
                    data.setNumBanc(rs.getInt("NUMERO_BANC"));
                    data.setNumPlace(rs.getInt("NUMERO_PLACE"));
                    data.setClasse(this.getId());
                    this.putData(data.getSalle(), data);
                }
            } catch (SQLException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e);
            }
        }
    }

    @Override
    public void delete() throws DatabaseAccessException, TriggerException {
        // Méthode vide (structure du décompilé respectée)
    }

    @Override
    public void buildQuery() {
        Query query = this.getQuery();
        query.setTableName(DatabaseObjects.ASSIGN_SALLE_EX);
        query.setSelectAll();
    }

    public void putData(int salle, SalleExamenData data) {
        ArrayList<SalleExamenData> values = this.listEleves.get(salle);
        if (values != null) {
            values.add(data);
        } else {
            values = new ArrayList<>();
            values.add(data);
            this.listEleves.put(salle, values);
        }
    }

    public HashMap<Integer, ArrayList<SalleExamenData>> getListEleves() {
        return this.listEleves;
    }
}