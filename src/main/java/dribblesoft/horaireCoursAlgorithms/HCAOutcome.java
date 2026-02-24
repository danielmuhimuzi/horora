package dribblesoft.horaireCoursAlgorithms;

import dribblesoft.DataRepresntation.Horaire_Cours.Day;
import dribblesoft.DataRepresntation.Horaire_Cours.HoraireClasse;
import dribblesoft.DataRepresntation.Horaire_Cours.HoraireProf;
import dribblesoft.DataRepresntation.Horaire_Cours.StructHoraireCours;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.flyWeight.FlyWeight;

import java.util.*;

/**
 * Classe qui analyse les résultats de la génération d'horaire et propose des améliorations
 */
public class HCAOutcome {
    private final HCACourseSet courseSet;

    // Métriques pour les cours
    private final Map<Integer, Map<String, Object>> courseMetrics = new HashMap<>();

    // Métriques pour les enseignants
    private final Map<Integer, Map<String, Object>> teacherMetrics = new HashMap<>();

    // Métriques pour les classes
    private final Map<Integer, Map<String, Object>> classMetrics = new HashMap<>();

    // Métriques pour les troncs communs
    private final Map<Integer, Map<String, Object>> commonCoreMetrics = new HashMap<>();

    // Métriques globales du système
    private final Map<String, Object> globalMetrics = new HashMap<>();

    public HCAOutcome(HCACourseSet courseSet) {
        this.courseSet = courseSet;
    }

    /**
     * Analyse les résultats de la génération d'horaire et collecte des métriques
     * @throws TriggerException si une erreur se produit lors de l'accès aux données
     * @throws DatabaseAccessException si une erreur se produit lors de l'accès aux données
     */
    public void analyze() throws TriggerException, DatabaseAccessException {
        // Vérifier si tous les cours sont placés
        boolean allCoursesPlaced = checkAllCoursesPlaced();
        globalMetrics.put("allCoursesPlaced", allCoursesPlaced);

        // Si tous les cours sont placés, pas besoin d'analyse supplémentaire
        if (allCoursesPlaced) {
            globalMetrics.put("successMessage", "Tous les cours ont été placés avec succès.");
            return;
        }

        // Initialiser les métriques globales
        initGlobalMetrics();

        // Analyser chaque cours non placé
        analyzeUnplacedCourses();

        // Analyser les enseignants
        analyzeTeachers();

        // Analyser les classes
        analyzeClasses();

        // Analyser les troncs communs
        analyzeCommonCores();

        // Calculer les métriques dérivées et les corrélations
        calculateDerivedMetrics();
    }

