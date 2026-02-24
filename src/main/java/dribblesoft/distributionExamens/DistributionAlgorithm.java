package dribblesoft.distributionExamens;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.horaireExamen.CellEx;
import dribblesoft.DataRepresntation.horaireExamen.DayEx;
import dribblesoft.DataRepresntation.horaireExamen.HEComponent;
import dribblesoft.DataRepresntation.horaireExamen.HoraireExamenClasse;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.flyWeight.FlyWeight;

import java.util.HashMap;
import java.util.List;

public class DistributionAlgorithm {
    private final DispatchingSet dispSet;
    private final int session;
    private static final HashMap<Integer, DistributionAlgorithm> instances = new HashMap<>();

    private DistributionAlgorithm(int session) throws DatabaseAccessException, TriggerException {
        this.session = session;
        this.dispSet = DispatchingSet.getInstance(session);
    }

    public void process() throws DatabaseAccessException, TriggerException {
        int flyWeightArg = 0;
        if (this.session == 1) {
            flyWeightArg = FlyWeight.HORAIRE_EX_CL_S1;
        } else if (this.session == 2) {
            flyWeightArg = FlyWeight.HORAIRE_EX_CL_S2;
        }

        for (BaseDataModel baseDataModel : FlyWeight.getFlyWeight(flyWeightArg).getValues()) {
            HoraireExamenClasse horaire = (HoraireExamenClasse) baseDataModel;
            horaire.selectStruct();
            horaire.buildKernel();
            horaire.select();

            for (List<HEComponent> listComp : horaire.getKernel().getChildren().values()) {
                DayEx day = (DayEx) listComp.get(0);
                if (!(day.isDisponibility() & !day.isBlocus())) continue;

                for (List<HEComponent> listComp2 : day.getChildren().values()) {
                    CellEx cell = (CellEx) listComp2.get(0);
                    for (int idSalle : this.dispSet.getClasses().get(horaire.getId())) {
                        CoursDispatch cours = ExamenDataToCoursDispatchConverter.convert(cell.toHorExData());
                        if (cours == null) continue;
                        this.dispSet.getDispatchingMap().get(idSalle).setCoursDispatch(cours, day.getDate());
                    }
                }
            }
        }

        // Suppression des System.out.println() selon protocole
        // Le bloc suivant est volontairement retiré :
        /*
        for (Map.Entry entry : this.dispSet.getDispatchingMap().entrySet()) {
            System.out.println("Salle : " + entry.getKey() + ", size : " + ((Dispatching)entry.getValue()).getDispatchData().size());
            for (Map.Entry<LocalDate, Dispatch> dispData : ((Dispatching)entry.getValue()).getDispatchData().entrySet()) {
                System.out.println("date : " + dispData.getKey() + ", cours : " + dispData.getValue().getListCours());
            }
        }
        */
    }

    public static DistributionAlgorithm getInstance(int session) throws DatabaseAccessException, TriggerException {
        if (!instances.containsKey(session)) {
            instances.put(session, new DistributionAlgorithm(session));
        }
        return instances.get(session);
    }
}
