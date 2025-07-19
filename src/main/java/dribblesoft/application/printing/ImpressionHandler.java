package dribblesoft.application.printing;

import dribblesoft.application.dialogBoxes.ErrorDialog;
import dribblesoft.application.stages.MainStage;
import javafx.print.PageLayout;
import javafx.print.PageOrientation;
import javafx.print.Paper;
import javafx.print.PrinterJob;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TitledPane;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.transform.Transform;
import javafx.stage.Window;

import java.util.ArrayList;
import java.util.List;

/**
 * Gestionnaire centralisé de l'impression dans Horora.
 * Suit le pattern Singleton.
 */
public class ImpressionHandler {

    // Instance unique
    private static final ImpressionHandler instance = new ImpressionHandler();

    // Contenu à imprimer (peut être un conteneur ou un imprimable direct)
    private Node printableRoot;

    // Constructeur privé pour interdire toute instanciation extérieure
    private ImpressionHandler() {
    }

    // Méthode d'accès à l'instance unique
    public static ImpressionHandler getInstance() {
        return instance;
    }

    /**
     * Définit le Node actuellement affiché et potentiellement imprimable.
     *
     * @param node le Node affiché
     */
    public void setPrintable(Node node) {
        this.printableRoot = node;
    }

    /**
     * Lance l'impression du contenu actuel.
     */
    public void print() {
        if (printableRoot == null) {
            showErrorDialog("Aucun contenu disponible pour l'impression.");
            return;
        }

        PrinterJob job = PrinterJob.createPrinterJob();
        if (job == null) {
            showErrorDialog("Impossible de créer une tâche d'impression.");
            return;
        }

        configurePrinterJobWithPreferences(job, printableRoot);

        Window owner = MainStage.getInstance();
        if (!job.showPrintDialog(owner)) {
            return; // Impression annulée
        }

        List<Node> pages = extractPrintablePages(printableRoot);
        if (pages.isEmpty()) {
            showErrorDialog("Aucune page imprimable détectée.");
            return;
        }

        PageLayout pageLayout = job.getJobSettings().getPageLayout();
        double printableWidth = pageLayout.getPrintableWidth();
        double printableHeight = pageLayout.getPrintableHeight();

        List<ImageView> imagesToPrint = new ArrayList<>();

        // 🔥 Étape 1 : Capturer tous les snapshots haute résolution
        for (Node page : pages) {
            Node nodeToSnapshot = page;

            if (page instanceof ScrollPane) {
                Node content = ((ScrollPane) page).getContent();
                if (content != null) {
                    nodeToSnapshot = content;
                }
            }

            // Forcer rendu
            nodeToSnapshot.applyCss();

            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);

            double resolutionMultiplier = 3.0;
            double width = nodeToSnapshot.getLayoutBounds().getWidth();
            double height = nodeToSnapshot.getLayoutBounds().getHeight();

            if (width == 0 || height == 0) {
                showErrorDialog("Contenu vide ou invisible, impossible à imprimer.");
                continue;
            }

            WritableImage snapshot = new WritableImage(
                    (int) Math.ceil(width * resolutionMultiplier),
                    (int) Math.ceil(height * resolutionMultiplier)
            );

            params.setTransform(Transform.scale(resolutionMultiplier, resolutionMultiplier));

            nodeToSnapshot.snapshot(params, snapshot);

            ImageView imageView = new ImageView(snapshot);
            imageView.setPreserveRatio(true);

            imagesToPrint.add(imageView);
        }

        // 🔥 Étape 2 : Imprimer tous les ImageViews capturés
        boolean allPagesPrinted = true;

