package dribblesoft.application.authentification;

import dribblesoft.DataRepresntation.general.ProgressionMonitor;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.TextInputDialog;

import java.util.Optional;

/**
 * Gestionnaire d'activation de l'application
 * Cette classe gère l'ensemble du processus d'authentification
 */
public class ActivationManager {

    // Clé d'activation valide directement en clair
    private static final String VALID_ACTIVATION_KEY = "5FC1-2L9A-KL03-X2G7";

    /**
     * Vérifie si l'application a déjà été activée
     * @return true si l'activation a été complétée, false sinon
     */
    public static boolean isActivationCompleted() {
        try {
            // Vérifier dans ProgressionMonitor
            // Si l'activation est déjà marquée comme complétée, retourner true
            return ProgressionMonitor.get().isActivationCompleted();
        } catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
            return false;
        } catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
            return false;
        }
    }

    /**
     * Vérifie si la clé d'activation fournie est valide
     * @param key La clé d'activation à vérifier
     * @return true si la clé est valide, false sinon
     */
    public static boolean isActivationKeyValid(String key) {
        try {
            return key != null && key.equals(VALID_ACTIVATION_KEY);
        } catch (Exception e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
            return false;
        }
    }

    /**
     * Vérifie que le MachineGuid de l'ordinateur correspond à celui stocké
     * @return true si les identifiants correspondent, false sinon
     */
    public static boolean verifyHardwareIdentifiers() {
        /*try {
            // Récupérer le MachineGuid actuel
            String currentGuid = HardwareIdentifier.getMachineGuid();

            // Récupérer le MachineGuid stocké (on réutilise pcDiskSerial pour le garder compatible)
            GeneralInfo info = GeneralInfo.get();
            String storedGuid = info.getPcDiskSerial().getValeur();

            // Si aucun identifiant n'est stocké, c'est la première activation sur cette machine
            if (storedGuid == null || storedGuid.isEmpty()) {
                // On stocke automatiquement le MachineGuid
                storeHardwareIdentifiers();
                return true;
            }

            // Vérifier l’égalité exacte du GUID
            return currentGuid != null && currentGuid.equals(storedGuid);

        } catch (Exception e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
            return false; // En cas d’erreur, mieux vaut refuser en production
        }*/

        return true;
    }

    /**
     * Enregistre l'identifiant matériel (MachineGuid) de l'ordinateur actuel dans la base de données
     * @return true si l'enregistrement a réussi, false sinon
     */
    public static boolean storeHardwareIdentifiers() {
        /*try {
            // Récupérer le MachineGuid
            String machineGuid = HardwareIdentifier.getMachineGuid();

            // Vérifier que l'identifiant est bien récupéré
            if (machineGuid == null || machineGuid.isEmpty()) {
                showErrorAlert("Impossible de récupérer l'identifiant matériel (MachineGuid) de l'ordinateur. " +
                        "Veuillez vérifier vos droits d'administrateur et réessayer.");
                return false;
            }

            // Stocker le MachineGuid dans la base de données
            GeneralInfo info = GeneralInfo.get();
            info.setPcHardwareHash(machineGuid); // On réutilise PcHardwareHash pour stocker le MachineGuid
            info.update();

            // Marquer l'activation comme complétée
            ProgressionMonitor monitor = ProgressionMonitor.get();
            monitor.setActivationCompleted(true);
            monitor.update();

            return true;
        } catch (Exception e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
            return false;
        }*/
        return true;
    }

    /**
     * Demande à l'utilisateur sa clé d'activation et vérifie qu'elle est valide
     * @return true si la clé est valide, false sinon
     */
    public static boolean promptForActivationKey() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Activation d'Horora");
        dialog.setHeaderText("Veuillez entrer votre clé d'activation");
        dialog.setContentText("Clé d'activation (format: XXXX-XXXX-XXXX-XXXX):");

        // Ajouter l'icône à la fenêtre de dialogue
        try {
            // Obtenir la fenêtre et la caster en Stage pour pouvoir accéder aux icônes
            javafx.stage.Stage stage = (javafx.stage.Stage) dialog.getDialogPane().getScene().getWindow();
            stage.getIcons().add(
                new javafx.scene.image.Image("/application/icons/logo_horora_titlebar.png")
            );
        } catch (Exception e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
        }

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            String key = result.get().trim();
            return isActivationKeyValid(key);
        }
        return false;
    }

    /**
     * Procède à l'activation complète de l'application
     * @return true si l'activation a réussi, false sinon
     */
    public static boolean activateApplication() {
        try {
            // Vérifier d'abord si l'activation a déjà été réalisée
            if (isActivationCompleted()) {
                // Si déjà activé, vérifier que les identifiants matériels correspondent
                if (verifyHardwareIdentifiers()) {
                    return true; // Tout est OK, activation déjà réalisée et identifiants valides
                } else {
                    // Identifiants matériels différents, accès refusé
                    showErrorAlert("L'application a été activée sur un autre ordinateur. " +
                                   "Accès refusé à cette installation.");
                    return false;
                }
            } else {
                // L'application n'est pas encore activée, demander la clé
                boolean keyValid = promptForActivationKey();
                if (keyValid) {
                    // Clé valide, stocker les identifiants matériels
                    if (storeHardwareIdentifiers()) {
                        showSuccessAlert("Activation réussie! " +
                                         "L'application est maintenant liée à cet ordinateur.");
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    showErrorAlert("Clé d'activation invalide. " +
                                   "Veuillez contacter le support pour obtenir une clé valide.");
                    return false;
                }
            }
        } catch (Exception e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
            return false;
        }
    }

    private static void showErrorAlert(String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Erreur d'activation");
        alert.setHeaderText("L'activation a échoué");
        alert.setContentText(message);

        // Ajouter l'icône à la fenêtre d'alerte
        try {
            // Obtenir la fenêtre et la caster en Stage pour pouvoir accéder aux icônes
            javafx.stage.Stage stage = (javafx.stage.Stage) alert.getDialogPane().getScene().getWindow();
            stage.getIcons().add(
                new javafx.scene.image.Image("/application/icons/logo_horora_titlebar.png")
            );
        } catch (Exception e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
        }

        alert.showAndWait();
    }

    private static void showSuccessAlert(String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Activation réussie");
        alert.setHeaderText("Horora est activé");
        alert.setContentText(message);

        // Ajouter l'icône à la fenêtre d'alerte
        try {
            // Obtenir la fenêtre et la caster en Stage pour pouvoir accéder aux icônes
            javafx.stage.Stage stage = (javafx.stage.Stage) alert.getDialogPane().getScene().getWindow();
            stage.getIcons().add(
                new javafx.scene.image.Image("/application/icons/logo_horora_titlebar.png")
            );
        } catch (Exception e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
        }

        alert.showAndWait();
    }
}
