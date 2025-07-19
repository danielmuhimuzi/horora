package dribblesoft.application.panes.creation;

import dribblesoft.application.dialogBoxes.ErrorDialog;

public class SaveLogicEleve {
    private ErrorDialog dialog;

    private boolean isNomValid;
    private boolean isPostNomValid;
    private boolean isPrenomValid;

    private final String generalText;
    private final String nomText;
    private final String postNomText;
    private final String prenomText;

    public SaveLogicEleve() {
        this.generalText = "Des erreurs existent dans les données que vous avez saisies. Pour "
                + "corriger, veuillez vérifier les champs suivants :\n";

        this.nomText = "- Il est obligatoire de saisir le nom de l'élève.\n";
        this.postNomText = "- Il est obligatoire de saisir le post-nom de l'élève.\n";
        this.prenomText = "- Il est obligatoire de saisir le prénom de l'élève.\n";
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

        if (!this.isNomValid)
            text += this.nomText;

        if (!this.isPostNomValid)
            text += this.postNomText;

        if (!this.isPrenomValid)
            text += this.prenomText;

        this.dialog = new ErrorDialog("Erreur d'enregistrement",
                "Impossible d'enregistrer l'élève",
                text);
    }

    public ErrorDialog getDialog() {
        return this.dialog;
    }
}