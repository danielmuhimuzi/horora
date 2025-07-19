package dribblesoft.application.panes.creation;

import dribblesoft.application.dialogBoxes.ErrorDialog;

class SaveLogicClasse {
    private ErrorDialog dialog;

    private final String generalText;
    private final String optionText;
    private final String degreText;

    private boolean isOptionValid;
    private boolean isDegreValid;

    public SaveLogicClasse() {
        this.generalText = """
                Des erreurs existent dans les données que vous avez saisies.
                Pour corriger, veuillez vérifier les champs suivants :
                """;

        this.optionText = "- Veuillez sélectionner le nom de l'option parmi celles proposées.\n";
        this.degreText = "- Veuillez sélectionner le degré.";
    }

    public void setOption(boolean isOptionValid) {
        this.isOptionValid = isOptionValid;
    }

    public void setDegre(boolean isDegreValid) {
        this.isDegreValid = isDegreValid;
    }

    public void handleSave() {
        String text = generalText;

        if (!isOptionValid) {
            text += optionText;
        }

        if (!isDegreValid) {
            text += degreText;
        }

        this.dialog = new ErrorDialog("Erreur d'enregistrement",
                "Impossible d'enregistrer la classe",
                text);
    }

    public ErrorDialog getDialog() {
        return this.dialog;
    }
}
