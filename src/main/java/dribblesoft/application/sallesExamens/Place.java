package dribblesoft.application.sallesExamens;

import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Option;
import dribblesoft.DataRepresntation.DataModel.SalleExamenData;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Screen;

import java.util.Objects;

public class Place extends VBox {
	private SalleExamenData data;
	private Label numero;
	private Label classe;
	
	public Place() {
		super();
		double dpi = Screen.getPrimary().getDpi();
		double maxHeight = 16/24.5 * dpi;
		double maxWidth = 20/24.5 * dpi;
		double minHeight = 14/24.5 * dpi;
		double minWidth = 14/24.5 * dpi;
		this.setMaxHeight(maxHeight);
		this.setMaxWidth(maxWidth);
		this.setMinHeight(minHeight);
		this.setMinWidth(minWidth);
		BackgroundFill fill = new BackgroundFill(Color.WHITE, new CornerRadii(0), new Insets(0));
		this.setBackground(new Background(fill));
		this.setAlignment(Pos.CENTER);
	}
	
	private void createLabels() {
		try {
			this.numero = new Label("No. " + this.data.getNumero());
			
			Classe cl = (Classe) FlyWeight.getFlyWeight(FlyWeight.CLASSE).get(this.data.getClasse());
			Option option = (Option) FlyWeight.getFlyWeight(FlyWeight.OPTION).get(cl.getOption().getValeur());
			String classeString = "";
			classeString += cl.getDegre().getValeur().chiffre();
			classeString += option.getAbreviation().getValeur();
			if(cl.getOrdre().getValeur() != null || !Objects.equals(cl.getOrdre().getValeur(), ""))
				classeString += " " + cl.getOrdre().getValeur();
			this.classe = new Label(classeString);
		} catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
	}
	
	public SalleExamenData getData() {
		return data;
	}

	public void setData(SalleExamenData data) {
		this.data = data;
	}
	
	public void populate() {
		if(data != null) {
			this.createLabels();
			this.getChildren().addAll(numero, classe);
		}
	}
}
