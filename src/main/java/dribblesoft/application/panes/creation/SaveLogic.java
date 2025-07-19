
package dribblesoft.application.panes.creation;

import dribblesoft.application.dialogBoxes.ErrorDialog;

class SaveLogic {
    private ErrorDialog dialog;

    private boolean isNomEcoleValid;
    private boolean isAnneeScolaireValid;
    private boolean isProvinceValid;
    private boolean isVilleValid;

    private final String generalText;
    private final String nomEcoleText;
    private final String anneeScolaireText;
    private final String provinceText;
    private final String villeText;

    public SaveLogic() {
        this.generalText = "Des erreurs existent dans les données que vous avez saisi. Pour "
                + "corriger, veuillez vérifier les champs suivants :\n";

        this.nomEcoleText = "- Il est obligatoire de saisir le nom de l'école.\n";

        this.anneeScolaireText = "- Veuillez sélectionner une valeur pour l'année scolaire parmi"
                + " celles proposées.\n";

        this.provinceText = "- Veuillez s lectionner le nom de la province parmi"
                + " celles proposées.\n";

        this.villeText = "- Il est obligatoire de saisir le nom de la ville où "
                + "se trouve l'école\n";
    }

    public void setNomEcole(boolean isNomEcoleValid) {
        this.isNomEcoleValid = isNomEcoleValid;
    }

    public void setAnneeScolaire(boolean isAnneeScolaireValid) {
        this.isAnneeScolaireValid = isAnneeScolaireValid;
    }

    public void setProvince(boolean isProvinceValid) {
        this.isProvinceValid = isProvinceValid;
    }

    public void setVille(boolean isVilleValid) {
        this.isVilleValid = isVilleValid;
    }

    public void handleSave() {
        String text = generalText;

        if(!this.isNomEcoleValid)
            text += this.nomEcoleText;

        if(!this.isAnneeScolaireValid)
            text += this.anneeScolaireText;

        if(!this.isProvinceValid)
            text += this.provinceText;

        if(!this.isVilleValid)
            text += this.villeText;

        this.dialog = new ErrorDialog(
                "Erreur d'enregistrement",
                "Imposible d'enregistrer l'école",
                text
        );
    }

    public ErrorDialog getDialog() {
        return this.dialog;
    }
}
