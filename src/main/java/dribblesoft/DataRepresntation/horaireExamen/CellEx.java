package dribblesoft.DataRepresntation.horaireExamen;

import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DataRepresntation.DataModel.HoraireExamenData;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.flyWeight.FlyWeight;

import java.sql.Date;

public class CellEx extends HEComponent {
    private ECours cours;
    private int session;

    public CellEx(int indice) {
        this.setIndice(indice);
    }

    public void populate(HoraireExamenData data) throws DatabaseAccessException, TriggerException {
        if (data.getCours() != 0) {
            Cours coursBrut = (Cours) FlyWeight.getFlyWeight(FlyWeight.COURS).get(data.getCours());
            this.cours = new ECours(coursBrut);
            this.setIndice(data.getindice());
            this.session = data.getSession();
        }
    }

    public ECours getCours() {
        return this.cours;
    }

    public void setCours(ECours cours) {
        this.cours = cours;
    }

    public HoraireExamenData toHorExData() throws DatabaseAccessException, TriggerException {
        if (this.cours == null) {
            return null;
        }
        HoraireExamenData retour = new HoraireExamenData();
        retour.setClasse(this.cours.getClasse());
        retour.setJour(Date.valueOf(((DayEx) this.getParent()).getDate()));
        retour.setCours(this.cours.getId());
        retour.setSession(this.session);
        retour.setProf(this.cours.getProf());
        retour.setIndice(this.getIndice());
        return retour;
    }

    @Override
    public int getSession() {
        return this.session;
    }

    @Override
    public void setSession(int session) {
        this.session = session;
    }
}