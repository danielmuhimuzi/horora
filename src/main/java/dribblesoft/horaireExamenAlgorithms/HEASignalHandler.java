package dribblesoft.horaireExamenAlgorithms;

import java.util.HashSet;
import java.util.List;

public class HEASignalHandler {
    private final HEACourseSet courseSet;

    public HEASignalHandler(HEACourseSet courseSet) {
        this.courseSet = courseSet;
    }

    public void notifyPlacement(HEACourse course, HEASlot slot) {
        HashSet<HEASlot> linkedSlots = new HashSet<>();

        if(course.getParallelId() == 0){
            // Si le cours n'appartient pas à un tronc parallel, notifier la classe et l'enseignant
            notifyClass(course, slot, linkedSlots);
        } else {
            // Si le cours appartient à un tronc commun, notifier les cours du tronc commun
            notifyParallel(course, slot, linkedSlots);
        }

        for(HEASlot s : linkedSlots)
            s.setFree(false);
    }

    public void notifyClass(HEACourse course, HEASlot slot, HashSet<HEASlot> slots){
        // Récupérer la liste des cours de la même classe
        List<HEACourse> classCourses = courseSet.getCoursesPerClassMap().get(course.getClasse());
        if (classCourses != null) {
            // Parcourir tous les cours de la même classe
            for (HEACourse classCourse : classCourses) {
                // Parcourir tous les slots du cours
                for (HEASlot courseSlot : classCourse.getSuitableSlots()) {
                    // Si le slot traverse (chevauche) le slot assigné, le marquer comme non libre
                    if (courseSlot.matches(slot)) {
                        slots.add(courseSlot);
                        break;
                    }
                }
            }
        }
    }

    public void notifyParallel(HEACourse course, HEASlot slot, HashSet<HEASlot> slots) {
        // Vérifier si le cours appartient à un tronc parallèle
        int parallelId = course.getParallelId();
        if (parallelId != 0) {
            // Récupérer la liste des cours du même tronc commun
            List<HEACourse> parallelCourses = courseSet.getCoursesParallelMap().get(parallelId);
            if (parallelCourses != null) {
                // Pour chaque cours du tronc commun
                for (HEACourse parallelCourse : parallelCourses) {
                    notifyClass(parallelCourse, slot, slots);
                }
            }
        }
    }
}
