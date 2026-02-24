package dribblesoft.horaireSurveillanceAlgorithm;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Surveillant;
import dribblesoft.DataRepresntation.Utility.SessionExamen;
import dribblesoft.DataRepresntation.horaireExamen.DayEx;
import dribblesoft.DataRepresntation.horaireExamen.HEComponent;
import dribblesoft.DataRepresntation.horaireExamen.HoraireExamenProf;
import dribblesoft.DataRepresntation.horaireExamen.HoraireSurvExSalle;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.flyWeight.FlyWeight;

import java.time.LocalDate;
import java.util.*;

public class HSEAlgorithmCore {
    private final int session;
    private ArrayList<Surveillant> surveillants;
    private ArrayList<HoraireSurvExSalle> salles;
    private TreeSet<LocalDate> keys;
    private static final HashMap<Integer, HSEAlgorithmCore> instances = new HashMap<>();

    private HSEAlgorithmCore(int session) throws DatabaseAccessException, TriggerException {
        this.session = session;
    }

    public void start() throws DatabaseAccessException, TriggerException {
        this.surveillants = new ArrayList<>();
        FlyWeight.getFlyWeight(FlyWeight.SURVEILLANTS).refresh();
        for (BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.SURVEILLANTS).getValues()) {
            Surveillant surv = (Surveillant) base;
            this.surveillants.add(surv);
        }

        this.salles = new ArrayList<>();
        int flyWeightArg = (session == SessionExamen.PREMIER_SEMESTRE)
                ? FlyWeight.HORAIRE_EX_SURV_SALLE1
                : FlyWeight.HORAIRE_EX_SURV_SALLE2;

        FlyWeight.getFlyWeight(flyWeightArg).refresh();

        for (BaseDataModel base : FlyWeight.getFlyWeight(flyWeightArg).getValues()) {
            HoraireSurvExSalle horaire = (HoraireSurvExSalle) base;
            this.salles.add(horaire);
        }

        this.createKeys();
    }

    private void createKeys() throws DatabaseAccessException, TriggerException {
        // Initialiser this.keys avant d'entrer dans le bloc try pour éviter un NullPointerException
        int flyWeightArg = (session == SessionExamen.PREMIER_SEMESTRE)
                ? FlyWeight.HORAIRE_EX_PR_S1
                : FlyWeight.HORAIRE_EX_PR_S2;

        HoraireExamenProf horaireEx = (HoraireExamenProf)
                (new ArrayList<>(FlyWeight.getFlyWeight(flyWeightArg).getValues())).get(0);
        horaireEx.selectStruct();
        horaireEx.buildKernel();

        this.keys = new TreeSet<>();

        for(List<HEComponent> listDays : horaireEx.getKernel().getChildren().values()){
            DayEx day = (DayEx) listDays.get(0);
                this.keys.add(day.getDate());
        }

        // Si aucune date n'est disponible, ajouter une date par défaut pour éviter une collection vide
        for (HoraireSurvExSalle salle : this.salles){
            for (LocalDate key : this.keys) {
                salle.getData().put(key, new ArrayList<>());
            }
        }
    }

    public void process() {
        for (LocalDate key : this.keys) {
            Collections.shuffle(this.surveillants);

            ArrayDeque<Surveillant> survQueue = new ArrayDeque<>(this.surveillants);
            HashSet<Integer> alreadyAssigned = new HashSet<>();
            int j = 0;
            for (HoraireSurvExSalle salle : this.salles) {
                int nbrSurv = salle.getNbrSurveillants();
                int i = 0;

                while (i < nbrSurv) {
                    BaseDataModel surv = null;

                    int searchCount = 0;
                    while (!survQueue.isEmpty()) {
                        searchCount++;
                        Surveillant candidate = survQueue.poll();
                        if (!alreadyAssigned.contains(candidate.getId())) {
                            surv = candidate;
                            break;
                        }
                    }

                    if (surv == null) {
                        break;
                    }

                    salle.getData().get(key).add(surv.getId());
                    alreadyAssigned.add(surv.getId());
                    i++;
                }
            }
        }
    }

    public static HSEAlgorithmCore getInstance(int session) throws DatabaseAccessException, TriggerException {
        if (!instances.containsKey(session)) {
            instances.put(session, new HSEAlgorithmCore(session));
        }
        return instances.get(session);
    }
}
