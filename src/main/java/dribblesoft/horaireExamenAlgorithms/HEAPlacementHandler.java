package dribblesoft.horaireExamenAlgorithms;

import java.util.List;

public class HEAPlacementHandler {
    private final HEACourseSet courseSet;
    private final HEASignalHandler signalHandler;

    public HEAPlacementHandler(HEACourseSet courseSet, HEASignalHandler signalHandler) {
        this.courseSet = courseSet;
        this.signalHandler = signalHandler;
    }

    public void placeCourse(HEACourse course) {
        if(course.getParallelId() != 0) {
            placeParallelCourse(course);
        } else {
            placeSimpleCourse(course);
        }
    }

    public void placeSimpleCourse(HEACourse course){
        for(HEASlot slot : course.getSuitableSlots()) {
            if (slot.isFree() && slot.getIndice() == 1) {
                course.setSlot(slot);
                signalHandler.notifyPlacement(course, slot);
                return; // Exit after placing the course
            }
        }

        for(HEASlot slot : course.getSuitableSlots()) {
            if (slot.isFree()) {
                course.setSlot(slot);
                signalHandler.notifyPlacement(course, slot);
                return; // Exit after placing the course
            }
        }
    }

    public void placeParallelCourse(HEACourse course) {
        HEASlot slot = retriveSlotForParallelCourse(course);

        if (slot != null) {
            List<HEACourse> parallelCourses = courseSet.getCoursesParallelMap().get(course.getParallelId());

            for(HEACourse parallelCourse : parallelCourses) {
                for (HEASlot otherSlot : parallelCourse.getSuitableSlots()) {
                    if (otherSlot.matches(slot)) {
                        parallelCourse.setSlot(otherSlot);
                    }
                }

                signalHandler.notifyPlacement(course, slot);
            }
        }
    }

    public HEASlot retriveSlotForParallelCourse(HEACourse course) {
        for (HEASlot slot : course.getSuitableSlots()) {
            if (slot.isFree() && slot.getIndice() == 1) {
                if(checkParallelSlot(course, slot)){
                    return slot;
                }
            }
        }

        for (HEASlot slot : course.getSuitableSlots()) {
            if (slot.isFree() && slot.getIndice() == 2) {
                if(checkParallelSlot(course, slot)){
                    return slot;
                }
            }
        }

        return null; // No free slot found
    }

    private boolean checkParallelSlot(HEACourse course, HEASlot slot) {
        List<HEACourse> parallelCourses = courseSet.getCoursesParallelMap().get(course.getParallelId());
        boolean slotCompatibleWithAll = true;

        // Vérifier la compatibilité avec tous les autres cours du tronc commun
        for (HEACourse parallelCourse : parallelCourses) {
            // Ne pas vérifier le cours actuel
            if (parallelCourse.getId() == course.getId()) {
                continue;
            }

            // Chercher un slot correspondant dans les slots du cours du tronc commun
            boolean foundMatchingSlot = false;
            for (HEASlot otherSlot : parallelCourse.getSuitableSlots()) {
                if (otherSlot.matches(slot) && otherSlot.isFree()) {
                    foundMatchingSlot = true;
                    break;
                }
            }

            // Si aucun slot correspondant n'a été trouvé, ce slot n'est pas compatible
            if (!foundMatchingSlot) {
                slotCompatibleWithAll = false;
                break;
            }
        }

        return slotCompatibleWithAll;
    }
}
