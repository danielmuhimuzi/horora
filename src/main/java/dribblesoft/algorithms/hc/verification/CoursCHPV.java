package dribblesoft.algorithms.hc.verification;

import dribblesoft.DataRepresntation.DataModel.ContrainteClasse;
import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.flyWeight.FlyWeight;

public class CoursCHPV {
    private final Cours cours;
    private final int id;

    public CoursCHPV(Cours cours) throws DatabaseAccessException, TriggerException {
        this.cours = cours;

        ContrainteClasse cc = (ContrainteClasse) FlyWeight.getFlyWeight(FlyWeight.TRONC_COMMUN).get(cours.getId());
        this.id = (cc == null) ? cours.getId() : cc.getId();
    }

    public Cours getCours() {
        return cours;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof CoursCHPV other)) return false;
        return this.id == other.id;
    }

    @Override
    public int hashCode() {
        return this.id;
    }
}