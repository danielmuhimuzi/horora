package dribblesoft.DatabaseAccess.Triggers;

import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.Data;

public class BInOption extends Trigger {
	
	private BInOption() {
		
	}
	
	@SuppressWarnings({ "rawtypes", "unchecked"})
	@Override
	public void before() {
		// TODO Auto-generated method stub
		for(Data data : this.getQuery().getData()) {
			if(data.getValeur() != null && data.getValeur().getClass() == String.class) {
				String valeur = (String) data.getValeur();
				data.setValeur(valeur.toUpperCase());
			}
		}

	}

	@SuppressWarnings("rawtypes")
	@Override
	public void check() throws TriggerException {
		// TODO Auto-generated method stub
		for(Data data : this.getQuery().getData()) {
			if(data.getColonne().equals("cycle"))
				if(!(data.getValeur().equals("EB")
					||data.getValeur().equals("H")||data.getValeur().equals("HT"))) 
					throw new TriggerException("mauvaise valeur du cycle");
		}
	}
	
	public static Trigger getTrigger() {
		if(uniqueInstance == null)
			uniqueInstance = new BInOption();
		
		return uniqueInstance;
	}

	private static BInOption uniqueInstance;
}
