/*
 * Decompiled with CFR 0.152.
 */
package dribblesoft.application.panes.creation;

import dribblesoft.application.dialogBoxes.ErrorDialog;

class SaveLogicCours {
    private ErrorDialog dialog;
    private final String generalText;
    private final String nomText;
    private final String abregText;
    private boolean isNomValid;
    private boolean isAbregValid;

    public SaveLogicCours() {
        this.generalText = "Des erreurs existent dans les données que vous avez saisi. Pour "
                + "corriger, veuillez vérifier les champs suivants :\n";

        this.nomText = "- Il est obligatoire de saisir le nom du cours.\n";

        this.abregText = "- Il est obligatoire de saisir l'abréviation du cours.\\n";
    }

    public void setNom(boolean isNomValid) {
        this.isNomValid = isNomValid;
    }

    public void setAbreg(boolean isAbregValid) {
        this.isAbregValid = isAbregValid;
    }

    public void handleSave() {
        String text = generalText;

        if(!this.isNomValid)
            text += this.nomText;

        if(!this.isAbregValid)
            text += this.abregText;

        this.dialog = new ErrorDialog(
                "Erreur d'enregistrement",
                "Imposible d'enregistrer le cours",
                text
        );
    }

    public ErrorDialog getDialog() {
        return this.dialog;
    }
}
