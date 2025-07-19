package dribblesoft.DatabaseAccess.RootAccess;

public class Data<T> {

	private final String colonne;
	private T valeur;
	private boolean updated;
	
	public Data (String colonne) {
		this.colonne = colonne;
	}
	
	public Data (String colonne, T valeur)  {
		this.colonne = colonne;
		this.setValeur(valeur);
	}
	
	public void setUpdated () {
		updated = true;
	}
	
	public boolean isUpdated() {
		return updated;
	}
	
	public void setValeur (T valeur) {
		this.valeur = valeur;
		this.setUpdated();
	}
	
	public T getValeur () {
		return valeur;
	}
	
	public String getColonne () {
		return colonne;
	}
}
