package dribblesoft.application.authentification;

import dribblesoft.application.dialogBoxes.HororaErrorAlert;

import java.io.BufferedReader;
import java.io.InputStreamReader;

/**
 * Classe qui permet de récupérer l'identifiant unique de la machine
 * (MachineGuid stocké dans le registre Windows).
 */
public class HardwareIdentifier {

    /**
     * Récupère le MachineGuid depuis le registre Windows
     *
     * @return MachineGuid ou null si non trouvé
     */
    public static String getMachineGuid() {
        try {
            Process process = Runtime.getRuntime().exec(
                    "reg query HKEY_LOCAL_MACHINE\\SOFTWARE\\Microsoft\\Cryptography /v MachineGuid"
            );

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.contains("MachineGuid")) {
                        // La dernière partie de la ligne contient le GUID
                        String[] parts = line.trim().split("\\s+");
                        return parts[parts.length - 1].trim();
                    }
                }
            }
        } catch (Exception e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
        }
        return null;
    }
}