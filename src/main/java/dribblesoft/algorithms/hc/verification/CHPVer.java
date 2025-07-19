package dribblesoft.algorithms.hc.verification;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DataRepresntation.DataModel.Prof;
import dribblesoft.DataRepresntation.Horaire_Cours.HoraireProf;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.algorithms.hc.exceptions.CHPVerExc;
import dribblesoft.flyWeight.FlyWeight;

import java.util.HashSet;

public class CHPVer {
    private int chargeHoraire;
    private int nbrHeureDispo;
    private final Prof prof;
    private final HoraireProf hp;
    private final HashSet<CoursCHPV> listeCours;

    public CHPVer(Prof arg) throws DatabaseAccessException, TriggerException {
        this.prof = arg;
        this.listeCours = new HashSet<>();

        for (BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.COURS).getForEach(this.prof.getListeCours())) {
            Cours cours = (Cours) base;
            this.listeCours.add(new CoursCHPV(cours));
        }

        this.hp = (HoraireProf) FlyWeight.getFlyWeight(FlyWeight.HORAIRE_PROF).get(this.prof.getId());
        System.out.println("HoraireProfStruct : " + this.hp.getStruct().getId());
    }

    public void verifier() throws DatabaseAccessException, TriggerException, CHPVerExc {
        int chargeH = 0;
        for (CoursCHPV cours_bis : this.listeCours) {
            Cours cours = cours_bis.getCours();
            chargeH += cours.getContrCours().getNbrHeures().getValeur();
        }

        CHPVerVisitor visitor = new CHPVerVisitor();
        visitor.visit(this.hp.getKernel());
        int heuresDispo = visitor.getNbrHDispo();

        this.chargeHoraire = chargeH;
        this.nbrHeureDispo = heuresDispo;

        if (chargeH > heuresDispo) {
            throw new CHPVerExc(this.prof.getId(), chargeH, heuresDispo);
        }
    }

    public int getChargeHoraire() {
        return this.chargeHoraire;
    }

    public int getNbrHeureDispo() {
        return this.nbrHeureDispo;
    }
}