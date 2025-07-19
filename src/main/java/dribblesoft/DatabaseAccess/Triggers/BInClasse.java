package dribblesoft.DatabaseAccess.Triggers;


import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.Data;

public class BInClasse extends Trigger {

	private BInClasse() {
		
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
			if(data.getColonne().equals("degre")) {
				Integer valeur = (Integer) data.getValeur();
				if(!((valeur == 7)||(valeur == 8)||(valeur == 1)
						||(valeur == 2)||(valeur == 3)||(valeur == 4)))
					throw new TriggerException("mauvaise valeur degre");
			}
		}
		
		for(Data data : this.getQuery().getData()) {
			if(data.getColonne().equals("ordre")) {
				String valeur = (String) data.getValeur();
				if(valeur != null && valeur.length() > 1)
					throw new TriggerException("ordre trop long");
			}
		}
	}
	
	public static Trigger getTrigger() {
		if(uniqueInstance == null)
			uniqueInstance = new BInClasse();
		
		return uniqueInstance;
	}

	private static BInClasse uniqueInstance;

}
