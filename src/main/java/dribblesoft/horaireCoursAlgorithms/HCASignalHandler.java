package dribblesoft.horaireCoursAlgorithms;

import java.util.*;

public class HCASignalHandler {
    private HCACourseSet courseSet;
    private final Map<HCASlot, Set<HCASlot>> linkedSlotsMap;

    /**
     * Constructeur par défaut
     */
    public HCASignalHandler() {
        this.courseSet = new HCACourseSet();
        this.linkedSlotsMap = new HashMap<>();
    }

    /**
     * Constructeur avec un HCACourseSet spécifique
     *
     * @param courseSet L'ensemble de cours à utiliser pour les notifications
     */
    public HCASignalHandler(HCACourseSet courseSet) {
        this.courseSet = new HCACourseSet();
        this.linkedSlotsMap = new HashMap<>();
    }

    public void notifyPlacement(HCACourse course, HCASlot slot) {
        for(HCASlot linkedSlot : this.getLinkedSlotsMap().get(slot)){
            linkedSlot.incrementWeight(course.getWeight());
            linkedSlot.setFree(false);
        }
    }

    public void notifyUnplacement(HCACourse course, HCASlot slot) {
        for(HCASlot linkedSlot : this.getLinkedSlotsMap().get(slot)){
            linkedSlot.decrementWeight(course.getWeight());
        }
    }

    /**
     * Notifie tous les cours de la même classe que le slot donné n'est plus disponible
     * @param course Le cours pour lequel le slot a été assigné
     * @param slot Le slot qui vient d'être assigné
     */
    public void notifyClass(HCACourse course, int idCl, HCASlot slot, HashSet<HCASlot> slots){
        // Récupérer la liste des cours de la même classe
        List<HCACourse> classCourses = courseSet.getCoursesPerClassMap().get(idCl);

        if (classCourses != null) {
            // Parcourir tous les cours de la même classe
            for (HCACourse classCourse : classCourses) {
                // Parcourir tous les slots du cours
                for (HCASlot courseSlot : classCourse.getSuitableSlots()) {
                    // Si le slot traverse (chevauche) le slot assigné, le marquer comme non libre
                    if (courseSlot.traverse(slot)) {
                        slots.add(courseSlot);
                    }
                }
            }
        }
    }

    public void notifyTeacher(HCACourse course, HCASlot slot, HashSet<HCASlot> slots) {
        // Récupérer la liste des cours du même enseignant
        List<HCACourse> teacherCourses = courseSet.getCoursesPerTeacherMap().get(course.getTeacher());

        if (teacherCourses != null) {
            // Parcourir tous les cours du même enseignant
            for (HCACourse teacherCourse : teacherCourses) {
                // Parcourir tous les slots du cours
                for (HCASlot courseSlot : teacherCourse.getSuitableSlots()) {
                    // Si le slot traverse (chevauche) le slot assigné, le marquer comme non libre
                    if (courseSlot.traverse(slot)) {
                        slots.add(courseSlot);
                    }
                }
            }
        }
    }

    public HCACourseSet getCourseSet() {
        return courseSet;
    }

    public void setCourseSet(HCACourseSet courseSet) {
        this.courseSet = courseSet;
    }

    public Map<HCASlot, Set<HCASlot>> getLinkedSlotsMap() {
        return linkedSlotsMap;
    }
}
