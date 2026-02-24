/*
 * Decompiled with CFR 0.152.
 */
package dribblesoft.application.dialogBoxes;

import dribblesoft.application.myControls.MyButton;
import javafx.scene.image.Image;

public class NotOneCourseInPRDialog
extends CustomDialog {
    public NotOneCourseInPRDialog() {
        super("Erreur d'enregistrement des cours en parallèle", "Nombre de cours insuffisant", "Pour enregistrer des cours en parallèle, il faut y associer au minimum deux cours.\nVeuillez ajouter des cours supplémentaires avant de poursuivre.");
        this.getIcons().add(new Image("/application/icons/logo_horora_titlebar.png"));
        MyButton ok = new MyButton("Ok");
        ok.setOnAction(e -> this.close());
        this.setButtons(ok);
    }
}
