package dribblesoft.application.panes.update;

import dribblesoft.application.dialogBoxes.ErrorDialog;

class UpdateLogicProf {
    private boolean isNomValid;
    private boolean isPostNomValid;
    private boolean isPrenomValid;
    private ErrorDialog dialog;

    public void setNom(boolean valid) {
        isNomValid = valid;
    }

    public void setPostNom(boolean valid) {
        isPostNomValid = valid;
    }

    public void setPrenom(boolean valid) {
        isPrenomValid = valid;
    }

    public void handleSave() {
        StringBuilder sb = new StringBuilder();
        if (!isNomValid) sb.append("- Veuillez entrer le nom\n");
        if (!isPostNomValid) sb.append("- Veuillez entrer le post-nom\n");
        if (!isPrenomValid) sb.append("- Veuillez entrer le prénom\n");

        this.dialog = new ErrorDialog("Erreur de mise à jour",
                "Impossible de mettre à jour l'enseignant",
                sb.toString());
    }

    public  ErrorDialog getDialog() {
        return this.dialog;
    }
}
