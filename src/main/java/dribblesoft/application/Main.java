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
import dribblesoft.application.authentification.ActivationVerifier;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.stages.MainStage;
import dribblesoft.flyWeight.FlyWeight;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

import java.sql.SQLException;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        try {
            dribblesoft.application.SplashScreen splashScreen = new dribblesoft.application.SplashScreen();
            splashScreen.show();

            // Sleep briefly to ensure SplashScreen is rendered
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            // Create a separate thread for data initialization
            Thread initThread = new Thread(() -> {
                try {
                    FlyWeight.initializeAll(splashScreen);

                    Platform.runLater(() -> {
                        try {
                            splashScreen.close(); // ferme le splash si tu veux
                            MainStage.getInstance().show();
                        } catch (Exception e) {
                            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
                        }
                    });

                } catch (Exception e) {
                    Platform.runLater(() -> HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e));
                }
            });

            // Start the initialization thread
            initThread.setDaemon(true);
            initThread.start();
        } catch (Exception e) {
            Platform.runLater(() -> HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e));
        }
    }

    /**
     * Continue with authentication after data initialization is complete
     */
    private void continueWithAuthentication(SplashScreen splashScreen) {
        try {
            // Vérification de l'authentification matérielle
            boolean authenticated = ActivationVerifier.isAppActivated();

            if (!authenticated) {
                // Fermer le SplashScreen pour afficher la fenêtre d'activation
                splashScreen.close();

                boolean ok = ActivationVerifier.verifyOrRequestActivationKey();
                if(ok){
                    MainStage.getInstance().show();
                }
            } else {
                splashScreen.close();
            }
        } catch (Exception e) {
            splashScreen.close();
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
        }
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
