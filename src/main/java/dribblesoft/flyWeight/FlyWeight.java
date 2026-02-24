package dribblesoft.flyWeight;

import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.SplashScreen;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import javafx.application.Platform;

import java.util.HashMap;

public class FlyWeight {
    private final HashMap<Integer, FlyWeightBase> track = new HashMap<>();

    public static final int COURS = 1;
    public static final int CLASSE = 2;
    public static final int PROF = 3;
    public static final int HORAIRE_CLASSE = 4;
    public static final int HORAIRE_PROF = 5;
    public static final int TRONC_COMMUN = 6;
    public static final int PARALLELE = 7;
    public static final int HORAIRE_EX_CL_S1 = 8;
    public static final int HORAIRE_EX_CL_S2 = 9;
    public static final int HORAIRE_EX_PR_S1 = 10;
    public static final int HORAIRE_EX_PR_S2 = 11;
    public static final int SALLE_EX = 12;
    public static final int HORAIRE_EX_SURV_SALLE1 = 13;
    public static final int HORAIRE_EX_SURV_SALLE2 = 14;
    public static final int HORAIRE_EX_SURV_SURV1 = 15;
    public static final int HORAIRE_EX_SURV_SURV2 = 16;
    public static final int ELEVE = 17;
    public static final int ASS_PLACES_SALLE = 18;
    public static final int ASS_PLACES_CLASSE = 19;
    public static final int DISPATCHER_S1 = 20;
    public static final int DISPATCHER_S2 = 21;
    public static final int OPTION = 22;
    public static final int STRUCT_HORAIRE_COURS = 23;
    public static final int SURVEILLANTS = 24;
    public static final int STRUCT_HORAIRE_EX1 = 25;
    public static final int STRUCT_HORAIRE_EX2 = 26;

    private static FlyWeight instance;

    private FlyWeight() throws DatabaseAccessException, TriggerException {
        this.track.put(COURS, FlyWeightCours.getInstance());
        this.track.put(CLASSE, FlyWeightClasse.getInstance());
        this.track.put(PROF, FlyWeightProf.getInstance());
        this.track.put(ELEVE, FlyWeightEleve.getInstance());
        this.track.put(HORAIRE_CLASSE, FlyWeightHoraireClasse.getInstance());
        this.track.put(HORAIRE_PROF, FlyWeightHoraireProf.getInstance());
        this.track.put(TRONC_COMMUN, FlyWeightTroncCommun.getInstance());
        this.track.put(PARALLELE, FlyWeightParallele.getInstance());
        this.track.put(HORAIRE_EX_CL_S1, FlyWeightHoraireExClS1.getInstance());
        this.track.put(HORAIRE_EX_CL_S2, FlyWeightHoraireExClS2.getInstance());
        this.track.put(HORAIRE_EX_PR_S1, FlyWeightHoraireExPrS1.getInstance());
        this.track.put(HORAIRE_EX_PR_S2, FlyWeightHoraireExPrS2.getInstance());
        this.track.put(SALLE_EX, FlyWeightSalleExamen.getInstance());
        this.track.put(HORAIRE_EX_SURV_SALLE1, FlyWeightHorSurvExSalleS1.getInstance());
        this.track.put(HORAIRE_EX_SURV_SALLE2, FlyWeightHorSurvExSalleS2.getInstance());
        this.track.put(HORAIRE_EX_SURV_SURV1, FlyWeightHorSurvExSurveillantS1.getInstance());
        this.track.put(HORAIRE_EX_SURV_SURV2, FlyWeightHorSurvExSurveillantS2.getInstance());
        this.track.put(ASS_PLACES_SALLE, FlyWeightAssPlSalle.getInstance());
        this.track.put(ASS_PLACES_CLASSE, FlyWeightAssPlClasse.getInstance());
        this.track.put(DISPATCHER_S1, FlyWeightDispatchS1.getInstance());
        this.track.put(DISPATCHER_S2, FlyWeightDispatchS2.getInstance());
        this.track.put(OPTION, FlyWeightOption.getInstance());
        this.track.put(STRUCT_HORAIRE_COURS, FlyWeightStructHoraireCours.getInstance());
        this.track.put(SURVEILLANTS, FlyWeightSurveillants.getInstance());
        this.track.put(STRUCT_HORAIRE_EX1, FlyWeightStructHorExS1.getInstance());
        this.track.put(STRUCT_HORAIRE_EX2, FlyWeightStructHorExS2.getInstance());
    }

    public static FlyWeightBase getFlyWeight(int key) throws DatabaseAccessException, TriggerException {
        if (instance == null) {
            instance = new FlyWeight();
        }
        return instance.track.get(key);
    }

    public static void initializeAll(SplashScreen splashScreen) throws DatabaseAccessException, TriggerException {
        try {
            if (instance == null) {
                instance = new FlyWeight();
            }

            try {
                // Initialisation de la progression à 0
                if (splashScreen != null) {
                    Platform.runLater(() -> splashScreen.updateProgress(0.05));

                    // Wait a moment to ensure progress is shown
                    Thread.sleep(100);
                }

                // Calculer le nombre total d'éléments à charger
                int totalItems = instance.track.size();
                int currentItem = 0;

                // Obtenir les clés triées pour un chargement ordonné
                Integer[] keys = instance.track.keySet().toArray(new Integer[0]);

                // Rafraîchir chaque FlyWeight et mettre à jour la progression graduellement
                for (Integer key : keys) {
                    try {
                        FlyWeightBase fw = instance.track.get(key);

                        // Début du chargement de cet élément - montrer la progression
                        if (splashScreen != null) {
                            final double finalStartProgress = 0.05 + 0.90 * ((double) currentItem / totalItems);
                            Platform.runLater(() -> splashScreen.updateProgress(finalStartProgress));
                        }

                        // Charger les données par étapes pour cet élément
                        fw.refresh();

                        // Mettre à jour la progression après le chargement de cet élément
                        currentItem++;
                        if (splashScreen != null) {
                            double progress = 0.05 + 0.90 * ((double) currentItem / totalItems);
                            final double finalProgress = Math.min(progress, 0.95);
                            Platform.runLater(() -> splashScreen.updateProgress(finalProgress));
                        }

                        // Petite pause pour permettre à l'UI de se mettre à jour
                        if (splashScreen != null) {
                            Thread.sleep(50);
                        }
                    } catch (Exception e) {
                        Platform.runLater(() ->
                                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e)
                        );
                        // Continue with the next item even if there's an error
                    }
                }

                // Progression à 100% à la fin
                if (splashScreen != null) {
                    Platform.runLater(() -> splashScreen.updateProgress(1.0));

                    // Une petite pause supplémentaire pour montrer la progression complète
                    Thread.sleep(300);
                }

            } catch (Exception e) {
                Platform.runLater(() ->
                        HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e)
                );
            }
        } catch (Exception e) {
            Platform.runLater(() ->
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e)
            );
        }
    }

    // Méthode pour initialiser un index spécifique (utilisé par le SplashScreen dans Main.java)
    public static void initializeIndex(int index) throws DatabaseAccessException, TriggerException {
        if (instance == null) {
            instance = new FlyWeight();
        }

        // Vérifier que l'index est valide
        if (index >= 0 && index < instance.track.size()) {
            // Récupérer la clé correspondant à l'index
            Integer key = (Integer) instance.track.keySet().toArray()[index];
            // Rafraîchir le FlyWeight correspondant
            instance.track.get(key).refresh();
        }
    }
}
