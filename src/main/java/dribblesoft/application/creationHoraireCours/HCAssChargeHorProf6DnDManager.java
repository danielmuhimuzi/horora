package dribblesoft.application.creationHoraireCours;

import dribblesoft.DataRepresntation.DataModel.*;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.TreeView;
import javafx.scene.image.WritableImage;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;

import java.util.HashSet;

import static dribblesoft.application.creationHoraireCours.HCTroncCommunDnDManager.COURS_FORMAT;

public class HCAssChargeHorProf6DnDManager {

    public static final HashSet<Integer> dataInTarget = new HashSet<>();
    private static TreeView<BaseDataModel> source;

    public static void configureAsSource(CustomTreeCellAssChargeHor eventSource) {
        setOnDragDetectedHandler(eventSource);
    }

    private static void setOnDragDetectedHandler(CustomTreeCellAssChargeHor eventSource) {
        eventSource.setOnDragDetected(event -> {
            if(eventSource.getBase() instanceof Cours cours){
                Dragboard dragboard = eventSource.startDragAndDrop(TransferMode.COPY);
                ClipboardContent content = new ClipboardContent();
                DnDData data = new DnDData(cours.getId());

                content.put(COURS_FORMAT, data);

                WritableImage snapshot = eventSource.snapshot(new SnapshotParameters(), null);
                dragboard.setDragView(snapshot);
                dragboard.setContent(content);
                event.consume();
            } else event.consume();
        });
    }

    public static void ConfigureAsTarget(HCAssChargeHorProfCenter eventTarget) {
        setOnDragOverHandler(eventTarget);
        setOnDragDroppedHandler(eventTarget);
    }

    private static void setOnDragOverHandler(HCAssChargeHorProfCenter eventTarget) {
        eventTarget.getTable().setOnDragOver(event -> {
            Dragboard dragboard = event.getDragboard();
            if (dragboard.hasContent(COURS_FORMAT)) {
                DnDData data = (DnDData) dragboard.getContent(COURS_FORMAT);
                if (!dataInTarget.contains(data.getCoursId())) {
                    event.acceptTransferModes(TransferMode.COPY);
                }
                event.consume();
            }
        });
    }

    private static void setOnDragDroppedHandler(HCAssChargeHorProfCenter eventTarget) {
        eventTarget.getTable().setOnDragDropped(event -> {
            Dragboard dragboard = event.getDragboard();
            if (dragboard.hasContent(COURS_FORMAT)) {
                DnDData data = (DnDData) dragboard.getContent(COURS_FORMAT);
                try {
                    Cours cours = (Cours) FlyWeight.getFlyWeight(1).get(data.getCoursId());
                    eventTarget.addCours(cours);
                    if (dataInTarget.contains(cours.getId())) {
                        event.setDropCompleted(true);
                    }
                } catch (DatabaseAccessException dae) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
                } catch (TriggerException te) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                }
            }
        });
    }

    public static void removeDataInTarget(int data) {
        try {
            Cours cours = (Cours) FlyWeight.getFlyWeight(1).get(data);
            ContrainteClasse tc = (ContrainteClasse) FlyWeight.getFlyWeight(6).get(cours.getId());

            if (tc == null) {
                cours.setProf(0);
                dataInTarget.remove(data);
            } else {
                for (int idCours : tc.getListCours()) {
                    Cours c = (Cours) FlyWeight.getFlyWeight(1).get(idCours);
                    c.setProf(0);
                    dataInTarget.remove(idCours);
                }
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }

        source.refresh();
    }

    public static void addDataInTarget(int data) {
        dataInTarget.add(data);
    }

    public static void setSource(TreeView<BaseDataModel> source) {
        HCAssChargeHorProf6DnDManager.source = source;
    }

    public static void refresh() {
        if (source != null) {
            source.refresh();
        }
    }
}