    /**
     * Vérifie si tous les cours sont placés
     * @return true si tous les cours sont placés, false sinon
     */
    private boolean checkAllCoursesPlaced() {
        for (HCACourse course : courseSet.getAllCourses()) {
            if (!course.isPlacementDone()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Initialise les métriques globales du système
     */
    private void initGlobalMetrics() {
        int totalCourses = courseSet.getAllCourses().size();
        int placedCourses = countPlacedCourses();
        int unplacedCourses = totalCourses - placedCourses;
        double completionRate = totalCourses > 0 ? (double) placedCourses / totalCourses * 100 : 0;

        globalMetrics.put("totalCourses", totalCourses);
        globalMetrics.put("placedCourses", placedCourses);
        globalMetrics.put("unplacedCourses", unplacedCourses);
        globalMetrics.put("completionRate", completionRate);
    }

    /**
     * Analyse les cours non placés et collecte des métriques pour chacun
     */
    private void analyzeUnplacedCourses() {
        for (HCACourse course : courseSet.getAllCourses()) {
            if (!course.isPlacementDone()) {
                Map<String, Object> metrics = new HashMap<>();

                // Métriques de base du cours
                metrics.put("nbrHours", course.getNbrHours());
                metrics.put("nbrHoursCons", course.getNbrHoursCons());
                metrics.put("hourRatio", (double) course.getNbrHoursCons() / course.getNbrHours());
                metrics.put("weight", course.getWeight());
                metrics.put("isCommonCore", course.getCommonCoreId() != 0);
                metrics.put("commonCoreId", course.getCommonCoreId());
                metrics.put("suitableSlotsCount", course.getSuitableSlots().size());
                //metrics.put("properSlotsCount", course.getProperSlots().size());
                //metrics.put("placementProgress", (double) course.getProperSlots().size() / course.getSize() * 100);

                courseMetrics.put(course.getId(), metrics);
            }
        }
    }

    /**
     * Analyse les métriques des enseignants
     * @throws TriggerException si une erreur se produit lors de l'accès aux données
     * @throws DatabaseAccessException si une erreur se produit lors de l'accès aux données
     */
    private void analyzeTeachers() throws TriggerException, DatabaseAccessException {
        // Pour chaque enseignant qui a au moins un cours non placé
        Set<Integer> teachersWithUnplacedCourses = new HashSet<>();

        // Identifier les enseignants avec des cours non placés
        for (HCACourse course : courseSet.getAllCourses()) {
            if (!course.isPlacementDone()) {
                teachersWithUnplacedCourses.add(course.getTeacher());
            }
        }

        // Analyser chaque enseignant problématique
        for (Integer teacherId : teachersWithUnplacedCourses) {
            List<HCACourse> teacherCourses = courseSet.getCoursesPerTeacherMap().get(teacherId);
            if (teacherCourses != null) {
                Map<String, Object> metrics = new HashMap<>();

                // Récupérer l'horaire de l'enseignant
                HoraireProf horaireProf = (HoraireProf) FlyWeight.getFlyWeight(FlyWeight.HORAIRE_PROF).get(teacherId);

                // Métriques de base de l'enseignant
                metrics.put("totalCourses", teacherCourses.size());

                // Compter les cours non placés
                int unplacedCourses = 0;
                int totalHours = 0;
                Map<Integer, Integer> hoursPerCourseConsecutive = new HashMap<>();

                for (HCACourse course : teacherCourses) {
                    if (!course.isPlacementDone()) {
                        unplacedCourses++;
                    }
                    totalHours += course.getNbrHours();

                    // Stocker le nombre d'heures consécutives requises par cours
                    hoursPerCourseConsecutive.put(course.getId(), course.getNbrHoursCons());
                }
                metrics.put("unplacedCourses", unplacedCourses);
                metrics.put("unplacedRate", !teacherCourses.isEmpty() ? (double) unplacedCourses / teacherCourses.size() * 100 : 0);
                metrics.put("totalHours", totalHours);
                metrics.put("hoursPerCourseConsecutive", hoursPerCourseConsecutive);

                // Analyser la structure horaire pour obtenir le maximum théorique d'heures par jour
                StructHoraireCours profStruct = horaireProf.getStruct();
                Map<Integer, Integer> maxDailyHours = new HashMap<>();
                maxDailyHours.put(1, profStruct.getLundi().getValeur());
                maxDailyHours.put(2, profStruct.getMardi().getValeur());
                maxDailyHours.put(3, profStruct.getMercredi().getValeur());
                maxDailyHours.put(4, profStruct.getJeudi().getValeur());
                maxDailyHours.put(5, profStruct.getVendredi().getValeur());
                if(profStruct.isSamediDisponible())
                    maxDailyHours.put(6, profStruct.getSamedi().getValeur());
                metrics.put("maxDailyHours", maxDailyHours);

                // Calculer le nombre d'heures réellement disponibles en analysant le kernel
                Map<Integer, Integer> actualDailyHours = new HashMap<>();
                Map<Integer, List<Integer>> availableHoursPerDay = new HashMap<>();

                // Pour chaque jour de la semaine (1-6)
                for (int day = 1; day <= 6; day++) {
                    // Vérifier si le jour existe dans le kernel
                    // Convertir day (1-6) en index basé sur zéro (0-5) pour accéder au tableau
                    int dayIndex = day - 1;
                    if (horaireProf.getKernel().getChildren().size() > dayIndex) {
                        Day dayComponent = horaireProf.getKernel().getDay(dayIndex);

                        if (dayComponent != null && dayComponent.isDisponible()) {
                            int availableHours = 0;
                            List<Integer> availableHoursList = new ArrayList<>();

                            // Compter les heures disponibles dans ce jour
                            for (int hour = 0; hour < dayComponent.getChildren().size(); hour++) {
                                if (dayComponent.getHour(hour).isDisponible() && !dayComponent.getHour(hour).isFull()) {
                                    availableHours++;
                                    availableHoursList.add(hour);
                                }
                            }

                            actualDailyHours.put(day, availableHours);
                            availableHoursPerDay.put(day, availableHoursList);
                        } else {
                            actualDailyHours.put(day, 0);
                            availableHoursPerDay.put(day, new ArrayList<>());
                        }
                    } else {
                        actualDailyHours.put(day, 0);
                        availableHoursPerDay.put(day, new ArrayList<>());
                    }
                }

                metrics.put("actualDailyHours", actualDailyHours);
                metrics.put("availableHoursPerDay", availableHoursPerDay);

                // Analyser la disponibilité pour des heures consécutives
                Map<Integer, Map<Integer, Integer>> consecutiveAvailabilityByDay = new HashMap<>();

                for (int day = 1; day <= 6; day++) {
                    List<Integer> availableHours = availableHoursPerDay.get(day);
                    Map<Integer, Integer> maxConsecutive = new HashMap<>();

                    // Pour chaque taille de bloc d'heures consécutives demandée
                    for (int consecSize : hoursPerCourseConsecutive.values()) {
                        int maxBlocks = 0;

                        if (availableHours.size() >= consecSize) {
                            // Compter combien de blocs de taille consecSize sont disponibles
                            for (int i = 0; i <= availableHours.size() - consecSize; i++) {
                                boolean isConsecutive = true;

                                // Vérifier si les heures forment un bloc consécutif
                                for (int j = 0; j < consecSize - 1; j++) {
                                    // Vérifie si l'heure suivante est consécutive à l'heure actuelle
                                    if (availableHours.get(i + j + 1) - availableHours.get(i + j) != 1) {
                                        isConsecutive = false;
                                        break;
                                    }
                                }

                                if (isConsecutive) {
                                    maxBlocks++;
                                }
                            }
                        }

                        maxConsecutive.put(consecSize, maxBlocks);
                    }

                    consecutiveAvailabilityByDay.put(day, maxConsecutive);
                }

                metrics.put("consecutiveAvailabilityByDay", consecutiveAvailabilityByDay);

                // Calculer le total réel de disponibilité
                int totalAvailableHours = actualDailyHours.values().stream().mapToInt(Integer::intValue).sum();
                metrics.put("totalAvailableHours", totalAvailableHours);

                // Calculer le taux d'occupation réel
                double occupationRate = totalAvailableHours > 0 ? (double) totalHours / totalAvailableHours * 100 : 0;
                metrics.put("occupationRate", occupationRate);

                // Stocker les métriques
                teacherMetrics.put(teacherId, metrics);
            }
        }
    }

    /**
     * Analyse les métriques des classes
     * @throws TriggerException si une erreur se produit lors de l'accès aux données
     * @throws DatabaseAccessException si une erreur se produit lors de l'accès aux données
     */
    private void analyzeClasses() throws TriggerException, DatabaseAccessException {
        // Pour chaque classe qui a au moins un cours non placé
        Set<Integer> classesWithUnplacedCourses = new HashSet<>();

        // Identifier les classes avec des cours non placés
        for (HCACourse course : courseSet.getAllCourses()) {
            if (!course.isPlacementDone()) {
                classesWithUnplacedCourses.add(course.getClasse());
            }
        }

        // Analyser chaque classe problématique
        for (Integer classId : classesWithUnplacedCourses) {
            List<HCACourse> classCourses = courseSet.getCoursesPerClassMap().get(classId);
            if (classCourses != null) {
                Map<String, Object> metrics = new HashMap<>();

                // Récupérer la structure horaire de la classe
                HoraireClasse horaireClasse = (HoraireClasse) FlyWeight.getFlyWeight(FlyWeight.HORAIRE_CLASSE).get(classId);
                StructHoraireCours classStruct = horaireClasse.getStruct();

                // Métriques de base de la classe
                metrics.put("totalCourses", classCourses.size());

                // Compter les cours non placés
                int unplacedCourses = 0;
                int totalHours = 0;
                for (HCACourse course : classCourses) {
                    if (!course.isPlacementDone()) {
                        unplacedCourses++;
                    }
                    totalHours += course.getNbrHours();
                }
                metrics.put("unplacedCourses", unplacedCourses);
                metrics.put("unplacedRate", !classCourses.isEmpty() ? (double) unplacedCourses / classCourses.size() * 100 : 0);
                metrics.put("totalHours", totalHours);

                // Analyser la structure horaire
                metrics.put("nbrHAvp", classStruct.getNbrHAvp().getValeur());
                metrics.put("nbrHApp", classStruct.getNbrHApp().getValeur());
                metrics.put("nbrHSupp", classStruct.getNbrHSupp().getValeur());

                // Analyser la disponibilité par jour
                Map<Integer, Integer> dailyAvailability = new HashMap<>();
                dailyAvailability.put(1, classStruct.getLundi().getValeur());
                dailyAvailability.put(2, classStruct.getMardi().getValeur());
                dailyAvailability.put(3, classStruct.getMercredi().getValeur());
                dailyAvailability.put(4, classStruct.getJeudi().getValeur());
                dailyAvailability.put(5, classStruct.getVendredi().getValeur());
                dailyAvailability.put(6, classStruct.getSamedi().getValeur());

                // Calculer le total de disponibilité
                int totalAvailableHours = dailyAvailability.values().stream().mapToInt(Integer::intValue).sum();
                metrics.put("totalAvailableHours", totalAvailableHours);
                metrics.put("dailyAvailability", dailyAvailability);

                // Calculer le taux de remplissage
                double fillRate = totalAvailableHours > 0 ? (double) totalHours / totalAvailableHours * 100 : 0;
                metrics.put("fillRate", fillRate);

                // Stocker les métriques
                classMetrics.put(classId, metrics);
            }
        }
    }

    /**
     * Analyse les métriques des troncs communs
     */
    private void analyzeCommonCores() {
        // Pour chaque tronc commun qui a au moins un cours non placé
        Set<Integer> commonCoresWithUnplacedCourses = new HashSet<>();

        // Identifier les troncs communs avec des cours non placés
        for (HCACourse course : courseSet.getAllCourses()) {
            if (!course.isPlacementDone() && course.getCommonCoreId() != 0) {
                commonCoresWithUnplacedCourses.add(course.getCommonCoreId());
            }
        }


    }

    /**
     * Calcule des métriques dérivées et des corrélations entre différentes métriques
     */
    private void calculateDerivedMetrics() {
        // Identifier les enseignants surchargés
        List<Integer> overloadedTeachers = new ArrayList<>();
        for (Map.Entry<Integer, Map<String, Object>> entry : teacherMetrics.entrySet()) {
            int teacherId = entry.getKey();
            Map<String, Object> metrics = entry.getValue();

            double occupationRate = (double) metrics.get("occupationRate");
            int unplacedCourses = (int) metrics.get("unplacedCourses");

            // Un enseignant avec un taux d'occupation élevé et des cours non placés est surchargé
            if (occupationRate > 80 && unplacedCourses > 0) {
                overloadedTeachers.add(teacherId);
            }
        }
        globalMetrics.put("overloadedTeachers", overloadedTeachers);

        // Identifier les classes avec des problèmes de capacité
        List<Integer> problematicClasses = new ArrayList<>();
        for (Map.Entry<Integer, Map<String, Object>> entry : classMetrics.entrySet()) {
            int classId = entry.getKey();
            Map<String, Object> metrics = entry.getValue();

            int totalHours = (int) metrics.get("totalHours");
            int totalAvailableHours = (int) metrics.get("totalAvailableHours");
            int unplacedCourses = (int) metrics.get("unplacedCourses");

            // Une classe est problématique si le nombre d'heures total dépasse sa capacité
            // ou si elle a des cours non placés malgré une capacité suffisante (contraintes de temps)
            if (totalHours > totalAvailableHours || unplacedCourses > 0) {
                problematicClasses.add(classId);
            }
        }
        globalMetrics.put("problematicClasses", problematicClasses);

        // Identifier les troncs communs problématiques
        List<Integer> problematicCommonCores = new ArrayList<>();
        for (Map.Entry<Integer, Map<String, Object>> entry : commonCoreMetrics.entrySet()) {
            int commonCoreId = entry.getKey();
            Map<String, Object> metrics = entry.getValue();

            int involvedClassesCount = (int) metrics.get("involvedClassesCount");
            int unplacedCourses = (int) metrics.get("unplacedCourses");

            // Un tronc commun avec beaucoup de classes impliquées et des cours non placés est problématique
            if (involvedClassesCount >= 3 && unplacedCourses > 0) {
                problematicCommonCores.add(commonCoreId);
            }
        }
        globalMetrics.put("problematicCommonCores", problematicCommonCores);
    }

    /**
     * Compte le nombre de cours qui ont été placés avec succès
     * @return Le nombre de cours placés
     */
    private int countPlacedCourses() {
        int count = 0;
        for (HCACourse course : courseSet.getAllCourses()) {
            if (course.isPlacementDone()) {
                count++;
            }
        }
        return count;
    }

    /**
     * Génère un rapport d'analyse complet sur les résultats de la génération d'horaire
     * @return Le rapport d'analyse sous forme de chaîne de caractères
     */
    public String generateReport() {
        StringBuilder report = new StringBuilder();
        report.append("=== RAPPORT D'ANALYSE DE L'HORAIRE ===\n\n");

        // Si les métriques n'ont pas encore été calculées, le faire maintenant
        if (globalMetrics.isEmpty()) {
            try {
                analyze();
            } catch (Exception e) {
                return "Erreur lors de l'analyse: " + e.getMessage();
            }
        }

        // Vérifier si tous les cours sont placés
        if ((boolean) globalMetrics.getOrDefault("allCoursesPlaced", false)) {
            report.append("FÉLICITATIONS! Tous les cours ont été placés avec succès.\n");
            return report.toString();
        }

        // Statistiques générales
        report.append("Statistiques générales:\n");
        report.append("- Cours total: ").append(globalMetrics.get("totalCourses")).append("\n");
        report.append("- Cours placés: ").append(globalMetrics.get("placedCourses"))
              .append(" (").append(String.format("%.2f", (double)globalMetrics.get("completionRate"))).append("%)\n");
        report.append("- Cours non placés: ").append(globalMetrics.get("unplacedCourses")).append("\n\n");

        // Analyse des problèmes
        report.append("=== ANALYSE DES PROBLÈMES ===\n\n");

        // Problèmes d'enseignants
        @SuppressWarnings("unchecked")
        List<Integer> overloadedTeachers = (List<Integer>) globalMetrics.getOrDefault("overloadedTeachers", Collections.emptyList());
        if (!overloadedTeachers.isEmpty()) {
            report.append("Problèmes liés aux enseignants:\n");
            for (Integer teacherId : overloadedTeachers) {
                Map<String, Object> metrics = teacherMetrics.get(teacherId);
                report.append("- Enseignant ID ").append(teacherId)
                      .append(": ").append(metrics.get("unplacedCourses"))
                      .append(" cours non placés, taux d'occupation: ")
                      .append(String.format("%.2f", (double)metrics.get("occupationRate")))
                      .append("%\n");
            }
            report.append("\n");
        }

        // Problèmes de classes
        @SuppressWarnings("unchecked")
        List<Integer> problematicClasses = (List<Integer>) globalMetrics.getOrDefault("problematicClasses", Collections.emptyList());
        if (!problematicClasses.isEmpty()) {
            report.append("Problèmes liés aux classes:\n");
            for (Integer classId : problematicClasses) {
                Map<String, Object> metrics = classMetrics.get(classId);
                report.append("- Classe ID ").append(classId)
                      .append(": ").append(metrics.get("unplacedCourses"))
                      .append(" cours non placés, taux de remplissage: ")
                      .append(String.format("%.2f", (double)metrics.get("fillRate")))
                      .append("%\n");
            }
            report.append("\n");
        }

        // Problèmes de troncs communs
        @SuppressWarnings("unchecked")
        List<Integer> problematicCommonCores = (List<Integer>) globalMetrics.getOrDefault("problematicCommonCores", Collections.emptyList());
        if (!problematicCommonCores.isEmpty()) {
            report.append("Problèmes liés aux troncs communs:\n");
            for (Integer commonCoreId : problematicCommonCores) {
                Map<String, Object> metrics = commonCoreMetrics.get(commonCoreId);
                report.append("- Tronc commun ID ").append(commonCoreId)
                      .append(": ").append(metrics.get("unplacedCourses"))
                      .append(" cours non placés, ")
                      .append(metrics.get("involvedClassesCount"))
                      .append(" classes impliquées\n");
            }
            report.append("\n");
        }

        // Recommandations
        report.append("=== RECOMMANDATIONS ===\n\n");
        List<String> recommendations = generateRecommendations();
        for (int i = 0; i < recommendations.size(); i++) {
            report.append(i + 1).append(". ").append(recommendations.get(i)).append("\n");
        }

        return report.toString();
    }

    /**
     * Génère des recommandations basées sur les analyses
     * @return Liste de recommandations
     */
    private List<String> generateRecommendations() {
        List<String> recommendations = new ArrayList<>();

        // Recommandations basées sur les enseignants surchargés
        @SuppressWarnings("unchecked")
        List<Integer> overloadedTeachers = (List<Integer>) globalMetrics.getOrDefault("overloadedTeachers", Collections.emptyList());
        if (!overloadedTeachers.isEmpty()) {
            int worstTeacherId = overloadedTeachers.get(0);
            Map<String, Object> metrics = teacherMetrics.get(worstTeacherId);
            double occupationRate = (double) metrics.get("occupationRate");

            recommendations.add(String.format("Envisager d'ajouter un enseignant supplémentaire pour alléger la charge de l'enseignant ID %d (taux d'occupation: %.2f%%)",
                    worstTeacherId, occupationRate));

            recommendations.add("Réduire les créneaux d'indisponibilité des enseignants surchargés");
        }

        // Recommandations basées sur les troncs communs problématiques
        @SuppressWarnings("unchecked")
        List<Integer> problematicCommonCores = (List<Integer>) globalMetrics.getOrDefault("problematicCommonCores", Collections.emptyList());
        if (!problematicCommonCores.isEmpty()) {
            int worstCommonCoreId = problematicCommonCores.get(0);
            Map<String, Object> metrics = commonCoreMetrics.get(worstCommonCoreId);
            int involvedClassesCount = (int) metrics.get("involvedClassesCount");

            recommendations.add(String.format("Réduire le nombre de classes partageant le tronc commun ID %d (actuellement %d classes)",
                    worstCommonCoreId, involvedClassesCount));
        }

        // Recommandations basées sur les classes problématiques
        @SuppressWarnings("unchecked")
        List<Integer> problematicClasses = (List<Integer>) globalMetrics.getOrDefault("problematicClasses", Collections.emptyList());
        if (!problematicClasses.isEmpty()) {
            int worstClassId = problematicClasses.get(0);

            recommendations.add(String.format("Revoir la structure horaire de la classe ID %d pour augmenter sa flexibilité",
                    worstClassId));

            recommendations.add("Envisager d'augmenter le nombre d'heures disponibles pour certaines journées dans les classes problématiques");
        }

        // Recommandations générales
        recommendations.add("Vérifier s'il est possible d'assouplir les contraintes d'heures consécutives pour certains cours");

        return recommendations;
    }

    // Méthodes d'accès aux métriques

    public Map<String, Object> getGlobalMetrics() {
        return globalMetrics;
    }

    public Map<Integer, Map<String, Object>> getCourseMetrics() {
        return courseMetrics;
    }

    public Map<Integer, Map<String, Object>> getTeacherMetrics() {
        return teacherMetrics;
    }

    public Map<Integer, Map<String, Object>> getClassMetrics() {
        return classMetrics;
    }

    public Map<Integer, Map<String, Object>> getCommonCoreMetrics() {
        return commonCoreMetrics;
    }
}
