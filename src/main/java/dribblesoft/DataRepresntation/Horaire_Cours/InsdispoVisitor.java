package dribblesoft.DataRepresntation.Horaire_Cours;

public class InsdispoVisitor implements ComponentVisitor {

	private final Indisponibilite indispo;
	private final StructHoraireCours struct;
	
	public InsdispoVisitor(Indisponibilite indispo, StructHoraireCours struct) {
		this.indispo = indispo;
		this.struct = struct;
	}
	
	@Override
	public void visit(Week kernel) {
		// TODO Auto-generated method stub
		int type = indispo.getTypeIndispo().getValeur();
		Day journee = null;
		
		switch(type) {
			case Indisponibilite.JOURNEE :
				journee = kernel.getChildren().get(
						indispo.getJour().getValeur() - 1);
				journee.setDisponible(false);
				break;
				
			case Indisponibilite.HEURE :
				journee = kernel.getChildren().get(
						indispo.getJour().getValeur() - 1);
				journee.getChildren().get(
						indispo.getIndice().getValeur() - 1).setDisponible(false);
				break;
				
			case Indisponibilite.AVP :
				journee = kernel.getChildren().get(
						indispo.getJour().getValeur() - 1);
				int avp = struct.getNbrHAvp().getValeur();
				for(int i = 0; i < avp; i++)
					journee.getChildren().get(i).setDisponible(false);
				break;
				
			case Indisponibilite.APP :
				journee = kernel.getChildren().get(
						indispo.getJour().getValeur());
				int avp_bis = struct.getNbrHAvp().getValeur();
				int app = struct.getNbrHAvp().getValeur();
				for(int i = avp_bis; i < avp_bis+app; i++)
					journee.getChildren().get(i).setDisponible(false);
				break;
				
			case Indisponibilite.SUPP :
				journee = kernel.getChildren().get(
						indispo.getJour().getValeur());
				int avp1 = struct.getNbrHAvp().getValeur();
				int app1 = struct.getNbrHAvp().getValeur();
				int supp = struct.getNbrHAvp().getValeur();
				for(int i = avp1 + app1; i < avp1 + app1 + supp; i++)
					journee.getChildren().get(i).setDisponible(false);
				break;	
		}
	}

	@Override
	public void visit(Day day) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void visit(Hour hour) {
		// TODO Auto-generated method stub
		
	}

}
