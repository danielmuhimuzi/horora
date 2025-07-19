package dribblesoft.application.sallesExamens;

import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.control.Separator;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import java.util.TreeMap;

public class Banc extends HBox {

    private final int num;
	private final int nbrPlaces;
	private TreeMap<Integer, Place> places;
	
	public Banc(int num, int nbrPlaces) {
		super();
		this.num = num;
		this.nbrPlaces = nbrPlaces;
		this.createBackground();
		this.createBorder();
		this.createPlaces(nbrPlaces);
	}
	
	private void createPlaces(int nbrPlaces) {
		this.places = new TreeMap<>();
		
		for(int i = 1; i <= nbrPlaces ; i++) {
			Place place = new Place();
			this.places.put(i, place);
			this.getChildren().add(place);
			
			if(i < nbrPlaces)
				this.getChildren().add(new Separator(Orientation.VERTICAL));
		}
	}
	
	private void createBackground() {
		BackgroundFill fill = new BackgroundFill(Color.WHITE, new CornerRadii(0), new Insets(0));
        Background background = new Background(fill);
		this.setBackground(background);
	}
	
	private void createBorder() {
		BorderStroke stroke = new BorderStroke(Color.BLACK, BorderStrokeStyle.SOLID, CornerRadii.EMPTY, new BorderWidths(1), new Insets(0));
        Border border = new Border(stroke);
		this.setBorder(border);
	}

	public int getNum() {
		return num;
	}

	public int getNbrPlaces() {
		return nbrPlaces;
	}
	
	public Place getplace(int numPlace) {
		return this.places.get(numPlace);
	}
}
