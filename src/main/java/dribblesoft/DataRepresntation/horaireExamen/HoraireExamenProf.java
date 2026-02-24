package dribblesoft.DataRepresntation.horaireExamen;

import dribblesoft.DataRepresntation.DataModel.BlocusExamen;
import dribblesoft.DataRepresntation.DataModel.HoraireExamenData;
import dribblesoft.DataRepresntation.DataModel.StructHorEx;
import dribblesoft.DataRepresntation.Utility.SessionExamen;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.Query;
import dribblesoft.DatabaseAccess.RootAccess.QueryBuilderDirector;
import dribblesoft.DatabaseAccess.RootAccess.QueryTypes;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class HoraireExamenProf extends HoraireExamen {
    private int indice;
    private ArrayList<BlocusExamen> blocus;
    private TreeMap<DayEx, HashSet<HoraireExamenData>> days;
    private List<StructHorEx> listStruct;
    private final int session;

    public HoraireExamenProf(int id, int session) throws DatabaseAccessException, TriggerException {
        super(id, HoraireExamenData.TYPE_PR, session);
        this.session = session;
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
        day.setSession(this.getSession());

        for (BlocusExamen b : this.blocus) {
            if (b.getJour().toLocalDate().equals(jourCourant)) {
                day.setBlocus(true);
            }
        }

        if (jourCourant.getDayOfWeek() == DayOfWeek.SUNDAY) {
            day.setDisponibility(false);
        }

        if (jourCourant.getDayOfWeek() == DayOfWeek.SATURDAY && this.getStruct().getSaturday()) {
            day.setDisponibility(false);
        }

        for (int i = 1; i <= this.getStruct().getNbrExParJour(); i++) {
            CellEx cell = new CellEx(i);
            cell.setParent(day);
            day.addChild(cell);
        }

        // Check if current date falls within at least one struct's date range
        boolean isWithinAnyStructRange = false;
        for (StructHorEx struct : this.listStruct) {
            // Skip the struct built for teachers (the one with isProf == true)
            if (struct.getProf()) {
                continue;
            }

            if(struct.getDebut() == null || struct.getFin() == null) {
                continue; // Skip if start or end date is null
            }

            LocalDate structStartDate = struct.getDebut().toLocalDate();
            LocalDate structEndDate = struct.getFin().toLocalDate();

            // Check if current date is between start and end dates (inclusive)
            if (!jourCourant.isBefore(structStartDate) && !jourCourant.isAfter(structEndDate)) {
                isWithinAnyStructRange = true;
                break;
            }
        }

        if (day.isDisponibility() && isWithinAnyStructRange) {
            this.getKernel().addChild(day);
            this.days.put(day, new HashSet<>());
        }
    }

    @Override
    public void insert() throws DatabaseAccessException, TriggerException {
        // No implementation needed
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
                Query query = this.getQuery();
                query.eraseData();
                query.setQueryType(QueryTypes.SELECT);
                query.setWhereClause("WHERE ENSEIGNANT = " + this.getId()
                        + " AND JOUR = '" + Date.valueOf(day.getDate()) + "'"
                        + " AND SESSSION = " + this.getSession());

                QueryBuilderDirector.execute(query);

                ResultSet rs = query.getResultatSet();
                try {
                    while (rs.next()) {
                        HoraireExamenData data = new HoraireExamenData();
                        data.setClasse(rs.getInt("CLASSE"));
                        data.setJour(rs.getDate("JOUR"));
                        data.setCours(rs.getInt("COURS"));
                        data.setIndice(rs.getInt("INDICE"));
                        data.setProf(rs.getInt("ENSEIGNANT"));
                        data.setSession(rs.getInt("SESSSION"));

                        this.days.get(day).add(data);
                        CellEx cell = new CellEx(data.getindice());
                        cell.populate(data);
                        cell.setParent(day);
                        day.addChild(cell);
                    }
                } catch (SQLException e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e);
                }
            }
        }
    }

    @Override
    public void delete() throws DatabaseAccessException, TriggerException {
        // No implementation needed
    }

    @Override
    public void buildQuery() {
        Query query = this.getQuery();
        query.setTableName("HORAIRE_EXAMEN");
        query.setSelectAll();
    }

    @Override
    public void selectStruct() throws DatabaseAccessException, TriggerException {

        // Determine which FlyWeight constant to use based on session
        int structConstant = (session == SessionExamen.PREMIER_SEMESTRE) ? FlyWeight.STRUCT_HORAIRE_EX1 : FlyWeight.STRUCT_HORAIRE_EX2;
        Collection<?> baseCollection = FlyWeight.getFlyWeight(structConstant).getValues();
        // Create a new ArrayList and add only the StructHorEx instances
        ArrayList<StructHorEx> structList = new ArrayList<>();
        for (Object obj : baseCollection) {
            if (obj instanceof StructHorEx) {
                structList.add((StructHorEx) obj);
            }
        }

        this.listStruct = structList;

        this.days = new TreeMap<>();
        int idStruct = 0;

        Query query = new Query();
        query.eraseData();
        query.setTableName("OSSATURE_HORAIRE_EXAMENS");
        query.setSelectAll();
        query.setQueryType(QueryTypes.SELECT);
        query.setWhereClause("WHERE PROF = true AND SESSSION = " + this.getSession());

        QueryBuilderDirector.execute(query);
        ResultSet rs = query.getResultatSet();

        try {
            if (rs.next()) {
                idStruct = rs.getInt("ID");
            }
        } catch (SQLException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e);
        }

        this.blocus = new ArrayList<>();
        BlocusExamen bc = new BlocusExamen();
        bc.setOssature(idStruct);
        bc.setSession(this.getSession());
        bc.select();
        this.blocus.addAll(bc.getSelectResult());

        StructHorEx struct = new StructHorEx(idStruct);
        this.setStruct(struct);
    }

    public TreeMap<DayEx, HashSet<HoraireExamenData>> getDays() {
        return this.days;
    }
}