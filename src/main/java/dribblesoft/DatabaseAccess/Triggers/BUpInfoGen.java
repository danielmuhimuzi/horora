package dribblesoft.DatabaseAccess.Triggers;


import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.Data;

public class BUpInfoGen extends Trigger {
	
	private BUpInfoGen() {
		
	}

	@SuppressWarnings({ "rawtypes", "unchecked"})
	@Override
	public void before() {
		// TODO Auto-generated method stub
		for(Data data : this.getQuery().getData()) {
			if( data.getValeur() != null && data.getValeur().getClass() == String.class) {
				String valeur = (String) data.getValeur();
				data.setValeur(valeur.toUpperCase());
			}
		}

	}

	@Override
	public void check() throws TriggerException {
		// TODO Auto-generated method stub
	}
	
	public static Trigger getTrigger() {
		if(uniqueInstance == null)
			uniqueInstance = new BUpInfoGen();
		
		return uniqueInstance;
	}

	private static BUpInfoGen uniqueInstance;
}
