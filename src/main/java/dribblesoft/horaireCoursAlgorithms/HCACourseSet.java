package dribblesoft.horaireCoursAlgorithms;

import java.util.*;

public class HCACourseSet {
    private final HashSet<HCACourse> allCourses;
    private final Map<Integer, List<HCACourse>> coursesPerClassMap;
    private final Map<Integer, List<HCACourse>> coursesPerTeacherMap;

    public HCACourseSet(){
        this.allCourses = new HashSet<>();
        this.coursesPerClassMap = new HashMap<>();
        this.coursesPerTeacherMap = new HashMap<>();
    }

    public HashSet<HCACourse> getAllCourses() {
        return allCourses;
    }

    public Map<Integer, List<HCACourse>> getCoursesPerClassMap() {
        return coursesPerClassMap;
    }

    public Map<Integer, List<HCACourse>> getCoursesPerTeacherMap() {
        return coursesPerTeacherMap;
    }

    public boolean addCourse(HCACourse hcaCourse) {
        if(!this.allCourses.add(hcaCourse)) {
            //System.out.println("Cours : " + hcaCourse + " l'ajout a échoué");
            return false;
        }

        for(int idCl : hcaCourse.getListClasses()) {
            this.coursesPerClassMap
                    .computeIfAbsent(idCl, k -> new ArrayList<>())
                    .add(hcaCourse);
        }

        this.coursesPerTeacherMap.computeIfAbsent(hcaCourse.getTeacher(), k -> new ArrayList<>())
                .add(hcaCourse);

        //System.out.println("Cours : " + hcaCourse + " ajouté avec succès");
        return true;
    }

    /**
     * Affiche le détail des trois maps pour le débogage
     */
    public void printDebugInfo() {
        // Détail des cours par classe
        for (Map.Entry<Integer, List<HCACourse>> entry : coursesPerClassMap.entrySet()) {
            for (HCACourse course : entry.getValue()) {

                // Répartition des slots par jour pour ce cours
                Map<Integer, Integer> slotsByDay = new HashMap<>();
                for (HCASlot slot : course.getSuitableSlots()) {
                    int day = slot.getDayOfWeek();
                    slotsByDay.put(day, slotsByDay.getOrDefault(day, 0) + 1);
                }
            }
        }
    }
}
