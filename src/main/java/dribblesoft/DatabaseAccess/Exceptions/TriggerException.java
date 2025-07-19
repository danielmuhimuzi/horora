package dribblesoft.DatabaseAccess.Exceptions;

public class TriggerException extends Exception {
	public TriggerException(String message) {
		this.message = message;
	}
	
	public String getMessage() {
		return message;
	}
	
	private final String message;
}
