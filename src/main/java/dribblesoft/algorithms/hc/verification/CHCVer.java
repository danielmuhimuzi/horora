package dribblesoft.algorithms.hc.verification;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DataRepresntation.Horaire_Cours.HoraireClasse;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.algorithms.hc.exceptions.CHCVerExc;
import dribblesoft.flyWeight.FlyWeight;

import java.util.ArrayList;

public class CHCVer {
    private final Classe classe;
    private final HoraireClasse hc;
    private final ArrayList<Cours> listeCours;

    public CHCVer(Classe arg) throws DatabaseAccessException, TriggerException {
        this.classe = arg;
        this.listeCours = new ArrayList<>();

        for (BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.COURS).getForEach(this.classe.getListeCours())) {
            Cours cours = (Cours) base;
            this.listeCours.add(cours);
        }

        this.hc = (HoraireClasse) FlyWeight.getFlyWeight(FlyWeight.HORAIRE_CLASSE).get(this.classe.getId());
    }

    public void verifier() throws DatabaseAccessException, TriggerException, CHCVerExc {
        int cH = 0;
        for (Cours cours : this.listeCours) {
            cH += cours.getContrCours().getNbrHeures().getValeur();
        }

        CHCVerVisitor visitor = new CHCVerVisitor();
        this.hc.getKernel().acceptVisit(visitor);
        int nH = visitor.getVolumeHoraire();

        if (cH != nH) {
            throw new CHCVerExc(this.classe.getId(), cH, nH);
        }
    }
}
