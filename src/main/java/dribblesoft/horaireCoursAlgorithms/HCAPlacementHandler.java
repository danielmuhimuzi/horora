package dribblesoft.horaireCoursAlgorithms;

import java.util.*;

public class HCAPlacementHandler {
    private final HCACourseSet courseSet;
    private HCASignalHandler signalHandler;

    /**
     * Constructeur pour le gestionnaire de placement de cours
     *
     * @param courseSet L'ensemble de cours à manipuler
     * @param signalHandler Le gestionnaire de signaux pour les notifications
     */
    public HCAPlacementHandler(HCACourseSet courseSet, HCASignalHandler signalHandler) {
        this.courseSet = courseSet;
        this.signalHandler = signalHandler;
    }

    /**
     * Place un cours en utilisant la stratégie appropriée selon qu'il appartient à un tronc commun ou non
     *
     * @param course Le cours à placer
     * @return true si le placement a réussi, false sinon
     */
    public boolean place(HCACourse course) {
        HCASlot slot = null;

        // Essayer d'abord le placement simple
        slot = retrieveSlotForSimplePlacement(course);

        if (slot == null) {
            // Si le placement simple échoue, essayer le placement complexe
            slot = retrieveSlotForComplexPlacement(course);

            if (slot != null) {
                // Pour le placement complexe, supprimer d'abord les cours qui se chevauchent
                unplaceIfTraverse(slot, course);
            }
        }

        // Si un slot a été trouvé, placer le cours et notifier le gestionnaire de signaux
        if (slot != null) {
            course.place(slot);

            //signalHandler.notifyPlacement(course, slot);
            return true;
        }

        // Aucun slot disponible n'a été trouvé
        return false;
    }

    private HCASlot retrieveSlotForSimplePlacement(HCACourse course) {
        for (HCASlot slot : course.getSuitableSlots()) {
            // Retourner le premier slot libre trouvé
            if (slot.isFree()) {
                return slot;
            }
        }
        // Aucun slot libre n'a été trouvé
        return null;
    }


    private HCASlot retrieveSlotForComplexPlacement(HCACourse course) {
        // Copier la liste des slots adaptés dans une nouvelle liste
        List<HCASlot> sortedSlots = new ArrayList<>(course.getSuitableSlots());

        // Shuffle before sorting to ensure randomness in case of equal weights
        Collections.shuffle(sortedSlots);

        // Trier la liste en utilisant la méthode compareUsingWeight avec une probabilité de 90%
        // Dans 10% des cas, on saute l'étape de tri
        if (Math.random() <= 0.90) {
            sortedSlots.sort(HCASlot::compareUsingWeight);
        }

        // Retourner le slot avec le poids le plus faible (premier élément après tri)
        return sortedSlots.get(0);
    }

    private void unplaceIfTraverse(HCASlot slot, HCACourse course) {
        // Vérifier et supprimer les slots qui se chevauchent avec le slot donné dans tous les cours du même enseignant
        unplaceIfTraverseTeacher(slot, course);

        // Vérifier et supprimer les slots qui se chevauchent avec le slot donné dans tous les cours de la même classe
        unplaceIfTraverseClass(slot, course);
    }

    /**
     * Vérifie et supprime les slots qui se chevauchent avec le slot donné dans tous les cours du même enseignant
     *
     * @param slot Le slot à vérifier
     * @param course Le cours auquel appartient le slot
     */
    private void unplaceIfTraverseTeacher(HCASlot slot, HCACourse course) {
        // Récupérer la liste des cours du même enseignant
        List<HCACourse> teacherCourses = courseSet.getCoursesPerTeacherMap().get(course.getTeacher());

        if (teacherCourses != null) {
            // Pour chaque cours du même enseignant
            for (HCACourse teacherCourse : teacherCourses) {
                // Créer une copie de properSlots pour éviter ConcurrentModificationException
                HCASlot properSlot = teacherCourse.getProperSlot();

                if(properSlot != null && properSlot.traverse(slot)){
                    teacherCourse.place(null);
                }
            }
        }
    }

    /**
     * Vérifie et supprime les slots qui se chevauchent avec le slot donné dans tous les cours de la même classe
     * Si le cours appartient à un tronc commun, vérifie pour toutes les classes du tronc commun
     *
     * @param slot Le slot à vérifier
     * @param course Le cours auquel appartient le slot
     */
    private void unplaceIfTraverseClass(HCASlot slot, HCACourse course) {
        for (int idCl : course.getListClasses()) {
            // Traiter chaque classe du tronc commun
            unplaceClassSlots(slot, course, idCl);
        }

    }

    /**
     * Méthode auxiliaire pour supprimer les slots qui se chevauchent pour une classe spécifique
     *
     * @param slot Le slot à vérifier
     * @param course Le cours dont la classe est à vérifier
     */
    private void unplaceClassSlots(HCASlot slot, HCACourse course, int idCl) {
        // Récupérer la liste des cours de la classe
        List<HCACourse> classCourses = courseSet.getCoursesPerClassMap().get(idCl);

        if (classCourses != null) {
            // Pour chaque cours de la classe
            for (HCACourse classCourse : classCourses) {
                HCASlot properSlot = classCourse.getProperSlot();

                if(properSlot != null && properSlot.traverse(slot)){
                    classCourse.place(null);
                }
            }
        }
    }

    public HCASignalHandler getSignalHandler() {
        return signalHandler;
    }

    public void setSignalHandler(HCASignalHandler signalHandler) {
        this.signalHandler = signalHandler;
    }
}
