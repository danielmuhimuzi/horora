package dribblesoft.DatabaseAccess.RootAccess;

import java.io.File;

public class DatabasePath {
    /**
     * Retourne le dossier où stocker la base de données Horora.
     * Sur Windows, c'est %APPDATA%\Horora
     */
    private static File getDatabaseDirectory() {
        String appData = System.getenv("APPDATA");
        if (appData == null || appData.isEmpty()) {
            // fallback : si APPDATA n’existe pas (cas rare, Linux ou macOS)
            appData = System.getProperty("user.home");
        }

        File dbDir = new File(appData, "Horora/database");
        if (!dbDir.exists()) {
            dbDir.mkdirs();
        }
        return dbDir;
    }

    /**
     * Retourne le chemin complet de la base de données (fichier principal).
     */
    public static String getDatabasePath(String dbName) {
        File dbDir = getDatabaseDirectory();
        return new File(dbDir, dbName).getAbsolutePath();
    }
}
