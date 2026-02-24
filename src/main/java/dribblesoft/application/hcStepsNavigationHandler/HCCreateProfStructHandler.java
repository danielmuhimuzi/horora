/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.event.ActionEvent
 *  javafx.scene.control.Tab
 */
package dribblesoft.application.hcStepsNavigationHandler;


import dribblesoft.DataRepresntation.Horaire_Cours.StructHoraireCours;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.Data;
import dribblesoft.DatabaseAccess.RootAccess.Query;
import dribblesoft.DatabaseAccess.RootAccess.QueryBuilderDirector;
import dribblesoft.application.creationHoraireCours.HCCreationMouture;
import dribblesoft.application.creationHoraireCours.HCCreationMoutureTab;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;
import javafx.event.ActionEvent;
import javafx.scene.control.Tab;

import java.sql.ResultSet;
import java.sql.SQLException;

public class HCCreateProfStructHandler
extends HCStepsNavigationHandler {
    private final HCCreationMouture stepContent;

    public HCCreateProfStructHandler(HCCreationMouture stepContent) {
        this.stepContent = stepContent;
    }

    @Override
    public void handleAction(ActionEvent event) {
        try {
            StructHoraireCours profStruct = new StructHoraireCours();
            Query query = new Query();
            query.setTableName("STRUCT_HORAIRE_COURS");
            query.setQueryType(1);
            query.putData(new Data<>("ID"));
            query.setWhereClause("WHERE prof = TRUE");
            QueryBuilderDirector.execute(query);
            ResultSet rs = query.getResultatSet();
            int structId = 0;
            try {
                if (rs.next()) {
                    structId = rs.getInt("ID");
                }
            } catch (SQLException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
            }

            profStruct.setId(structId);
            profStruct.setNbrHAvp(0);
            profStruct.setNbrHApp(0);
            profStruct.setNbrHSupp(0);
            profStruct.setLundi(0);
            profStruct.setMardi(0);
            profStruct.setMercredi(0);
            profStruct.setJeudi(0);
            profStruct.setVendredi(0);
            profStruct.setSamedi(0);
            profStruct.setProf(true);

            for (Tab tab : this.stepContent.getTabs()) {
                if (!(tab instanceof HCCreationMoutureTab)) continue;
                StructHoraireCours s = ((HCCreationMoutureTab)tab).getStruct();
                profStruct.setNbrHAvp(Math.max(profStruct.getNbrHAvp().getValeur(), s.getNbrHAvp().getValeur()));
                profStruct.setNbrHApp(Math.max(profStruct.getNbrHApp().getValeur(), s.getNbrHApp().getValeur()));
                profStruct.setNbrHSupp(Math.max(profStruct.getNbrHSupp().getValeur(), s.getNbrHSupp().getValeur()));
                profStruct.setLundi(Math.max(profStruct.getLundi().getValeur(), s.getLundi().getValeur()));
                profStruct.setMardi(Math.max(profStruct.getMardi().getValeur(), s.getMardi().getValeur()));
                profStruct.setMercredi(Math.max(profStruct.getMercredi().getValeur(), s.getMercredi().getValeur()));
                profStruct.setJeudi(Math.max(profStruct.getJeudi().getValeur(), s.getJeudi().getValeur()));
                profStruct.setVendredi(Math.max(profStruct.getVendredi().getValeur(), s.getVendredi().getValeur()));
                profStruct.setSamedi(Math.max(profStruct.getSamedi().getValeur(), s.getSamedi().getValeur()));
            }
            profStruct.update();
            FlyWeight.getFlyWeight(FlyWeight.STRUCT_HORAIRE_COURS).refresh();
            FlyWeight.getFlyWeight(FlyWeight.HORAIRE_CLASSE).refresh();
            FlyWeight.getFlyWeight(FlyWeight.HORAIRE_PROF).refresh();
        }
        catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
        }
        catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }
    }
}
