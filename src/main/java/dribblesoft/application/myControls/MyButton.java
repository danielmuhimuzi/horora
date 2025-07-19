package dribblesoft.application.myControls;

import dribblesoft.application.utilities.Fonts;
import javafx.scene.control.Button;

public class MyButton extends Button {
    public MyButton() {
        super();
        this.style();

        this.hoverProperty().addListener((obs, oldV, newV) -> {
            if(newV)
                hoverStyle();
            else style();
        });

        this.focusedProperty().addListener((obs, oldV, newV) -> {
            if(newV)
                focusStyle();
            else style();
        });
    }

    public MyButton(String label) {
        super(label);
        this.setFont(Fonts.getFont(Fonts.CONTROLS));
        this.style();

        this.hoverProperty().addListener((obs, oldV, newV) -> {
            if(newV)
                hoverStyle();
            else style();
        });

        this.focusedProperty().addListener((obs, oldV, newV) -> {
            if(newV)
                focusStyle();
            else style();
        });
    }

    private void style() {
        this.setStyle(
                "	-fx-background-color : rgb(106, 173, 232);"
                        + "	-fx-background-radius : 3;"
                        + "	-fx-border-style: solid inside;"
                        + "	-fx-border-width: 0;"
                        + "	-fx-border-insets: 0;"
                        + "	-fx-border-radius: 3;"
                        + "	-fx-text-fill : black;");
    }

    private void focusStyle() {
        this.setStyle(
                "	-fx-background-color : rgb(0, 88, 250);"
                        + "	-fx-background-radius : 3;"
                        + "	-fx-border-style: solid inside;"
                        + "	-fx-border-width: 0;"
                        + "	-fx-border-insets: 0;"
                        + "	-fx-border-radius: 3;"
                        + "	-fx-text-fill : black;");
    }

    private void hoverStyle() {
        this.setStyle(
                "	-fx-background-color : rgb(99, 203, 255);"
                        + "	-fx-background-radius : 3;"
                        + "	-fx-border-style: solid inside;"
                        + "	-fx-border-width: 0;"
                        + "	-fx-border-insets: 0;"
                        + "	-fx-border-radius: 3;"
                        + "	-fx-text-fill : black;");
    }
}