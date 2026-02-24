package dribblesoft.application.authentification;

import dribblesoft.application.dialogBoxes.HororaErrorAlert;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.spec.KeySpec;
import java.util.Base64;

/**
 * Classe utilitaire pour chiffrer et déchiffrer des données
 * avec l'algorithme AES (Advanced Encryption Standard)
 */
public class AESEncryption {

    // Vecteur d'initialisation - ne pas modifier (doit rester fixe)
    private static final String IV = "HororaSoftware21";

    // Sel pour renforcer la sécurité - ne pas modifier
    private static final String SALT = "HororaSecureSalt";

    // Clé secrète fixe pour le chiffrement des données d'activation
    private static final String SECRET_KEY = "HororaEncryptionKey2023";

    /**
     * Chiffre une chaîne de caractères
     *
     * @param plainText Texte à chiffrer
     * @return Texte chiffré en Base64, ou null en cas d'erreur
     */
    public static String encrypt(String plainText) {
        try {
            // Préparation de la clé
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            KeySpec spec = new PBEKeySpec(SECRET_KEY.toCharArray(), SALT.getBytes(), 65536, 256);
            SecretKey tmp = factory.generateSecret(spec);
            SecretKeySpec secretKey = new SecretKeySpec(tmp.getEncoded(), "AES");

            // Configuration du chiffrement
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            IvParameterSpec ivspec = new IvParameterSpec(IV.getBytes(StandardCharsets.UTF_8));

            // Chiffrement
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivspec);
            byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

            // Encodage en Base64
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
            return null;
        }
    }

    /**
     * Déchiffre une chaîne de caractères encodée en Base64
     *
     * @param encryptedText Texte chiffré en Base64
     * @return Texte déchiffré, ou null en cas d'erreur
     */
    public static String decrypt(String encryptedText) {
        try {
            // Préparation de la clé
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            KeySpec spec = new PBEKeySpec(SECRET_KEY.toCharArray(), SALT.getBytes(), 65536, 256);
            SecretKey tmp = factory.generateSecret(spec);
            SecretKeySpec secretKey = new SecretKeySpec(tmp.getEncoded(), "AES");

            // Configuration du déchiffrement
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            IvParameterSpec ivspec = new IvParameterSpec(IV.getBytes(StandardCharsets.UTF_8));

            // Décodage Base64 et déchiffrement
            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivspec);
            byte[] original = cipher.doFinal(Base64.getDecoder().decode(encryptedText));

            return new String(original, StandardCharsets.UTF_8);
        } catch (Exception e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
            return null;
        }
    }
}
