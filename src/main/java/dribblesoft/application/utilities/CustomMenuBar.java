package dribblesoft.application.utilities;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;

import java.util.EnumMap;

public class CustomMenuBar extends MenuBar {
    private final EnumMap<MenuAction, MenuItem> menuItems = new EnumMap<>(MenuAction.class);

    private final Menu acceuil = new Menu("Accueil");
    private final Menu horairesCours = new Menu("Horaires des cours");
    private final Menu examens = new Menu("Horaire des examens");
    private final Menu salles = new Menu("Salles d'examens");
    private final Menu copies = new Menu("Gestion des copies d'examens");
    private final Menu survEx = new Menu("Surveillance des examens");
    private final Menu imprimer = new Menu("Imprimer");

    public CustomMenuBar() {
        this.getMenus().addAll(acceuil, horairesCours, examens, salles, copies, survEx, imprimer);
        this.menuExamens();
        this.menuGestionCopies();
        this.menuSurveillanceEx();
    }

    public Menu getMenuAcceuil() {
        return this.acceuil;
    }

    public Menu getMenuHorairesCours() {
        return this.horairesCours;
    }

    public Menu getMenuSalleDExamens() {
        return this.salles;
    }

    public Menu getMenuImprimer() {
        return this.imprimer;
    }

    public MenuItem getItem(MenuAction action) {
        return this.menuItems.get(action);
    }

    public void setAction(MenuAction action, EventHandler<ActionEvent> handler) {
        MenuItem item = this.menuItems.get(action);
        if (item != null) {
            item.setOnAction(handler);
        }
    }

    private void menuExamens() {
        this.addItem(MenuAction.PREMIER_SEMESTRE, new MenuItem("Premier semestre"), examens);
        this.addItem(MenuAction.SECOND_SEMESTRE, new MenuItem("Second semestre"), examens);
    }

    private void menuGestionCopies() {
        this.addItem(MenuAction.COPIES_EX_S1, new MenuItem("Premier semestre"), copies);
        this.addItem(MenuAction.COPIES_EX_S2, new MenuItem("Second semestre"), copies);
    }

    private void menuSurveillanceEx() {
        this.addItem(MenuAction.SURV_EX_S1, new MenuItem("Premier semestre"), survEx);
        this.addItem(MenuAction.SURV_EX_S2, new MenuItem("Second semestre"), survEx);
    }

    private void addItem(MenuAction action, MenuItem item, Menu parent) {
        this.menuItems.put(action, item);
        parent.getItems().add(item);
    }

    public enum MenuAction {
        CREATION_ECOLE,
        CREATION_OPTION,
        CREATION_CLASSE,
        CREATION_PROF,
        CREATION_ELEVE,
        DOC_HOR_COURS,
        HOR_COURS_HOR_CL,
        HOR_COUR_HOR_PR,
        REPARTITION,
        REPARTITION_CLASSE,
        REPARTITION_SALLE,
        VUE_GRAPHIQUE,
        ECOLE,
        OPTION,
        CLASSE,
        COURS,
        ELEVE,
        PROFS,
        SALLE,
        HOR_COURS,
        HOR_EX,
        PREMIER_SEMESTRE,
        SECOND_SEMESTRE,
        IMPRIMER,
        HOR_SURV_EX_S1,
        HOR_SURV_EX_S2,
        DOC_HOR_EX_CL_S1,
        DOC_HOR_EX_PR_S1,
        DOC_HOR_EX_CL_S2,
        DOC_HOR_EX_PR_S2,
        COPIES_EX_DATE_S1,
        COPIES_EX_SALLE_S1,
        COPIES_EX_DATE_S2,
        COPIES_EX_SALLE_S2,
        COPIES_EX_S1,
        COPIES_EX_S2,
        SURV_EX_S1,
        SURV_EX_S2
    }
}