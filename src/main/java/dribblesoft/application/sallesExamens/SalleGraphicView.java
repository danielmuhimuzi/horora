package dribblesoft.application.sallesExamens;

import dribblesoft.DataRepresntation.DataModel.SalleExamen;
import dribblesoft.DataRepresntation.DataModel.SalleExamenData;
import dribblesoft.DataRepresntation.horaireExamen.AssignationPlacesSalle;
import javafx.beans.property.DoubleProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Screen;

import java.util.HashSet;

public class SalleGraphicView extends ScrollPane {
	private final VBox content;
    private final SalleGraphic graphic;
	
	private final double dpi;
	
	public SalleGraphicView(SalleExamen salle) {
		this.dpi = Screen.getPrimary().getDpi();
		this.content = new VBox();
		this.content.setBackground(new Background(new BackgroundFill(Color.WHITE, CornerRadii.EMPTY, Insets.EMPTY)));
        SalleHeader header = new SalleHeader(salle);
		this.graphic = new SalleGraphic(salle);
		this.content.setAlignment(Pos.CENTER);
		this.content.getChildren().addAll(header, graphic);
		this.computePaperFormat(salle);
		this.setContent(content);
		
		this.setPannable(true);
		this.setFitToHeight(true);
		this.setFitToWidth(true);
		this.setHbarPolicy(ScrollBarPolicy.ALWAYS);
		this.setVbarPolicy(ScrollBarPolicy.ALWAYS);
	}
	
	public void populate(AssignationPlacesSalle salle) {
		for(HashSet<SalleExamenData> dataCl : salle.getListEleves().values())
			for(SalleExamenData data : dataCl)
				this.graphic.getPlacesTile().populate(data);
	}
	
	private void computePaperFormat(SalleExamen salle) {
		int w = salle.getNbrRangees() * salle.getNbrPlacesParBanc();
		int h = salle.getNbrBancsParRangee();
		
		if(w <= 10 & h <= 10)
			this.useA4FormatPortait();
		else if(w <= 16 & h <= 6)
			this.useA4FormatLanscape();
		else {
			if(h > w)
				this.useA3FormatPortait();
			else this.useA3FormatLanscape();
		}
	}
	
	private void useA4FormatPortait() {
		double width = 210/25.4*dpi;
		double height = 297/25.4*dpi;
		
		this.content.setPrefHeight(height);
		this.content.setPrefWidth(width);
		
		this.content.setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
		this.content.setMinSize(USE_PREF_SIZE, USE_PREF_SIZE);
	}
	
	private void useA4FormatLanscape() {
		double height = 210/25.4*dpi;
		double width = 297/25.4*dpi;
		
		this.content.setPrefHeight(height);
		this.content.setPrefWidth(width);
		
		this.content.setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
		this.content.setMinSize(USE_PREF_SIZE, USE_PREF_SIZE);
	}
	
	private void useA3FormatPortait() {
		double width = 297/25.4*dpi;
		double height = 420/25.4*dpi;
		
		this.content.setPrefHeight(height);
		this.content.setPrefWidth(width);
		
		this.content.setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
		this.content.setMinSize(USE_PREF_SIZE, USE_PREF_SIZE);
	}
	
	private void useA3FormatLanscape() {
		double height = 297/25.4*dpi;
		double width = 420/25.4*dpi;
		
		this.setPrefHeight(height);
		this.setPrefWidth(width);
		
		this.setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
		this.setMinSize(USE_PREF_SIZE, USE_PREF_SIZE);
	}
	
	public void setPrefViewPort(DoubleProperty height, DoubleProperty width) {
		this.prefViewportHeightProperty().bind(height);
		this.prefViewportWidthProperty().bind(width);
	}
}
