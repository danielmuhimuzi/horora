package dribblesoft.DatabaseAccess.RootAccess;

import dribblesoft.application.dialogBoxes.HororaErrorAlert;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.sql.*;

/**
 * Gestionnaire de connexion à la base H2 (mode fichier).
 * Implémente le pattern Singleton.
 */
public class HororaConnection {
	private static HororaConnection uniqueInstance;
	private Connection connection;

	public static HororaConnection getConnectionInstance() throws SQLException {
		if (uniqueInstance == null)
			uniqueInstance = new HororaConnection();
		return uniqueInstance;
	}

	private HororaConnection() throws SQLException {
		try {
			Class.forName("org.h2.Driver");
            connection = DriverManager.getConnection("jdbc:h2:file:./data/hororaDatabase;DB_CLOSE_ON_EXIT=TRUE", "sa", "");

			if (isBaseEmpty()) {
				initialiserBaseDepuisScript("data/hororaDatabase.sql");
				initialiserBaseDepuisScript("data/init_tables_horora.sql");
			}
		} catch (ClassNotFoundException e) {
			throw new RuntimeException("Pilote H2 introuvable.", e);
		}
	}

	private boolean isBaseEmpty() throws SQLException {
		try (ResultSet rs = connection.getMetaData().getTables(null, null, "SECTION", null)) {
			return !rs.next(); // si la table SECTION n'existe pas, la base est vide
		} catch (SQLException e) {
			return true; // si erreur, on suppose vide
		}
	}

	private void initialiserBaseDepuisScript(String scriptPath) {
		try (BufferedReader reader = new BufferedReader(new FileReader(scriptPath))) {
			StringBuilder sb = new StringBuilder();
			String ligne;
			while ((ligne = reader.readLine()) != null) {
				sb.append(ligne).append("\n");
			}
			String[] requetes = sb.toString().split(";");
			try (Statement stmt = connection.createStatement()) {
				for (String req : requetes) {
					String trimmed = req.trim();
					if (!trimmed.isEmpty()) {
						stmt.execute(trimmed);
					}
				}
			}
		} catch (IOException | SQLException e) {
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
				connection = DriverManager.getConnection("jdbc:h2:file:./data/hororaDatabase;DB_CLOSE_ON_EXIT=TRUE", "sa", "");
			}
		} catch (SQLException e) {
			HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e);
		}
		return connection;
	}
}