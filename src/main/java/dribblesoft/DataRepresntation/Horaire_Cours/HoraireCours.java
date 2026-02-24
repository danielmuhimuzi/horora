/*
 * Decompiled with CFR 0.152.
 */
package dribblesoft.DataRepresntation.Horaire_Cours;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.DatabaseObjects;
import dribblesoft.DatabaseAccess.RootAccess.Query;
import dribblesoft.DatabaseAccess.RootAccess.QueryBuilderDirector;
import dribblesoft.DatabaseAccess.RootAccess.QueryTypes;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;
import dribblesoft.DatabaseAccess.RootAccess.Data;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public abstract class HoraireCours extends BaseDataModel {

    public HoraireCours() throws DatabaseAccessException, TriggerException {
        super();
        // TODO Auto-generated constructor stub
    }

    public HoraireCours(int idOwner, int type) throws DatabaseAccessException, TriggerException {
        super(idOwner);
        // TODO Auto-generated constructor stub
        this.type = type;
        buildStruct();
        buildKernel();
        setIndisponibility();
        select();
    }

    @Override
    public void update() throws DatabaseAccessException, TriggerException {
        // TODO Auto-generated method stub

    }

    @Override
    public void select() throws DatabaseAccessException, TriggerException {
        // TODO Auto-generated method stub
        Query query = getQuery();
        query.setQueryType(QueryTypes.SELECT);

        String whereClause = null;

        if(this.type == HoraireCours.TYPE_CLASSE)
            whereClause = "WHERE CLASSE = " + getId();

        if(this.type == HoraireCours.TYPE_PROF)
            whereClause = "WHERE ENSEIGNANT = " + getId();

        query.setWhereClause(whereClause);

        QueryBuilderDirector.execute(query);

        ResultSet rs = query.getResultatSet();

        try {
            while(rs.next()) {
                HCours cours = new HCours();
                cours.setCours(rs.getInt("COURS"));
                cours.setProf(rs.getInt("ENSEIGNANT"));
                cours.setClasse(rs.getInt("CLASSE"));
                cours.setMsg(rs.getString("MESSAGE"));

                int jour = rs.getInt("JOUR");
                int heure = rs.getInt("NUMERO_HEURE");

                Day day = this.kernel.getChildren().get(jour);
                Hour hour = day.getChildren().get(heure);
                hour.setCours(cours);
            }
        } catch (SQLException e) {
            // TODO Auto-generated catch block
            System.exit(0);
        }
    }

    @Override
    public void delete() throws DatabaseAccessException, TriggerException {
        // TODO Auto-generated method stub

    }

    @Override
    public void buildQuery() {
        // TODO Auto-generated method stub
        getQuery().setTableName(DatabaseObjects.HORAIRE_COURS);
        getQuery().setSelectAll();
    }

    private void setIndisponibility() throws DatabaseAccessException, TriggerException {
        ArrayList<Indisponibilite> indispos = null;

        if(this.type == HoraireCours.TYPE_CLASSE)
            indispos = Indisponibilite.getListe(Indisponibilite.HORAIRE_CLASSE, getId());

        if(this.type == HoraireCours.TYPE_PROF)
            indispos = Indisponibilite.getListe(Indisponibilite.HORAIRE_ENSEIGNANT, getId());

        assert indispos != null;
        for(Indisponibilite ind : indispos) {
            InsdispoVisitor visitor = new InsdispoVisitor(ind, struct);
            kernel.acceptVisit(visitor);
        }
    }

    private void buildKernel() {
        if(this.struct == null || this.struct.getId() == 0)
            return;

        kernel = new Week();

        Day lundi = new Day(0, struct.getLundi().getValeur());
        kernel.addDay(lundi);

        Day mardi = new Day(1, struct.getMardi().getValeur());
        kernel.addDay(mardi);

        Day mercredi = new Day(2, struct.getMercredi().getValeur());
        kernel.addDay(mercredi);

        Day jeudi = new Day(3, struct.getJeudi().getValeur());
        kernel.addDay(jeudi);

        Day vendredi = new Day(4, struct.getVendredi().getValeur());
        kernel.addDay(vendredi);

        if(this.struct.getSamedi().getValeur() > 0) {
            Day samedi = new Day(5, struct.getSamedi().getValeur());
            kernel.addDay(samedi);
        }
    }

    private void buildStruct() throws DatabaseAccessException, TriggerException {
        if(this.type == HoraireCours.TYPE_CLASSE) {
            Query query = new Query();
            query.setTableName(DatabaseObjects.CLASSE);
            query.setQueryType(QueryTypes.SELECT);
            query.putData(new Data<Integer>("STRUCT_HORAIRE_COURS"));
            query.setWhereClause("WHERE ID = " + getId());

            QueryBuilderDirector.execute(query);

            ResultSet rs = query.getResultatSet();

            int structId = 0;
            try {
                if(rs.next())
                    structId = rs.getInt("STRUCT_HORAIRE_COURS");
            } catch (SQLException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e);
            }

            struct = (StructHoraireCours) FlyWeight.getFlyWeight(FlyWeight.STRUCT_HORAIRE_COURS).get(structId);
        }

        if(this.type == HoraireCours.TYPE_PROF) {
            Query query = new Query();
            query.setTableName(DatabaseObjects.STRUCT_HOR_COURS);
            query.setQueryType(QueryTypes.SELECT);
            query.putData(new Data<Integer>("ID"));
            query.setWhereClause("WHERE prof = TRUE");

            QueryBuilderDirector.execute(query);

            ResultSet rs = query.getResultatSet();

            int structId = 0;
            try {
                if(rs.next())
                    structId = rs.getInt("ID");
            } catch (SQLException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e);
            }

            struct = new StructHoraireCours(structId);
        }
    }


    public Week getKernel() {
        return kernel;
    }


    public StructHoraireCours getStruct() {
        return struct;
    }

    public void setStruct(StructHoraireCours struct) {
        this.struct = struct;
        buildKernel();
    }

    public static void deleteAll() throws DatabaseAccessException, TriggerException {
        Query query = new Query();
        query.setTableName(DatabaseObjects.HORAIRE_COURS);
        query.setQueryType(QueryTypes.DELETE);
        query.setWhereClause("");
        QueryBuilderDirector.execute(query);
    }

    public int getType() {
        return this.type;
    }

    private Week kernel;
    private StructHoraireCours struct;
    private int type;


    public static final int TYPE_CLASSE = 1;
    public static final int TYPE_PROF = 2;
}