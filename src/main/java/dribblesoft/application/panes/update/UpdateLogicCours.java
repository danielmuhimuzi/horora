package dribblesoft.application.panes.update;

import dribblesoft.application.dialogBoxes.ErrorDialog;

class UpdateLogicCours {
    private ErrorDialog dialog;
    private boolean isNomValid;
    private boolean isAbregValid;
    private final StringBuilder errorBuilder;

    public UpdateLogicCours() {
        this.errorBuilder = new StringBuilder("Des erreurs existent dans les données que vous avez saisies. Veuillez vérifier :\n");
    }

    public void setNom(boolean valid) {
        this.isNomValid = valid;
    }

    public void setAbreg(boolean valid) {
        this.isAbregValid = valid;
    }

    public void handleSave() {
        if (!isNomValid) errorBuilder.append("- Le nom du cours est obligatoire.\n");
        if (!isAbregValid) errorBuilder.append("- L'abréviation du cours est obligatoire.\n");

        this.dialog = new ErrorDialog("Erreur de mise à jour",
                "Impossible de mettre à jour le cours",
                errorBuilder.toString());
    }

    public ErrorDialog getDialog() {
        return dialog;
    }
}