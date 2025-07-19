package dribblesoft.DataRepresntation.Horaire_Cours;

public abstract class HComponent {
	private boolean disponibility;
	private boolean full;
	private int indice;
	private HComponent parent;
	
	public HComponent() {
		this.disponibility = true;
		this.full = false;
	}
	
	public HComponent(int indice) {
		this();
		this.indice = indice;
	}
	
	public boolean isDisponible() {
		return disponibility;
	}

	public void setDisponible(boolean disponibility) {
		this.disponibility = disponibility;
	}

	public int getIndice() {
		return indice;
	}

	public void setIndice(int indice) {
		this.indice = indice;
	}

	public HComponent getParent() {
		return parent;
	}

	public void setParent(HComponent parent) {
		this.parent = parent;
	}

	public boolean isFull() {
		return full;
	}

	public void setFull(boolean full) {
		this.full = full;
	}
	
	public abstract void acceptVisit(ComponentVisitor visitor);
}
 