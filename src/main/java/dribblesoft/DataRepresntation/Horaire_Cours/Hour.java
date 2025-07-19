package dribblesoft.DataRepresntation.Horaire_Cours;

public class Hour extends HComponent {
	
	private HCours cours;
	private boolean inLeasing;
	
	public Hour() {
		super();
	}
	
	public Hour(int indice) {
		super(indice);
	}

	@Override
	public void acceptVisit(ComponentVisitor visitor) {
		// TODO Auto-generated method stub
		visitor.visit(this);
	}

	public HCours getCours() {
		return cours;
	}

	public void setCours(HCours cours) {
		this.cours = cours;
		this.setFull(true);
	}
	
	public HCours peekCours() {
		HCours retour = this.cours;
		this.cours = null;
		this.setFull(false);
		return retour;
	}

	public boolean isInLeasing() {
		return inLeasing;
	}

	public void setInLeasing(boolean inLeasing) {
		this.inLeasing = inLeasing;
	}
}
