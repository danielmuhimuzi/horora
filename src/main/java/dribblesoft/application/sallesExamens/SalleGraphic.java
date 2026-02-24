package dribblesoft.application.sallesExamens;


import dribblesoft.DataRepresntation.DataModel.SalleExamen;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

public class SalleGraphic extends VBox{
    private final PlacesTile tile;

    public SalleGraphic(SalleExamen salle) {
		super();
		this.setAlignment(Pos.TOP_CENTER);
		this.setSpacing(20);
		this.setPadding(new Insets(20, 30, 20, 30));
		this.createBackground();
		this.createBorder();
        Board board = new Board();
		this.tile = new PlacesTile(salle);
		this.getChildren().addAll(board, tile);
	}
	
	private void createBackground() {
		BackgroundFill fill = new BackgroundFill(Color.WHITE, new CornerRadii(0), new Insets(0));
        Background background = new Background(fill);
		this.setBackground(background);
	}
	
	private void createBorder() {
		BorderStroke stroke = new BorderStroke(Color.BLACK, BorderStrokeStyle.SOLID, CornerRadii.EMPTY, new BorderWidths(1), new Insets(30));
        Border border = new Border(stroke);
		this.setBorder(border);
	}
	
	public PlacesTile getPlacesTile() {
		return this.tile;
	}
}
