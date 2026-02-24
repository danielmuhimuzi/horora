package dribblesoft.horaireExamenAlgorithms;

import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;

import java.util.Collections;

public class HEADirector {
    private final HEACourseSet courseSet;
    private final HEAPlacementHandler placementHandler;
    private final HEAConversionHandler conversionHandler;

    public HEADirector(int session) throws TriggerException, DatabaseAccessException {
        this.courseSet = new HEACourseSet();
        HEACourseBuilder courseBuilder = new HEACourseBuilder(this.courseSet, session);
        HEASignalHandler signalHandler = new HEASignalHandler(this.courseSet);
        this.placementHandler = new HEAPlacementHandler(this.courseSet, signalHandler);
        this.conversionHandler = new HEAConversionHandler(this.courseSet, session);

        courseBuilder.buildAllCourses();
    }

    public void createSchedule() throws TriggerException, DatabaseAccessException {
        Collections.shuffle(this.courseSet.getBlocusCourses());
        Collections.shuffle(this.courseSet.getMajorCourses());
        Collections.shuffle(this.courseSet.getMinorCourses());

        for(HEACourse course : this.courseSet.getBlocusCourses()) {
            if (!course.isPlaced()) {
                this.placementHandler.placeCourse(course);
            }
        }

        for(HEACourse course : this.courseSet.getMajorCourses()) {
            if (!course.isPlaced()) {
                this.placementHandler.placeCourse(course);
            }
        }

        for(HEACourse course : this.courseSet.getMinorCourses()) {
            if (!course.isPlaced()) {
                this.placementHandler.placeCourse(course);
            }
        }
    }

    public void convertSchedule() throws TriggerException, DatabaseAccessException {
        this.conversionHandler.convertAllCourses();
    }

    public HEACourseSet getCourseSet() {
        return courseSet;
    }

    public HEAConversionHandler getConversionHandler() {
        return conversionHandler;
    }
}
