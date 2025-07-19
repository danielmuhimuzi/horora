package dribblesoft.DatabaseAccess.Triggers;


import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.Query;

public abstract class Trigger {
	
	private Query query;

	public Query getQuery() {
		return query;
	}
	
	public void setQuery(Query query) {
		this.query = query;
	}
	
	public void removeQuery() {
		this.query = null;
	}
	
	public abstract void before();
	
	public abstract void check() throws TriggerException;
}