        for (ImageView imageView : imagesToPrint) {
            double nodeSnapshotWidth = imageView.getImage().getWidth();
            double nodeSnapshotHeight = imageView.getImage().getHeight();

            double scaleX = printableWidth / nodeSnapshotWidth;
            double scaleY = printableHeight / nodeSnapshotHeight;
            double scale = Math.min(scaleX, scaleY);

            imageView.setFitWidth(nodeSnapshotWidth * scale);
            imageView.setFitHeight(nodeSnapshotHeight * scale);

            // Seulement applyCss() sur ImageView (pas de layout() nécessaire)
            imageView.applyCss();

            boolean success = job.printPage(pageLayout, imageView);

            if (!success) {
                allPagesPrinted = false;
                showErrorDialog("Erreur pendant l'impression d'une page.");
                break;
            }
        }

        if (allPagesPrinted) {
            job.endJob();
        } else {
            job.cancelJob();
        }
    }

    /**
     * Configure le PrinterJob avec les préférences proposées par le contenu imprimable.
     */
    private void configurePrinterJobWithPreferences(PrinterJob job, Node root) {
        HororaPrintable printable = findFirstPrintable(root);
        if (printable == null) {
            return;
        }

        Paper preferredPaper = printable.getPreferredPaperFormat();
        PageOrientation preferredOrientation = printable.getPreferredPageOrientation();

        // 🔥 Créer un PageLayout avec marges personnalisées (0 par défaut ici, ou petites marges fines)
        double leftMargin = 10;  // 10 points (~3.5mm)
        double rightMargin = 10;
        double topMargin = 10;
        double bottomMargin = 10;

        PageLayout pageLayout = job.getPrinter().createPageLayout(
                preferredPaper,
                preferredOrientation,
                leftMargin,
                rightMargin,
                topMargin,
                bottomMargin
        );

        job.getJobSettings().setPageLayout(pageLayout);
    }

    /**
     * Recherche récursive du premier HororaPrintable dans un Node.
     */
    private HororaPrintable findFirstPrintable(Node node) {
        if (node == null) {
            return null;
        }

        if (node instanceof HororaPrintable) {
            return (HororaPrintable) node;
        }

        if (node instanceof ScrollPane) {
            Node content = ((ScrollPane) node).getContent();
            return findFirstPrintable(content);
        }

        if (node instanceof TitledPane) {
            Node content = ((TitledPane) node).getContent();
            return findFirstPrintable(content);
        }

        if (node instanceof TabPane) {
            for (Tab tab : ((TabPane) node).getTabs()) {
                HororaPrintable result = findFirstPrintable(tab.getContent());
                if (result != null) {
                    return result;
                }
            }
        }

        if (node instanceof Parent) {
            for (Node child : ((Parent) node).getChildrenUnmodifiable()) {
                HororaPrintable result = findFirstPrintable(child);
                if (result != null) {
                    return result;
                }
            }
        }

        return null;
    }

    /**
     * Extrait toutes les pages imprimables du Node donné.
     */
    private List<Node> extractPrintablePages(Node root) {
        List<Node> pages = new ArrayList<>();

        if (root == null) {
            return pages;
        }

        if (root instanceof HororaPrintable printable) {
            pages.addAll(printable.getPages());
        } else if (root instanceof ScrollPane) {
            Node content = ((ScrollPane) root).getContent();
            pages.addAll(extractPrintablePages(content));
        } else if (root instanceof TitledPane) {
            Node content = ((TitledPane) root).getContent();
            pages.addAll(extractPrintablePages(content));
        } else if (root instanceof TabPane) {
            for (Tab tab : ((TabPane) root).getTabs()) {
                pages.addAll(extractPrintablePages(tab.getContent()));
            }
        } else if (root instanceof Parent) {
            for (Node child : ((Parent) root).getChildrenUnmodifiable()) {
                pages.addAll(extractPrintablePages(child));
            }
        }

        return pages;
    }

    /**
     * Affiche une erreur simple (console pour l'instant).
     */
    private void showErrorDialog(String message) {
        ErrorDialog dialog = new ErrorDialog(
          "Erreur d'impression",
          "Impossible d'imprimer le document",
          message
        );
    }
}