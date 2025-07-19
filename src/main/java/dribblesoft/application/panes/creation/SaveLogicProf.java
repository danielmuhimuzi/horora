/*
 * Decompiled with CFR 0.152.
 */
package dribblesoft.application.panes.creation;

import dribblesoft.application.dialogBoxes.ErrorDialog;

class SaveLogicProf {
    private ErrorDialog dialog;

    private boolean isNomValid;
    private boolean isPostNomValid;
    private boolean isPrenomValid;

    private final String generalText;
    private final String nomText;
    private final String postNomText;
    private final String prenomText;

    public SaveLogicProf() {
        this.generalText = "Des erreurs existent dans les données que vous avez saisi. Pour "
                + "corriger, veuillez vérifier les champs suivants :\n";

        this.nomText = "- Il est obligatoire de saisir le nom de l'enseignant.\n";

        this.postNomText = "- Il est obligatoire de saisir le post-nom de l'enseignant.\n";

        this.prenomText = "- Il est obligatoire de saisir le prenom de l'enseignant.\n";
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
        String text = generalText;

        if(!this.isNomValid)
            text += this.nomText;

        if(!this.isPostNomValid)
            text += this.postNomText;

        if(!this.isPrenomValid)
            text += this.prenomText;

        this.dialog = new ErrorDialog("Erreur d'enregistrement",
                "Impossible d'enregistrer l'enseignant",
                text);
    }

    public ErrorDialog getDialog() {
        return this.dialog;
    }
}