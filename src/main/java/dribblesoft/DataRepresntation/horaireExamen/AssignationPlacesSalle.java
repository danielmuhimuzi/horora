package dribblesoft.DataRepresntation.horaireExamen;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Eleve;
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
import java.util.HashMap;
import java.util.HashSet;

public class AssignationPlacesSalle extends BaseDataModel {
    private final HashMap<Integer, HashSet<SalleExamenData>> listEleves = new HashMap<>();
    private final HashSet<SalleExamenData> eleves = new HashSet<>();

    public AssignationPlacesSalle() throws DatabaseAccessException, TriggerException {
        super();
    }

    public AssignationPlacesSalle(int salle) throws DatabaseAccessException, TriggerException {
        super(salle);
        this.select();
    }

    @Override
    public void insert() throws DatabaseAccessException, TriggerException {
        for (HashSet<SalleExamenData> list : this.listEleves.values()) {
            for (SalleExamenData data : list) {
                data.insert();
            }
        }
    }

    @Override
    public void update() throws DatabaseAccessException, TriggerException {
        // Méthode vide (structure décompilée respectée)
    }

    @Override
    public void select() throws DatabaseAccessException, TriggerException {
        Query query = this.getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.SELECT);
        query.setWhereClause("WHERE SALLE = " + this.getId());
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

                data.setClasse(((Eleve) FlyWeight.getFlyWeight(FlyWeight.ELEVE).get(data.getEleve())).getClasse().getValeur());
                data.setNumero(((Eleve) FlyWeight.getFlyWeight(FlyWeight.ELEVE).get(data.getEleve())).getNumero());

                this.putData(data);
            }
        } catch (SQLException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e);
        }
    }

    @Override
    public void delete() throws DatabaseAccessException, TriggerException {
        // Méthode vide (structure décompilée respectée)
    }

    @Override
    public void buildQuery() {
        this.getQuery().setTableName(DatabaseObjects.ASSIGN_SALLE_EX);
        this.getQuery().setSelectAll();
    }

    public void putData(SalleExamenData data) {
        if (data != null) {
            HashSet<SalleExamenData> values = this.listEleves.get(data.getClasse());
            if (values != null) {
                values.add(data);
            } else {
                values = new HashSet<>();
                values.add(data);
                this.listEleves.put(data.getClasse(), values);
            }
            this.eleves.add(data);
        }
    }

    public HashMap<Integer, HashSet<SalleExamenData>> getListEleves() {
        return this.listEleves;
    }

    public HashSet<SalleExamenData> getEleves() {
        return this.eleves;
    }
}