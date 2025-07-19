package dribblesoft.application.sallesExamens;

import dribblesoft.DataRepresntation.DataModel.SalleExamen;
import dribblesoft.DataRepresntation.DataModel.SalleExamenData;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.TilePane;
import javafx.scene.paint.Color;

import java.util.TreeMap;

public class PlacesTile extends TilePane {
    private TreeMap<Integer, TreeMap<Integer, Banc>> rangees;
	
	public PlacesTile(SalleExamen salle) {
		super();
		this.setOrientation(Orientation.VERTICAL);
		this.setAlignment(Pos.CENTER);
		this.createBackground();		
		this.setPrefColumns(salle.getNbrRangees());
		this.setPrefRows(salle.getNbrBancsParRangee());
		this.setVgap(10);
		this.setHgap(20);
		this.setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
		this.setMinSize(USE_PREF_SIZE, USE_PREF_SIZE);
		this.populate(salle);
	}
	
	private void createBackground() {
		BackgroundFill fill = new BackgroundFill(Color.WHITE, new CornerRadii(0), new Insets(0));
        Background background = new Background(fill);
		this.setBackground(background);
	}
	
	private void populate(SalleExamen salle) {
		this.rangees = new TreeMap<>();
		
		for(int i = 1; i <= salle.getNbrRangees(); i++) {
			TreeMap<Integer, Banc> rangee = new TreeMap<>(); 
			this.rangees.put(i, rangee);
			
			for(int j = 1; j <= salle.getNbrBancsParRangee(); j++) {
				Banc banc = new Banc(j, salle.getNbrPlacesParBanc());
				rangee.put(j, banc);
				this.getChildren().add(banc);
			}
		}
	}

	public TreeMap<Integer, TreeMap<Integer, Banc>> getRangees() {
		return rangees;
	}
	
	public void populate(SalleExamenData eleve) {
		if(eleve != null) {
			Place place = this.rangees.get(eleve.getNumRangee()).get(eleve.getNumBanc()).getplace(eleve.getNumPlace());
			place.setData(eleve);
			place.populate();
		}
	}
}
