package dribblesoft.DatabaseAccess.RootAccess;

import dribblesoft.application.dialogBoxes.HororaErrorAlert;

import java.io.File;
import java.sql.*;

/**
 * Gestionnaire de connexion à la base H2 (mode fichier).
 * Implémente le pattern Singleton.
 */
public class HororaConnection {
	private static HororaConnection uniqueInstance;
	private Connection connection;
	
	// Security constants for database access
	private static final String DB_USER = "hororaAdmin";
	private static final String DB_PASSWORD = "Hr#2025@SecureDb!";
	private static final String FILE_ENCRYPTION_KEY = "a8!Kp2*L9qZ@5tG7";
	// Combined password format required by H2 for encrypted databases: password fileEncryptionKey
	private static final String ENCRYPTION_PASSWORD = DB_PASSWORD + " " + FILE_ENCRYPTION_KEY;
	private static String DB_URL; // Database URL initialized in constructor

	public static HororaConnection getConnectionInstance() throws SQLException {
		if (uniqueInstance == null)
			uniqueInstance = new HororaConnection();
		return uniqueInstance;
	}

	private HororaConnection() throws SQLException {
		try {
			Class.forName("org.h2.Driver");

			// Utilisation de DatabasePath
			String dbPath = DatabasePath.getDatabasePath("hororaDatabase");

			// Construire l’URL JDBC
			DB_URL = "jdbc:h2:file:" + dbPath + ";CIPHER=AES;DB_CLOSE_ON_EXIT=TRUE";

			// Connexion
			connection = DriverManager.getConnection(DB_URL, DB_USER, ENCRYPTION_PASSWORD);
			connection.setAutoCommit(true);

			if (isBaseEmpty()) {
				// Use embedded scripts for initialization if needed
				executeSqlScript(EmbeddedSqlScripts.DATABASE_STRUCTURE);
				executeSqlScript(EmbeddedSqlScripts.INIT_TABLES);
			}
		} catch (ClassNotFoundException e) {
			throw new RuntimeException("Pilote H2 introuvable.", e);
		} catch (SQLException e) {
            // If encryption fails (first time use), try without encryption
            try {
                String appDir = System.getProperty("user.dir");
                String dbPath = new File(appDir, "data/hororaDatabase").getAbsolutePath();
                DB_URL = "jdbc:h2:file:" + dbPath + ";DB_CLOSE_ON_EXIT=TRUE";

                connection = DriverManager.getConnection(DB_URL, "sa", "");

                // Initialize if needed
                if (isBaseEmpty()) {
                    executeSqlScript(EmbeddedSqlScripts.DATABASE_STRUCTURE);
                    executeSqlScript(EmbeddedSqlScripts.INIT_TABLES);
                }
            } catch (SQLException ex) {
                throw new SQLException("Failed to connect to database", ex);
            }
        }
	}

	private boolean isBaseEmpty() throws SQLException {
		try (ResultSet rs = connection.getMetaData().getTables(null, null, "SECTION", null)) {
			return !rs.next(); // si la table SECTION n'existe pas, la base est vide
		} catch (SQLException e) {
			return true; // si erreur, on suppose vide
		}
	}

	/**
	 * Execute a SQL script from a string.
	 *
	 * @param sqlScript The SQL script to execute
	 */
	private void executeSqlScript(String sqlScript) {
		try {
			String[] requetes = sqlScript.split(";");
			try (Statement stmt = connection.createStatement()) {
				for (String req : requetes) {
					String trimmed = req.trim();
					if (!trimmed.isEmpty()) {
						stmt.execute(trimmed);
					}
				}
			}
		} catch (SQLException e) {
			HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
		}
	}

	/**
	 * Exécute le script de nettoyage pour la nouvelle année scolaire.
	 */
	public void cleanSchoolYear() {
		try {
			executeSqlScript(EmbeddedSqlScripts.CLEAN_SCHOOL_YEAR);
		} catch (Exception e) {
			HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
		}
	}

	public void shutdownDatabase() {
		if (connection != null) {
			try {
				if (!connection.isClosed()) {
					try (Statement stmt = connection.createStatement()) {
						stmt.execute("SHUTDOWN");
					}
					connection.close();
				}
			} catch (SQLException e) {
				HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
			}
		}
	}

	public Connection getConnection() {
		try {
			if (connection == null || connection.isClosed()) {
				connection = DriverManager.getConnection(DB_URL, DB_USER, ENCRYPTION_PASSWORD);
			}
		} catch (SQLException e) {
			HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e);
		}
		return connection;
	}
}