/**
 * exception de base liée à l'accès à la base des données.
 * toutes les autres exceptions de cette nature seront ses dérivées
 */
package dribblesoft.DatabaseAccess.Exceptions;

import java.sql.SQLException;

/**
 * @author ngabo
 *
 */
@SuppressWarnings("serial")
public class DatabaseAccessException extends Exception {
	
	private String errorMessage; 
	
	private SQLException source;

	public SQLException getSource() {
		return source;
	}

	public void setSource(SQLException source) {
		this.source = source;
	}

	public String getErrorMessage() {
		return errorMessage;
	}

	public void setErrorMessage(String errorMessage) {
		this.errorMessage = errorMessage;
	}
}
