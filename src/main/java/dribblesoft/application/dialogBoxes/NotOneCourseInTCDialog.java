/*
 * Decompiled with CFR 0.152.
 */
package dribblesoft.application.dialogBoxes;

import dribblesoft.application.myControls.MyButton;

public class NotOneCourseInTCDialog
extends CustomDialog {
    public NotOneCourseInTCDialog() {
        super("Erreur d'enregistrement tronc-commun", "Nombre de cours insuffisant", "Pour enregistrer un tronc commun, il faut y associer au minimum deux cours.\nVeuillez ajouter des cours suppl\u00e9mentaires avant de poursuivre.");
        MyButton ok = new MyButton("Ok");
        ok.setOnAction(e -> this.close());
        this.setButtons(ok);
    }
}
