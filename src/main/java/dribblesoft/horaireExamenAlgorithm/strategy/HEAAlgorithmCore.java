package dribblesoft.horaireExamenAlgorithm.strategy;

import dribblesoft.DataRepresntation.horaireExamen.DayEx;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.horaireExamenAlgorithm.basics.HEACours;
import dribblesoft.horaireExamenAlgorithm.basics.HEAJournee;
import dribblesoft.horaireExamenAlgorithm.heavyComponents.HEAClasse;
import dribblesoft.horaireExamenAlgorithm.heavyComponents.HEAClassesSet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;

public class HEAAlgorithmCore {
    private final HEAClassesSet classesSet;

    public HEAAlgorithmCore(int semester) throws DatabaseAccessException, TriggerException {
        this.classesSet = HEAClassesSet.getInstance(semester);
    }

    public void process() {
        this.processCourses(this.classesSet.getBlocusCourses(), this::placeBlocusCourse);
        this.processCourses(this.classesSet.getMajorCourses(), this::placeSimpleCourse);
        this.processCourses(this.classesSet.getMinorCourses(), this::placeMinorCourse);
    }

    private void processCourses(HashSet<HEACours> hashSet, CoursePlacer placer) {
        ArrayList<HEACours> shuffled = new ArrayList<>(hashSet);
        Collections.shuffle(shuffled);
        for (HEACours cours : shuffled) {
            if (!cours.getECours().isParallele() || cours.isPlaced()) continue;
            placer.place(cours, true);
            System.out.println("Placed : cours " + cours.getECours().getId() + " journee " + cours.getLocation().getDayEx().getDate());
        }
        for (HEACours cours : shuffled) {
            if (cours.isPlaced()) continue;
            placer.place(cours, false);
            System.out.println("Placed : cours " + cours.getECours().getId() + " journee " + cours.getLocation().getDayEx().getDate());
        }
    }

    private void placeBlocusCourse(HEACours cours, boolean checkParallele) {
        HEAClasse classe = this.classesSet.getClassesMap().get(cours.getECours().getClasse());
        ArrayList<Map.Entry<DayEx, HEAJournee>> jours = new ArrayList<>(classe.getListJournees().entrySet());
        int i = 0;
        while (i < jours.size() - 1) {
            Map.Entry<DayEx, HEAJournee> currentEntry = jours.get(i);
            Map.Entry<DayEx, HEAJournee> nextEntry = jours.get(i + 1);
            HEAJournee current = currentEntry.getValue();
            HEAJournee next = nextEntry.getValue();
            DayEx nextKey = nextEntry.getKey();
            if (current.getDayEx().isBlocus() &&
                    next.getDayEx().isDisponibility() &&
                    !next.getDayEx().isBlocus() &&
                    ((checkParallele && this.isJourneeDisponiblePourToutesClasses(nextKey, cours)) ||
                            (!checkParallele && next.getListCours().isEmpty()))) {
                cours.getLocation().setLocation(next.getDayEx(), 1);
                break;
            }
            ++i;
        }
    }

    private void placeSimpleCourse(HEACours cours, boolean checkParallele) {
        HEAClasse classe = this.classesSet.getClassesMap().get(cours.getECours().getClasse());
        for (Map.Entry<DayEx, HEAJournee> entry : classe.getListJournees().entrySet()) {
            HEAJournee journee = entry.getValue();
            DayEx key = entry.getKey();
            if (!journee.getDayEx().isDisponibility() || journee.getDayEx().isBlocus()) continue;
            if ((checkParallele && this.isJourneeDisponiblePourToutesClasses(key, cours)) ||
                    (!checkParallele && journee.getListCours().isEmpty())) {
                cours.getLocation().setLocation(journee.getDayEx(), 1);
                break;
            }
        }
    }

    private void placeMinorCourse(HEACours cours, boolean checkParallele) {
        HEAClasse classe = this.classesSet.getClassesMap().get(cours.getECours().getClasse());
        boolean flag = false;
        for (Map.Entry<DayEx, HEAJournee> entry : classe.getListJournees().entrySet()) {
            HEAJournee journee = entry.getValue();
            DayEx key = entry.getKey();

            if (journee.getDayEx().isDisponibility() && !journee.getDayEx().isBlocus()) {
                if (checkParallele) {
                    if (this.isJourneeDisponiblePourToutesClasses(key, cours)) {
                        cours.getLocation().setLocation(journee.getDayEx(), 1);
                        return;
                    } else if (flag && this.isJourneeDisponiblePourToutesClasses2(key, cours)) {
                        cours.getLocation().setLocation(journee.getDayEx(), 2);
                        return;
                    }
                } else {
                    if (journee.getListCours().isEmpty()) {
                        cours.getLocation().setLocation(journee.getDayEx(), 1);
                        return;
                    }
                    if (!flag && journee.getListCours().size() < 2) {
                        cours.getLocation().setLocation(journee.getDayEx(), 2);
                        return;
                    }
                }
            }

            if (!journee.getDayEx().isBlocus()) continue;
            flag = true;
        }
    }

    private boolean isJourneeDisponiblePourToutesClasses(DayEx jourKey, HEACours cours) {
        ArrayList<Integer> classesIds = cours.getECours().getListClasses();

        for (Integer classId : classesIds) {
            HEAClasse classe = this.classesSet.getClassesMap().get(classId);
            HEAJournee journee = classe.getListJournees().get(jourKey);
            if (journee != null &&
                    journee.getDayEx().isDisponibility() &&
                    !journee.getDayEx().isBlocus() &&
                    journee.getListCours().isEmpty()) {
                continue;
            }
            return false;
        }

        return true;
    }

    private boolean isJourneeDisponiblePourToutesClasses2(DayEx jourKey, HEACours cours){
        ArrayList<Integer> classesIds = cours.getECours().getListClasses();

        for (Integer classId : classesIds) {
            HEAClasse classe = this.classesSet.getClassesMap().get(classId);
            HEAJournee journee = classe.getListJournees().get(jourKey);
            if (journee != null &&
                    journee.getDayEx().isDisponibility() &&
                    !journee.getDayEx().isBlocus() &&
                    journee.getListCours().size() < 2) {
                continue;
            }
            return false;
        }

        return true;
    }

    @FunctionalInterface
    private interface CoursePlacer {
        void place(HEACours cours, boolean checkParallele);
    }
}