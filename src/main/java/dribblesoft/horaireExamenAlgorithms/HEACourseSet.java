package dribblesoft.horaireExamenAlgorithms;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HEACourseSet {
    private final List<HEACourse> allCourses;
    private final List<HEACourse> blocusCourses;
    private final List<HEACourse> majorCourses;
    private final List<HEACourse> minorCourses;
    private final Map<Integer, HEACourse> allCoursesMap;
    private final Map<Integer, List<HEACourse>> coursesPerClassMap;
    private final Map<Integer, List<HEACourse>> coursesPerTeacherMap;
    private final Map<Integer, List<HEACourse>> coursesPerParallelMap;

    public HEACourseSet(){
        this.allCourses = new ArrayList<>();
        this.blocusCourses = new ArrayList<>();
        this.majorCourses = new ArrayList<>();
        this.minorCourses = new ArrayList<>();
        this.allCoursesMap = new HashMap<>();
        this.coursesPerClassMap = new HashMap<>();
        this.coursesPerTeacherMap = new HashMap<>();
        this.coursesPerParallelMap = new HashMap<>();
    }

    public List<HEACourse> getAllCourses() {
        return allCourses;
    }

    public Map<Integer, HEACourse> getAllCoursesMap() {
        return allCoursesMap;
    }

    public Map<Integer, List<HEACourse>> getCoursesPerClassMap() {
        return coursesPerClassMap;
    }

    public Map<Integer, List<HEACourse>> getCoursesPerTeacherMap() {
        return coursesPerTeacherMap;
    }

    public Map<Integer, List<HEACourse>> getCoursesParallelMap() {
        return coursesPerParallelMap;
    }

    public void addCourse(HEACourse heaCourse) {
        this.allCourses.add(heaCourse);
        this.allCoursesMap.put(heaCourse.getId(), heaCourse);

        switch (heaCourse.getImportance()){
            case BLOCUS -> this.blocusCourses.add(heaCourse);
            case MAJEUR -> this.majorCourses.add(heaCourse);
            case MINEUR -> this.minorCourses.add(heaCourse);
        }

        this.coursesPerClassMap
                .computeIfAbsent(heaCourse.getClasse(), k -> new ArrayList<>())
                .add(heaCourse);

        this.coursesPerTeacherMap
                .computeIfAbsent(heaCourse.getTeacher(), k -> new ArrayList<>())
                .add(heaCourse);

        if(heaCourse.getParallelId() != 0) {
            this.coursesPerParallelMap
                    .computeIfAbsent(heaCourse.getParallelId(), k -> new ArrayList<>())
                    .add(heaCourse);
        }
    }

    public List<HEACourse> getBlocusCourses() {
        return blocusCourses;
    }

    public List<HEACourse> getMajorCourses() {
        return majorCourses;
    }

    public List<HEACourse> getMinorCourses() {
        return minorCourses;
    }
}
