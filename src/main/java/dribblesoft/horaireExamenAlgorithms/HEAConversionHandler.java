package dribblesoft.horaireExamenAlgorithms;

import dribblesoft.DataRepresntation.DataModel.HoraireExamenData;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;

import java.sql.Date;

public class HEAConversionHandler {
    private final HEACourseSet courseSet;
    private final int session;

    public HEAConversionHandler(HEACourseSet courseSet, int session) {
        this.courseSet = courseSet;
        this.session = session;
    }

    public void convertAllCourses() throws TriggerException, DatabaseAccessException {
        for(HEACourse course : courseSet.getAllCourses()) {
            // Conversion logic for each course
            // This could involve transforming the course data into a different format or structure
            convertCourse(course);
        }
    }

    public HoraireExamenData convertCourse(HEACourse course) throws TriggerException, DatabaseAccessException {
        HoraireExamenData data = new HoraireExamenData();
        data.setSession(session);
        data.setJour(Date.valueOf(course.getSlot().getJour()));
        data.setIndice(course.getSlot().getIndice());
        data.setCours(course.getId());
        data.setProf(course.getTeacher());
        data.setClasse(course.getClasse());

        return data;
    }
}
