/*
 * Decompiled with CFR 0.152.
 */
package dribblesoft.application.panes.creation;

import dribblesoft.application.dialogBoxes.ErrorDialog;

class SaveLogicSurveillant {
    private ErrorDialog dialog;
    private boolean isNomValid;
    private boolean isPostNomValid;
    private boolean isPrenomValid;
    private final String generalText;
    private final String nomText;
    private final String postNomText;
    private final String prenomText;

    public SaveLogicSurveillant() {
        this.generalText = "Des erreurs existent dans les données que vous avez saisi. Pour "
                + "corriger, veuillez vérifier les champs suivants :\n";

        this.nomText = "- Il est obligatoire de saisir le nom du surveillant.\n";

        this.postNomText = "- Il est obligatoire de saisir le post-nom du surveillant.\n";

        this.prenomText = "- Il est obligatoire de saisir le prenom du surveillant.\n";
    }

    public void setNom(boolean isNomValid) {
        this.isNomValid = isNomValid;
    }

    public void setPostNom(boolean isPostNomValid) {
        this.isPostNomValid = isPostNomValid;
    }

    public void setPrenom(boolean isPrenomValid) {
        this.isPrenomValid = isPrenomValid;
    }

    public void handleSave() {
        String text = this.generalText;
        if (!this.isNomValid) {
            text = String.valueOf(text) + this.nomText;
        }
        if (!this.isPostNomValid) {
            text = String.valueOf(text) + this.postNomText;
        }
        if (!this.isPrenomValid) {
            text = String.valueOf(text) + this.prenomText;
        }

        this.dialog = new ErrorDialog("Erreur d'enregistrement",
                "Impossible d'enregistrer le surveillant",
                text);
    }

    public ErrorDialog getDialog() {
        return this.dialog;
    }
}
