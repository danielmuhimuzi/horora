package dribblesoft.application.printing;

import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TitledPane;

public class HororaPrintUtils {

    /**
     * Recherche récursive d'un Node qui est imprimable ou contient des enfants imprimables.
     *
     * @param node Le node à explorer
     * @return Le Node trouvable (parent ou imprimable), ou null
     */
    public static Node findPrintable(Node node) {
        if (node == null) {
            return null;
        }

        // Si le node lui-même est imprimable
        if (node instanceof HororaPrintable) {
            return node;
        }

        // Si c'est un ScrollPane, vérifier son contenu
        if (node instanceof ScrollPane) {
            Node content = ((ScrollPane) node).getContent();
            if (content != null) {
                Node childResult = findPrintable(content);
                if (childResult != null) {
                    return node; // Retourner le ScrollPane lui-même
                }
            }
        }

        // Si c'est un TitledPane
        if (node instanceof TitledPane) {
            Node content = ((TitledPane) node).getContent();
            if (content != null) {
                Node childResult = findPrintable(content);
                if (childResult != null) {
                    return node; // Retourner le TitledPane lui-même
                }
            }
        }

        // Si c'est un TabPane
        if (node instanceof TabPane) {
            for (Tab tab : ((TabPane) node).getTabs()) {
                if (tab.getContent() != null) {
                    Node childResult = findPrintable(tab.getContent());
                    if (childResult != null) {
                        return node; // Retourner le TabPane lui-même
                    }
                }
            }
        }

        // Si c'est un Parent classique
        if (node instanceof Parent) {
            for (Node child : ((Parent) node).getChildrenUnmodifiable()) {
                Node childResult = findPrintable(child);
                if (childResult != null) {
                    return node; // Retourner le Parent lui-même
                }
            }
        }

        // Rien trouvé
        return null;
    }
}