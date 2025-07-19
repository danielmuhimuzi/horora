package dribblesoft.flyWeight;

import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;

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

    public static void initializeAll() throws DatabaseAccessException, TriggerException {
        if (instance == null) {
            instance = new FlyWeight();
        }
        for (FlyWeightBase fw : instance.track.values()) {
            fw.refresh();
        }
    }
}