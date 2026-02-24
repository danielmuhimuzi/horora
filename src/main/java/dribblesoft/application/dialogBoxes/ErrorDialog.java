/*
 * Decompiled with CFR 0.152.
 */
package dribblesoft.application.dialogBoxes;

import dribblesoft.application.myControls.MyButton;
import javafx.scene.image.Image;

public class ErrorDialog
extends CustomDialog {
    public ErrorDialog(String message) {
        super("Erreur", "Une erreur est survenue", message);
        this.getIcons().add(new Image("/application/icons/logo_horora_titlebar.png"));
        MyButton closeButton = new MyButton("Fermer");
        closeButton.setOnAction(e -> this.close());
        this.setButtons(closeButton);
    }

    public ErrorDialog(String buttonTexte, String message) {
        super("Erreur", "Une erreur est survenue", message);
        MyButton closeButton = new MyButton(buttonTexte);
        closeButton.setOnAction(e -> this.close());
        this.setButtons(closeButton);
    }

    public ErrorDialog(String title, String header, String message) {
        super(title, header, message);
        MyButton closeButton = new MyButton("Ok");
        closeButton.setOnAction(e -> this.close());
        this.setButtons(closeButton);
    }
}
