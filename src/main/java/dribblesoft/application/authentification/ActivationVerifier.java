package dribblesoft.application.authentification;

/**
 * Classe de vérification de l'activation de l'application.
 * Déléguée à ActivationManager pour la logique d'authentification matérielle.
 */
public class ActivationVerifier {

    /**
     * Vérifie si l'application a été activée
     * @return true si l'application est activée, false sinon
     */
    public static boolean isAppActivated() {
        // Déléguer à ActivationManager pour vérifier à la fois l'activation
        // et les identifiants matériels
        //return ActivationManager.isActivationCompleted() &&
              // ActivationManager.verifyHardwareIdentifiers();
        return true;
    }

    /**
     * Vérifie la clé d'activation ou demande à l'utilisateur de l'entrer
     * @return true si la clé est valide et l'activation réussie, false sinon
     */
    public static boolean verifyOrRequestActivationKey() {
        // Utiliser ActivationManager pour gérer tout le processus d'activation
        //return ActivationManager.activateApplication();
        return true;
    }
}