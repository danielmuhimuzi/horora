/*
 * Decompiled with CFR 0.152.
 */
package dribblesoft.application.dialogBoxes;

import dribblesoft.application.myControls.MyButton;

public class NotOneCourseInPRDialog
extends CustomDialog {
    public NotOneCourseInPRDialog() {
        super("Erreur d'enregistrement des cours en parall\u00e8le", "Nombre de cours insuffisant", "Pour enregistrer des cours en parall\u00e8le, il faut y associer au minimum deux cours.\nVeuillez ajouter des cours suppl\u00e9mentaires avant de poursuivre.");
        MyButton ok = new MyButton("Ok");
        ok.setOnAction(e -> this.close());
        this.setButtons(ok);
    }
}
