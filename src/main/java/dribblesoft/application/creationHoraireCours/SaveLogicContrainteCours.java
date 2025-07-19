package dribblesoft.application.creationHoraireCours;

import dribblesoft.application.dialogBoxes.ErrorDialog;

class SaveLogicContrainteCours {

    private ErrorDialog dialog;
    private boolean isValid;

    public void setValid(boolean valid) {
        this.isValid = valid;
    }

    public void handleSave() {
        if (!this.isValid) {
            String generalText = "Une erreur a été détectée dans les contraintes du cours.\n\nVeuillez vérifier les points suivants :\n";
            String msgNbrH = "- Le volume horaire doit être un multiple du nombre d'heures consécutives.\n";
            this.dialog = new ErrorDialog(generalText + msgNbrH);
        }
    }

    public ErrorDialog getDialog() {
        return this.dialog;
    }

    public static ErrorDialog handleDialogIfInvalid(HCContrainteCoursCreation pane) {
        if (!pane.isValid()) {
            SaveLogicContrainteCours logic = new SaveLogicContrainteCours();
            logic.setValid(false);
            logic.handleSave();
            return logic.getDialog();
        }
        return null;
    }
}