package dribblesoft.DataRepresntation.horaireExamen;

import dribblesoft.DataRepresntation.DataModel.*;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.Query;
import dribblesoft.DatabaseAccess.RootAccess.QueryBuilderDirector;
import dribblesoft.DatabaseAccess.RootAccess.QueryTypes;
import dribblesoft.flyWeight.FlyWeight;

import java.sql.Date;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class HoraireExamenClasse extends HoraireExamen {
    private int indice;
    private ArrayList<BlocusExamen> blocus;
    private final ArrayList<ECours> listECours = new ArrayList<>();

    public HoraireExamenClasse(int session) throws DatabaseAccessException, TriggerException {
        super(HoraireExamenData.TYPE_CL, session);
        this.blocus = new ArrayList<>();
    }

    public HoraireExamenClasse(int id, int session) throws DatabaseAccessException, TriggerException {
        super(id, HoraireExamenData.TYPE_CL, session);
        this.blocus = new ArrayList<>();
    }

    public void buildListECours() throws DatabaseAccessException, TriggerException {
        Classe classe = (Classe) FlyWeight.getFlyWeight(FlyWeight.CLASSE).get(this.getId());
        for (BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.COURS).getForEach(classe.getListeCours())) {
            ECours cours = new ECours((Cours) base);
            this.listECours.add(cours);
        }
    }

    @Override
    public void buildKernel() throws DatabaseAccessException, TriggerException {
        this.getKernel().getChildren().clear();
        Date debut = this.getStruct().getDebut();
        Date fin = this.getStruct().getFin();

        if (debut != null && fin != null) {
            LocalDate startDate = debut.toLocalDate();
            LocalDate endDate = fin.toLocalDate();
            long daysBetween = ChronoUnit.DAYS.between(startDate, endDate);
            for (int i = 0; i <= daysBetween; i++) {
                LocalDate currentDay = startDate.plusDays(i);
                this.computeForDay(currentDay);
            }
        }
    }

    private void computeForDay(LocalDate jourCourant) {
        DayEx day = new DayEx(jourCourant);
        day.setIndice(++this.indice);

        for (BlocusExamen b : this.blocus) {
            if (b.getJour().toLocalDate().equals(jourCourant)) {
                day.setBlocus(true);
            }
        }

        if (jourCourant.getDayOfWeek() == DayOfWeek.SUNDAY) {
            day.setDisponibility(false);
        }

        if (jourCourant.getDayOfWeek() == DayOfWeek.SATURDAY && !this.getStruct().getSaturday()) {
            day.setDisponibility(false);
        }

        if (day.isDisponibility()) {
            for (int i = 1; i <= this.getStruct().getNbrExParJour(); i++) {
                CellEx cell = new CellEx(i);
                cell.setParent(day);
                day.addChild(cell);
            }

            this.getKernel().addChild(day);
        }
    }

    @Override
    public void insert() throws DatabaseAccessException, TriggerException {
        for (List<HEComponent> comp : this.getKernel().getChildren().values()) {
            DayEx day = (DayEx) comp.get(0);
            if (day.isDisponibility() && !day.isBlocus()) {
                for (List<HEComponent> compCellList : day.getChildren().values()) {
                    for(HEComponent comp2 : compCellList) {
                        CellEx cell = (CellEx) comp2;
                        cell.toHorExData().insert();
                    }
                }
            }
        }
    }

    @Override
    public void update() throws DatabaseAccessException, TriggerException {
        // No implementation needed
    }

    @Override
    public void select() throws DatabaseAccessException, TriggerException {
        for (List<HEComponent> comp : this.getKernel().getChildren().values()) {
            DayEx day = (DayEx) comp.get(0);
            if (day.isDisponibility() && !day.isBlocus()) {
                for (List<HEComponent> compCellList : day.getChildren().values()) {
                    for(HEComponent comp2 : compCellList) {
                        CellEx cell = (CellEx) comp2;
                        HoraireExamenData data = new HoraireExamenData();
                        data.setClasse(this.getId());
                        data.setJour(Date.valueOf(day.getDate()));
                        data.setIndice(cell.getIndice());
                        data.setSession(this.getSession());
                        data.setType(HoraireExamenData.TYPE_CL);
                        data.select();
                        cell.populate(data);
                    }
                }
            }
        }
    }

    @Override
    public void delete() throws DatabaseAccessException, TriggerException {
        Query query = this.getQuery();
        query.eraseData();
        query.setQueryType(QueryTypes.DELETE);
        query.setWhereClause("WHERE SESSSION = " + this.getSession());
        QueryBuilderDirector.execute(query);
    }

    @Override
    public void buildQuery() {
        Query query = this.getQuery();
        query.setTableName("HORAIRE_EXAMEN");
    }

    @Override
    public void selectStruct() throws DatabaseAccessException, TriggerException {
        this.blocus = new ArrayList<>();

        StructHorExAssigner assigner = new StructHorExAssigner();
        assigner.setClasse(this.getId());
        assigner.setSession(this.getSession());
        assigner.select();
        this.setAssigner(assigner);

        int idStruct = assigner.getStruct() == null ? 0 : assigner.getStruct();

        BlocusExamen bc = new BlocusExamen();
        bc.setOssature(idStruct);
        bc.setSession(this.getSession());
        bc.select();
        this.blocus.addAll(bc.getSelectResult());

        StructHorEx struct = new StructHorEx(idStruct);
        this.setStruct(struct);
    }

    public ArrayList<BlocusExamen> getBlocusList() {
        return this.blocus;
    }

    public ArrayList<ECours> getListECours() {
        return this.listECours;
    }

    public static void deleteAll(int staticSession) throws DatabaseAccessException, TriggerException {
        Query query = new Query();
        query.setTableName("HORAIRE_EXAMEN");
        query.eraseData();
        query.setQueryType(QueryTypes.DELETE);
        query.setWhereClause("WHERE SESSSION = " + staticSession);
        QueryBuilderDirector.execute(query);
    }
}