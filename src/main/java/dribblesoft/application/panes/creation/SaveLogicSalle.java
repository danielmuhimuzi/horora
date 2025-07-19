/*
 * Decompiled with CFR 0.152.
 */
package dribblesoft.application.panes.creation;

import dribblesoft.application.dialogBoxes.ErrorDialog;

class SaveLogicSalle {
    private ErrorDialog dialog;

    private boolean isNomValid;
    private boolean isAbreviationValid;

    private final String generalText;
    private final String nomText;
    private final String abreviationText;

    public SaveLogicSalle() {
        this.generalText = "Des erreurs existent dans les données que vous avez saisi. Pour "
                + "corriger, veuillez vérifier les champs suivants :\n";

        this.nomText = "- Il est obligatoire de saisir le nom de la salle d'examens.\n";

        this.abreviationText = "- Il est obligatoire de saisir l'abréviation de la salle d'examens.\n";
    }

    public void setNom(boolean isNomValid) {
        this.isNomValid = isNomValid;
    }

    public void setAbreviation(boolean isAbreviationValid) {
        this.isAbreviationValid = isAbreviationValid;
    }

    public void handleSave() {
        String text = generalText;

        if(!this.isNomValid)
            text += this.nomText;

        if(!this.isAbreviationValid)
            text += this.abreviationText;

        this.dialog = new ErrorDialog("Erreur d'enregistrement",
                "Impossible d'enregistrer la salle d'examens",
                text);
    }

    public ErrorDialog getDialog() {
        return this.dialog;
    }
}
