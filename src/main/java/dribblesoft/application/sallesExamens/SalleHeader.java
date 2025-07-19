package dribblesoft.application.sallesExamens;

import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Option;
import dribblesoft.DataRepresntation.DataModel.SalleExamen;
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

import java.util.Objects;

public class SalleHeader extends VBox {
	private final Integer classe;
	private String nom;

    public SalleHeader(SalleExamen salle) {
		this.nom = salle.getNom();
		this.classe = salle.getClasse();
		this.createBackground();
		this.createLabels();
		this.setPadding(new Insets(40, 0, 0, 0));
	}
	
	private void createBackground() {
		BackgroundFill fill = new BackgroundFill(Color.WHITE, new CornerRadii(0), new Insets(0));
        Background background = new Background(fill);
		this.setBackground(background);
		this.setAlignment(Pos.CENTER);
	}
	
	private void createLabels() {
		try {
			if(!(this.classe == 0)) {
				Classe cl = (Classe) FlyWeight.getFlyWeight(FlyWeight.CLASSE).get(this.classe);
				Option option = (Option) FlyWeight.getFlyWeight(FlyWeight.OPTION).get(cl.getOption().getValeur());
				String classeString = "";
				classeString += cl.getDegre().getValeur().chiffre();
				classeString += option.getAbreviation().getValeur();
					
				if(cl.getOrdre().getValeur() != null | !Objects.equals(cl.getOrdre().getValeur(), ""))
					classeString += " " + cl.getOrdre().getValeur();
				
				this.nom += " (" + classeString + ")";
			}
			
			Label lName = new Label(nom);
			Label g = new Label("VUE GRAPHIQUE");
			this.getChildren().addAll(lName, g);
		} catch (DatabaseAccessException dae) {
			HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
		} catch (TriggerException te) {
			HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
		}
	}
}
