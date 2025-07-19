/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javafx.application.Application
 *  javafx.stage.Stage
 */
package dribblesoft.application;


import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.HororaConnection;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.security.ActivationVerifier;
import dribblesoft.application.stages.MainStage;
import dribblesoft.flyWeight.FlyWeight;
import javafx.application.Application;
import javafx.stage.Stage;

import java.sql.SQLException;

public class Main
extends Application {

    @Override
    public void start(Stage primaryStage) throws SQLException, TriggerException, DatabaseAccessException {
        FlyWeight.initializeAll();

        if (!ActivationVerifier.isAppActivated()) {
            boolean ok = ActivationVerifier.verifyOrRequestActivationKey();
            if (!ok) {
                return; // ou System.exit(0);
            }
        }

        MainStage.getInstance().show();
    }

    @Override
    public void stop() throws Exception {
        try {
            HororaConnection.getConnectionInstance().shutdownDatabase();
        } catch (SQLException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
        }

        super.stop();
    }

    public static void main(String[] args) throws DatabaseAccessException, TriggerException, ClassNotFoundException, SQLException {
        Main.launch((String[])args);
    }
}
