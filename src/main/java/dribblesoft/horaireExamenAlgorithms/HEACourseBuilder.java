package dribblesoft.horaireExamenAlgorithms;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.Utility.SessionExamen;
import dribblesoft.DataRepresntation.Utility.StatutExamen;
import dribblesoft.DataRepresntation.horaireExamen.DayEx;
import dribblesoft.DataRepresntation.horaireExamen.ECours;
import dribblesoft.DataRepresntation.horaireExamen.HEComponent;
import dribblesoft.DataRepresntation.horaireExamen.HoraireExamenClasse;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.flyWeight.FlyWeight;

import java.util.ArrayList;
import java.util.List;

public class HEACourseBuilder {
    private final HEACourseSet courseSet;
    private final int session;

    public HEACourseBuilder(HEACourseSet courseSet, int session) {
        this.courseSet = courseSet;
        this.session = session;
    }

    public HEACourseSet getCourseSet() {
        return courseSet;
    }

    public void buildAllCourses() throws TriggerException, DatabaseAccessException {
        int flyWeightArg = session == SessionExamen.PREMIER_SEMESTRE ? FlyWeight.HORAIRE_EX_CL_S1 : FlyWeight.HORAIRE_EX_CL_S2;
        for(BaseDataModel base : FlyWeight.getFlyWeight(flyWeightArg).getValues()){
            HoraireExamenClasse horaireClasse = (HoraireExamenClasse) base;
            horaireClasse.buildListECours();

            for(ECours eCours : horaireClasse.getListECours())
                if(eCours.getStatutEx() == StatutExamen.ORDINAIRE)
                    this.buildCourse(eCours, horaireClasse);
        }
    }

    private void buildCourse(ECours eCours, HoraireExamenClasse horaireClasse) throws TriggerException, DatabaseAccessException {
        HEACourse course = new HEACourse(eCours);
        courseSet.addCourse(course);

        int nbrExPerDay = horaireClasse.getStruct().getNbrExParJour();

        switch (course.getImportance()){
            case BLOCUS -> computeForBlocus(course, horaireClasse, nbrExPerDay);
            case MAJEUR -> computeForMajor(course, horaireClasse, nbrExPerDay);
            case MINEUR -> computeForMinor(course, horaireClasse, nbrExPerDay);
        }
    }

    private void computeForMinor(HEACourse course, HoraireExamenClasse horaireClasse, int nbrExPerDay) {
        ArrayList<DayEx> entries = new ArrayList<>();

        for(List<HEComponent> listComponent : horaireClasse.getKernel().getChildren().values())
            entries.add((DayEx) listComponent.get(0));

        for (DayEx entry : entries) {
            if (entry.isBlocus())
                continue;

            for (int j = 1; j <= nbrExPerDay; j++) {
                HEASlot slot = new HEASlot(course.getId(), entry.getDate(), j);
                course.getSuitableSlots().add(slot);
            }
        }
    }

    private void computeForMajor(HEACourse course, HoraireExamenClasse horaireClasse, int nbrExPerDay) {
        ArrayList<DayEx> entries = new ArrayList<>();

        for(List<HEComponent> listComponent : horaireClasse.getKernel().getChildren().values())
            entries.add((DayEx) listComponent.get(0));

        for (DayEx entry : entries) {
            if (entry.isBlocus())
                continue;

            for (int j = 1; j <= nbrExPerDay; j++) {
                HEASlot slot = new HEASlot(course.getId(), entry.getDate(), j);
                course.getSuitableSlots().add(slot);
            }
        }
    }

    private void computeForBlocus(HEACourse course, HoraireExamenClasse horaireClasse, int nbrExPerDay) {
        ArrayList<DayEx> entries = new ArrayList<>();

        for(List<HEComponent> listComponent : horaireClasse.getKernel().getChildren().values())
            entries.add((DayEx) listComponent.get(0));

        for(int i = 1; i < entries.size(); i++)
            if(entries.get(i-1).isBlocus())
                for(int j = 1; j <= nbrExPerDay; j++) {
                    HEASlot slot = new HEASlot(course.getId(), entries.get(i).getDate(), j);
                    course.getSuitableSlots().add(slot);
                }
    }
}
