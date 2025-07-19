package dribblesoft.DatabaseAccess.Triggers;

import dribblesoft.DatabaseAccess.Exceptions.TriggerException;

public class NullTrigger extends Trigger {

	private NullTrigger() {
		
	}

	@Override
	public void before() {
	}

	@Override
	public void check() throws TriggerException {
		// TODO Auto-generated method stub
	}
	
	public static Trigger getTrigger() {
		if(uniqueInstance == null)
			uniqueInstance = new NullTrigger();
		
		return uniqueInstance;
	}

	private static NullTrigger uniqueInstance;

}
