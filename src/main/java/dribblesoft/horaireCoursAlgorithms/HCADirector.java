package dribblesoft.horaireCoursAlgorithms;

import dribblesoft.DataRepresntation.DataModel.*;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.flyWeight.FlyWeight;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class HCADirector {
    private final HCACourseSet courseSet;
    private final HCACourseBuilder courseBuilder;
    private final HCAPlacementHandler placementHandler;
    private final HCAOutcome outcome;
    private final HCAConversionHandler conversionHandler;

    public HCADirector() throws TriggerException, DatabaseAccessException {
        this.courseSet = new HCACourseSet();
        this.courseBuilder = new HCACourseBuilder(this.courseSet);
        this.outcome = new HCAOutcome(this.courseSet);
        this.conversionHandler = new HCAConversionHandler(this.courseSet);
        HCASignalHandler signalHandler = new HCASignalHandler(this.courseSet);
        this.placementHandler = new HCAPlacementHandler(this.courseSet, signalHandler);
        this.courseBuilder.setSignalHandler(signalHandler);

        this.buildCourses();
    }

    private void buildCourses() throws TriggerException, DatabaseAccessException {
        for(BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.COURS).getValues()){
            courseBuilder.buildCourse((Cours) base);
        }

        courseBuilder.linkSlots();
    }

    public void createSchedule() throws TriggerException, DatabaseAccessException {
        // 1. Placer tous les HCACourse dans une liste et appliquer l'algorithme shuffle
        List<HCACourse> courses = new ArrayList<>(courseSet.getAllCourses());
        Collections.shuffle(courses);
        courses.sort(Comparator.reverseOrder());

        // Définir une limite de temps de 15 minutes (900000 ms)
        long startTime = System.currentTimeMillis();
        long timeLimit = 600000; // 20 minutes en millisecondes

        int iteration = 0;

        // Boucle principale - continue jusqu'à ce que tous les cours soient placés ou que le temps soit écoulé
        while (true) {
            iteration++;

            // Vérifier si la limite de temps est atteinte
            long currentTime = System.currentTimeMillis();
            long elapsedTime = currentTime - startTime;
            if (elapsedTime >= timeLimit) {
                break; // Limite de temps atteinte, on sort de la boucle
            }

            // On suppose que tous les cours sont placés jusqu'à preuve du contraire
            boolean allCoursesPlaced = true;

            // 2. Itérer sur la liste pour placer les cours
            for (HCACourse course : courses) {
                // Vérifier si le cours n'est pas encore entièrement placé
                if (!course.isPlacementDone()) {
                    // Le cours n'est pas entièrement placé, on essaie de le placer
                    placementHandler.place(course);
                }
            }

            for (HCACourse course : courses) {
                if(!course.isPlacementDone()){
                    allCoursesPlaced = false;
                    break;
                }
            }

            // 3. Si tous les cours sont entièrement placés, on sort de la boucle
            if (allCoursesPlaced) {
                break;
            }
        }
    }

    public void convertToSchedule() throws TriggerException, DatabaseAccessException {
        conversionHandler.convertAllCourses();
    }

    public String getOutcomeReport() throws TriggerException, DatabaseAccessException {
        this.outcome.analyze();
        return this.outcome.generateReport();
    }

    public HCACourseSet getCourseSet() {
        return courseSet;
    }

    public boolean isTerminated() {
        for(HCACourse course : courseSet.getAllCourses()) {
            if (!course.isPlacementDone()) {
                return false; // Si au moins un cours n'est pas placé, l'algorithme n'est pas terminé
            }
        }
        return true; // Tous les cours sont placés, l'algorithme est terminé
    }
}
