package dribblesoft.horaireCoursAlgorithms;

import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DataRepresntation.Horaire_Cours.*;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.flyWeight.FlyWeight;

import java.util.Map;

public class HCAConversionHandler {
    private final HCACourseSet courseSet;

    public HCAConversionHandler(HCACourseSet courseSet){
        this.courseSet = courseSet;
    }

    public void convertAllCourses() throws TriggerException, DatabaseAccessException {
        // Implement conversion logic for all courses in the courseSet
        for (HCACourse course : courseSet.getAllCourses()) {
            for(Map.Entry<Integer, Integer> coursClasse : course.getCourseClasseMap().entrySet()) {
                convertCourse(course, coursClasse.getKey(), coursClasse.getValue());
            }
        }
    }

    private void convertCourse(HCACourse course, int idCl, int id) throws TriggerException, DatabaseAccessException {
        HoraireClasse horaireClasse = (HoraireClasse) FlyWeight.getFlyWeight(FlyWeight.HORAIRE_CLASSE).get(idCl);
        HoraireProf horaireProf = (HoraireProf) FlyWeight.getFlyWeight(FlyWeight.HORAIRE_PROF).get(course.getTeacher());

        HCASlot slot = course.getProperSlot();

        if(slot != null) {
            Day classDay = horaireClasse.getKernel().getDay(slot.getDayOfWeek() - 1);
            Day profDay = horaireProf.getKernel().getDay(slot.getDayOfWeek() - 1);

            for (int i = slot.getStartTime(); i <= slot.getEndTime(); i++) {
                Hour classHour = classDay.getHour(i - 1);
                Hour profHour = profDay.getHour(i - 1);

                HCours hCours = new HCours((Cours) FlyWeight.getFlyWeight(FlyWeight.COURS).get(id));
                classHour.setCours(hCours);
                profHour.setCours(hCours);
            }
        }
    }
}
