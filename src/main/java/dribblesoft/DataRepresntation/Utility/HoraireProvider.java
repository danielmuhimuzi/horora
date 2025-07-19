/*
 * Decompiled with CFR 0.152.
 */
package dribblesoft.DataRepresntation.Utility;


import dribblesoft.DataRepresntation.DataModel.ContrainteClasse;
import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DataRepresntation.DataModel.Prof;
import dribblesoft.DataRepresntation.Horaire_Cours.HoraireClasse;
import dribblesoft.DataRepresntation.Horaire_Cours.HoraireCours;
import dribblesoft.DataRepresntation.Horaire_Cours.HoraireProf;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.algorithms.hc.verification.CHPVer;
import dribblesoft.flyWeight.FlyWeight;

import java.util.HashSet;

public class HoraireProvider {
    public static HashSet<HoraireCours> getHoraires(int idCours) throws DatabaseAccessException, TriggerException {
        HashSet<HoraireCours> listHoraires = new HashSet<HoraireCours>();
        Cours cours = (Cours)FlyWeight.getFlyWeight(1).get(idCours);
        ContrainteClasse cc = (ContrainteClasse)FlyWeight.getFlyWeight(6).get(idCours);
        if (cc == null) {
            HoraireClasse hc = (HoraireClasse) FlyWeight.getFlyWeight(4).get(cours.getClasse().getValeur());
            listHoraires.add(hc);
        } else {
            for (int idCl : cc.getListClasse()) {
                HoraireClasse hc = (HoraireClasse)FlyWeight.getFlyWeight(4).get(idCl);
                listHoraires.add(hc);
            }
        }
        HoraireProf hp = (HoraireProf)FlyWeight.getFlyWeight(5).get(cours.getProf().getValeur());
        listHoraires.add(hp);
        return listHoraires;
    }

    public static HashSet<HoraireClasse> getHorairesClasse(int idCours) throws DatabaseAccessException, TriggerException {
        HashSet<HoraireClasse> listHoraires = new HashSet<HoraireClasse>();
        Cours cours = (Cours)FlyWeight.getFlyWeight(1).get(idCours);
        ContrainteClasse cc = (ContrainteClasse)FlyWeight.getFlyWeight(6).get(idCours);
        if (cc == null) {
            HoraireClasse hc = (HoraireClasse)FlyWeight.getFlyWeight(4).get(cours.getClasse().getValeur());
            listHoraires.add(hc);
        } else {
            for (int idCl : cc.getListClasse()) {
                HoraireClasse hc = (HoraireClasse)FlyWeight.getFlyWeight(4).get(idCl);
                listHoraires.add(hc);
            }
        }
        return listHoraires;
    }

    public static HoraireProf getHoraireProf(int idCours) throws DatabaseAccessException, TriggerException {
        Cours cours = (Cours)FlyWeight.getFlyWeight(1).get(idCours);
        return (HoraireProf)FlyWeight.getFlyWeight(5).get(cours.getProf().getValeur());
    }

    public static HoraireClasse getHoraireClasse(int idCours) throws DatabaseAccessException, TriggerException {
        Cours cours = (Cours)FlyWeight.getFlyWeight(1).get(idCours);
        return (HoraireClasse)FlyWeight.getFlyWeight(4).get(cours.getClasse().getValeur());
    }

    public static int getChargeProfDiff(int idProf) throws DatabaseAccessException, TriggerException {
        Prof prof = (Prof)FlyWeight.getFlyWeight(3).get(idProf);
        CHPVer chpv = new CHPVer(prof);
        return chpv.getNbrHeureDispo() - chpv.getChargeHoraire();
    }
}
