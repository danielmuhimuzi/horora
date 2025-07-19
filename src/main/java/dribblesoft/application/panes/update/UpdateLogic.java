package dribblesoft.application.panes.update;

import dribblesoft.application.dialogBoxes.ErrorDialog;

class UpdateLogic {

    private ErrorDialog dialog;
    private final boolean isNomEcoleValid;
    private final boolean isAnneeScolaireValid;
    private final boolean isProvinceValid;
    private final boolean isVilleValid;

    private final String generalText;
    private final String nomEcoleText;
    private final String anneeScolaireText;
    private final String provinceText;
    private final String villeText;

    public UpdateLogic(boolean isNomEcoleValid, boolean isAnneeScolaireValid, boolean isProvinceValid, boolean isVilleValid) {
        this.isNomEcoleValid = isNomEcoleValid;
        this.isAnneeScolaireValid = isAnneeScolaireValid;
        this.isProvinceValid = isProvinceValid;
        this.isVilleValid = isVilleValid;

        this.generalText = "Des erreurs existent dans les données que vous avez saisies. Pour corriger, veuillez vérifier les champs suivants :\n";
        this.nomEcoleText = "- Il est obligatoire de saisir le nom de l'école.\n";
        this.anneeScolaireText = "- Veuillez sélectionner une année scolaire parmi celles proposées.\n";
        this.provinceText = "- Veuillez sélectionner une province parmi celles proposées.\n";
        this.villeText = "- Il est obligatoire de saisir le nom de la ville où se trouve l'école.\n";
    }

    public void handleUpdate() {
        String text = generalText;

        if (!isNomEcoleValid)
            text += nomEcoleText;

        if (!isAnneeScolaireValid)
            text += anneeScolaireText;

        if (!isProvinceValid)
            text += provinceText;

        if (!isVilleValid)
            text += villeText;

        this.dialog = new ErrorDialog("Erreur de mise à jour",
                "Impossible de mettre à jour l'école",
                text);
    }

    public ErrorDialog getDialog() {
        return this.dialog;
    }
}