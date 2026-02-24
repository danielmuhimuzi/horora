/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.event.ActionEvent
 *  javafx.scene.control.Tab
 */
package dribblesoft.application.heStepNavigationHandler;


import dribblesoft.DataRepresntation.DataModel.StructHorEx;
import dribblesoft.DataRepresntation.Utility.SessionExamen;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.Query;
import dribblesoft.DatabaseAccess.RootAccess.QueryBuilderDirector;
import dribblesoft.DatabaseAccess.RootAccess.QueryTypes;
import dribblesoft.application.creationHoraireExamen.HECreationMoutureContent;
import dribblesoft.application.creationHoraireExamen.HECreationMoutureTab;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.hcStepsNavigationHandler.HCStepsNavigationHandler;
import dribblesoft.flyWeight.FlyWeight;
import javafx.event.ActionEvent;
import javafx.scene.control.Tab;

import java.sql.ResultSet;
import java.sql.SQLException;

public class HECreateProfStructHandler
extends HCStepsNavigationHandler {
    private final int session;
    private final HECreationMoutureContent content;

    public HECreateProfStructHandler(int session, HECreationMoutureContent content) {
        this.session = session;
        this.content = content;
    }

    @Override
    public void handleAction(ActionEvent event) {
        try {
            StructHorEx struct = new StructHorEx();
            struct.setProf(true);
            struct.setSaturday(false);
            struct.setSession(this.session);
            Query query = new Query();
            query.setTableName("OSSATURE_HORAIRE_EXAMENS");
            query.setSelectAll();
            query.setQueryType(QueryTypes.SELECT);
            query.setWhereClause("WHERE PROF = true AND SESSSION = " + this.session);
            try {
                QueryBuilderDirector.execute(query);
            }
            catch (DatabaseAccessException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
            }
            catch (TriggerException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
            }
            ResultSet rs = query.getResultatSet();
            try {
                if (rs.next()) {
                    struct.setId(rs.getInt("ID"));
                }
            }
            catch (SQLException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
            }
            for (Tab tab : this.content.getTabs()) {
                StructHorEx structComp = ((HECreationMoutureTab)tab).getStruct();
                if (struct.getDebut() == null || structComp.getDebut().before(struct.getDebut())) {
                    struct.setDebut(structComp.getDebut());
                }
                if (struct.getFin() == null || structComp.getFin().after(struct.getFin())) {
                    struct.setFin(structComp.getFin());
                }
                if (struct.getNbrExParJour() == null || struct.getNbrExParJour() < structComp.getNbrExParJour()) {
                    struct.setNbrExParJour(structComp.getNbrExParJour());
                }
                if (structComp.getSaturday()) continue;
                struct.setSaturday(true);
            }
            struct.update();

            int flArg1 = session == SessionExamen.PREMIER_SEMESTRE ? FlyWeight.STRUCT_HORAIRE_EX1 : FlyWeight.STRUCT_HORAIRE_EX2;
            int flArg2 = session == SessionExamen.PREMIER_SEMESTRE ? FlyWeight.HORAIRE_EX_CL_S1 : FlyWeight.HORAIRE_EX_CL_S2;

            FlyWeight.getFlyWeight(flArg1).refresh();
            FlyWeight.getFlyWeight(flArg2).refresh();
        }
        catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.UPDATE, e.getSource());
            event.consume();
        }
        catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
            event.consume();
        }
    }
}
