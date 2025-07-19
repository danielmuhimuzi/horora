package dribblesoft.application.contextMenu;

import javafx.event.ActionEvent;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;

public class ContextMenuForTF extends ContextMenu {

    private final TextField tf;

    public ContextMenuForTF(TextField tf) {
        this.tf = tf;
        this.menuCopier();
        this.menuCouper();
        this.menuColler();
        this.menuEffacer();
        this.menuValider();
    }

    private void menuCopier() {
        MenuItem copier = new MenuItem("Copier");
        copier.setOnAction(e -> tf.copy());
        this.getItems().add(copier);
    }

    private void menuCouper() {
        MenuItem couper = new MenuItem("Couper");
        couper.setOnAction(e -> tf.cut());
        this.getItems().add(couper);
    }

    private void menuColler() {
        MenuItem coller = new MenuItem("Coller");
        coller.setOnAction(e -> tf.paste());
        this.getItems().add(coller);
    }

    private void menuEffacer() {
        MenuItem effacer = new MenuItem("Effacer");
        effacer.setOnAction(e -> {
            int start = tf.getSelection().getStart();
            int end = tf.getSelection().getEnd();
            tf.deleteText(start, end);
        });
        this.getItems().add(effacer);
    }

    private void menuValider() {
        MenuItem valider = new MenuItem("Valider");
        valider.setOnAction(e -> tf.fireEvent(new ActionEvent()));
        this.getItems().add(valider);
    }
}