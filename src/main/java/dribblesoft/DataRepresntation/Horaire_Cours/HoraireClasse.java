/*
 * Decompiled with CFR 0.152.
 */
package dribblesoft.DataRepresntation.Horaire_Cours;

import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.Query;
import dribblesoft.DatabaseAccess.RootAccess.QueryBuilderDirector;
import dribblesoft.DatabaseAccess.RootAccess.Data;

public class HoraireClasse
extends HoraireCours
implements Cloneable {
    public HoraireClasse(int idOwner) throws DatabaseAccessException, TriggerException {
        super(idOwner, 1);
    }

    @Override
    public void insert() throws DatabaseAccessException, TriggerException {
        Week kernel = this.getKernel();
        Query query = this.getQuery();
        query.setQueryType(2);
        int j = 0;
        for (Day jour : kernel.getChildren()) {
            int h = 0;
            for (Hour heure : jour.getChildren()) {
                HCours cours = heure.getCours();
                query.eraseData();
                query.putData(new Data<Integer>("COURS", cours.getCours()));
                query.putData(new Data<Integer>("CLASSE", cours.getClasse()));
                query.putData(new Data<Integer>("ENSEIGNANT", cours.getProf()));
                query.putData(new Data<Integer>("JOUR", j));
                query.putData(new Data<Integer>("NUMERO_HEURE", h));
                if (cours.getMsg() != null) {
                    query.putData(new Data<String>("MESSAGE", cours.getMsg()));
                }
                QueryBuilderDirector.execute(query);
                ++h;
            }
            ++j;
        }
    }
}
