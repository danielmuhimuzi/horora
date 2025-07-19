package dribblesoft.DataRepresntation.Horaire_Cours;

import java.util.LinkedList;

public class Day extends HComponent {
	
	private final LinkedList<Hour> children;
	
	public Day() {
		super();
		this.children = new LinkedList<>();
	}

	public Day(int indice, int nbrHeures) {
		super(indice);
		children = new LinkedList<>();
		for(int i = 0; i < nbrHeures; i++) {
			Hour child = new Hour(i);
			child.setParent(this);
			children.add(child);
		}
	}
	
	@Override
	public void acceptVisit(ComponentVisitor visitor) {
		// TODO Auto-generated method stub
		visitor.visit(this);
	}

	public LinkedList<Hour> getChildren() {
		return children;
	}
	
	public void addHour() {
		int indice = children.size();
		children.add(new Hour(indice));
	}
	
	public Hour getHour(int indice) {
		return children.get(indice);
	}
	
	@Override
	public void setDisponible(boolean disponibility) {
		super.setDisponible(disponibility);
		for(HComponent comp : this.children)
			comp.setDisponible(disponibility);
	}

}
