package dribblesoft.application.contextMenu;

import dribblesoft.DataRepresntation.Horaire_Cours.Indisponibilite;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.ToggleGroup;

public class ContextMenuForScheduleView extends ContextMenu {

    private final RadioMenuItem aucun;
    private final RadioMenuItem jp;
    private final RadioMenuItem tp;
    private final RadioMenuItem reunion;
    private final RadioMenuItem culte;
    private final RadioMenuItem messe;
    private final RadioMenuItem parasc;
    private final RadioMenuItem etude;
    private final RadioMenuItem tManuel;

    private final Indisponibilite indi;
    private final StringProperty selectedTextProperty;

    public ContextMenuForScheduleView(Indisponibilite indi) {
        this.indi = indi;

        this.aucun = new RadioMenuItem("Aucun texte");
        this.jp = new RadioMenuItem("Journée pédagogique");
        this.tp = new RadioMenuItem("Travaux pratiques");
        this.reunion = new RadioMenuItem("Réunion");
        this.culte = new RadioMenuItem("Culte");
        this.messe = new RadioMenuItem("Messe");
        this.parasc = new RadioMenuItem("Activités parascolaires");
        this.etude = new RadioMenuItem("Étude");
        this.tManuel = new RadioMenuItem("Travail manuel");

        ToggleGroup toggleGroup = new ToggleGroup();
        toggleGroup.getToggles().addAll(
                aucun, jp, tp, tManuel, reunion, culte, messe, parasc, etude
        );

        toggleGroup.selectToggle(aucun);
        this.selectedTextProperty = new SimpleStringProperty();

        toggleGroup.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if (newToggle == null) {
                indi.setMsg(null);
                selectedTextProperty.set(null);
            } else if (newToggle == jp) {
                indi.setMsg("Journée pédagogique");
                selectedTextProperty.set("JP");
            } else if (newToggle == tp) {
                indi.setMsg("Travaux pratiques");
                selectedTextProperty.set("Travaux pratiques");
            } else if (newToggle == reunion) {
                indi.setMsg("Réunion");
                selectedTextProperty.set("Réunion");
            } else if (newToggle == culte) {
                indi.setMsg("Culte");
                selectedTextProperty.set("Culte");
            } else if (newToggle == messe) {
                indi.setMsg("Messe");
                selectedTextProperty.set("Messe");
            } else if (newToggle == parasc) {
                indi.setMsg("Parascolaires");
                selectedTextProperty.set("Parascolaires");
            } else if (newToggle == etude) {
                indi.setMsg("Étude");
                selectedTextProperty.set("Étude");
            } else if (newToggle == tManuel) {
                indi.setMsg("Travail manuel");
                selectedTextProperty.set("Travail manuel");
            } else if (newToggle == aucun) {
                indi.setMsg(null);
                selectedTextProperty.set(null);
            }
        });

        this.getItems().addAll(
                aucun, jp, tp, tManuel, reunion, culte, messe, parasc, etude
        );
    }

    public Indisponibilite getIndisponibilite() {
        return indi;
    }

    public StringProperty selectedTextProperty() {
        return selectedTextProperty;
    }

    public void selectJP() {
        this.jp.setSelected(true);
    }
}