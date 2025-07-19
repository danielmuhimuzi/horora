/*
 * Decompiled with CFR 0.152.
 */
package dribblesoft.DataRepresntation.Horaire_Cours;


import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;

public class HoraireProf extends HoraireCours {

    public HoraireProf(int idOwner) throws DatabaseAccessException, TriggerException {
        super(idOwner, HoraireCours.TYPE_PROF);
        // TODO Auto-generated constructor stub
    }

    @Override
    public void insert() throws DatabaseAccessException, TriggerException {
        // TODO Auto-generated method stub

    }

}
