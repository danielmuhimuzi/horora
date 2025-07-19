package dribblesoft.application.creationHoraireExamen;

import dribblesoft.application.myControls.MyLabel;
import dribblesoft.application.utilities.Backgrounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Background;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class HENombreMoutures extends VBox {
    private final int session;
    private final ComboBox<Integer> box;

    public HENombreMoutures(int session) {
        this.session = session;

        Label label = new MyLabel("Nombre de moutures :");
        this.box = new ComboBox<>();
        this.box.getItems().addAll(1, 2, 3, 4, 5);
        this.box.getSelectionModel().select(0);

        HBox hBox = new HBox(label, this.box);
        hBox.setPadding(new Insets(0, 50, 0, 50));
        hBox.setSpacing(30);
        hBox.setAlignment(Pos.CENTER);

        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15.0, 0.0, 5.0, 5.0));
        this.setAlignment(Pos.CENTER);
        this.setSpacing(30);
        this.getChildren().addAll(hBox, new HBox());
    }

    public int getNbrOfStruct() {
        Integer selected = this.box.getSelectionModel().getSelectedItem();
        return selected != null ? selected : 0;
    }

    public int getSession() {
        return this.session;
    }
}