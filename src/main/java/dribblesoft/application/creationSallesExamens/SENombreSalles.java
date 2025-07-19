package dribblesoft.application.creationSallesExamens;

import dribblesoft.application.myControls.MyLabel;
import dribblesoft.application.utilities.Backgrounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.TextField;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class SENombreSalles extends VBox {
    private final TextField input;

    public SENombreSalles() {
        MyLabel label = new MyLabel("Nombre de salles d'examen :");
        this.input = new TextField();
        this.input.setPromptText("Entrez un entier");
        this.input.setMaxWidth(80.0);

        HBox hBox = new HBox(label, this.input);
        hBox.setPadding(new Insets(0.0, 50.0, 0.0, 50.0));
        hBox.setSpacing(30.0);
        hBox.setAlignment(Pos.CENTER);

        this.setBackground(new Background(new BackgroundFill[]{Backgrounds.get(2)}));
        this.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15.0, 0.0, 5.0, 5.0));
        this.setAlignment(Pos.CENTER);
        this.setSpacing(30.0);
        this.getChildren().addAll(hBox, new HBox()); // Le second HBox peut être stylisé ou supprimé si inutile
    }

    public TextField getInputField() {
        return this.input;
    }
}