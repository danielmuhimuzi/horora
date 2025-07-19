/*
 * Decompiled with CFR 0.152.
 */
package dribblesoft.application.panes.creation;

import dribblesoft.application.dialogBoxes.ErrorDialog;

public class SaveLogicOption {
    private ErrorDialog dialog;
    private final String generalText;
    private final String nomText;
    private final String abregText;
    private final String cycleText;
    private boolean isNomValid;
    private boolean isAbregValid;
    private boolean isCycleValid;

    public SaveLogicOption() {
        this.generalText = "Des erreurs existent dans les données que vous avez saisi. Pour "
                + "corriger, veuillez vérifier les champs suivants :\n";

        this.nomText = "- Il est obligatoire de saisir le nom de l'option.\n";

        this.abregText = "- Il est obligatoire de saisir l'abréviation de l'option";

        this.cycleText = "- Veuillez sélectionner le cycle parmi"
                + " les valeurs proposées.\n";
    }

    public void setNom(boolean isNomValid) {
        this.isNomValid = isNomValid;
    }

    public void setAbreg(boolean isAbregValid) {
        this.isAbregValid = isAbregValid;
    }

    public void setCycle(boolean isCycleValid) {
        this.isCycleValid = isCycleValid;
    }

    public void handleSave() {
        String text = generalText;

        if(!this.isNomValid)
            text += this.nomText;

        if(!this.isAbregValid)
            text += this.abregText;

        if(!this.isCycleValid)
            text += this.cycleText;

        this.dialog = new ErrorDialog("Erreur d'enregistrement",
                "Impossible d'enregistrer l'option",
                text);
    }

    public ErrorDialog getDialog() {
        return this.dialog;
    }
}
