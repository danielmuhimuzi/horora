package dribblesoft.application.sallesExamens;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Screen;

public class Board extends StackPane {
	private Rectangle shape;
	private Label label;
	private Border border;
	private Background background;
	
	public Board() {
		super();
		this.createBackground();
		this.createBorder();
		this.createShape();
		this.computeSize();
		this.getChildren().addAll(this.shape, this.label);
	}
	
	private void createBackground() {
		BackgroundFill fill = new BackgroundFill(Color.GRAY, new CornerRadii(0), new Insets(0));
		this.background = new Background(fill);
	}
	
	private void createBorder() {
		BorderStroke stroke = new BorderStroke(Color.BLACK, BorderStrokeStyle.SOLID, CornerRadii.EMPTY, new BorderWidths(2), new Insets(0));
		this.border = new Border(stroke);
	}
	
	private void createShape() {
		double dpi = Screen.getPrimary().getDpi();
		double width = 100/25.4 * dpi;
		double height = 20/25.4 * dpi;
		
		this.shape = new Rectangle(width, height);
	}
	
	private void computeSize() {
		this.prefWidthProperty().bind(this.shape.widthProperty());
		this.prefHeightProperty().bind(this.shape.heightProperty());
		this.setMaxWidth(USE_PREF_SIZE);
		this.setMinWidth(USE_PREF_SIZE);
		this.setMaxHeight(USE_PREF_SIZE);
		this.setMinHeight(USE_PREF_SIZE);
		
		this.setBackground(background);
		this.shape.setFill(Color.TRANSPARENT);
		this.setBorder(border);
		this.label = new Label("Tableau noir");
	}
}
