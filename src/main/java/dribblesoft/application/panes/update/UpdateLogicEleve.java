package dribblesoft.application.panes.update;

import dribblesoft.application.dialogBoxes.ErrorDialog;

class UpdateLogicEleve {
    private ErrorDialog dialog;
    private boolean nom;
    private boolean postNom;
    private boolean prenom;

    public void setNom(boolean nom) {
        this.nom = nom;
    }

    public void setPostNom(boolean postNom) {
        this.postNom = postNom;
    }

    public void setPrenom(boolean prenom) {
        this.prenom = prenom;
    }

    public void handleSave() {
        StringBuilder sb = new StringBuilder("Certains champs sont invalides.\n\n");
        if (!nom) sb.append("- Le champ 'Nom' est obligatoire.\n");
        if (!postNom) sb.append("- Le champ 'Post-nom' est obligatoire.\n");
        if (!prenom) sb.append("- Le champ 'Prénom' est obligatoire.\n");

        this.dialog = new ErrorDialog("Erreur de mise à jour",
                "Impossible de mettre à jour l'élève",
                sb.toString());
    }

    public ErrorDialog getDialog() {
        return dialog;
    }
}