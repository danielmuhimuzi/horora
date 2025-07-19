package dribblesoft.application.creationHoraireExamen;

import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.WritableImage;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.DataFormat;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;

import java.util.HashSet;

public class HEParallelDnDManager {
    private static final HashSet<Integer> dataInTarget = new HashSet<>();
    public static final DataFormat COURS_PARALLEL_FORMAT = new DataFormat("CoursParallelFormat");

    public static void configureAsSource(CustomTreeCell eventSource) {
        setOnDragDetectedHandler(eventSource);
    }

    private static void setOnDragDetectedHandler(CustomTreeCell eventSource) {
        eventSource.setOnDragDetected(event -> {
            Cours cours = (Cours) eventSource.getBase();
            if (cours == null) {
                event.consume();
                return;
            }

            Dragboard dragboard = eventSource.startDragAndDrop(TransferMode.COPY);
            ClipboardContent content = new ClipboardContent();
            DnDData data = new DnDData(cours.getId());
            content.put(COURS_PARALLEL_FORMAT, data);

            WritableImage snapshot = eventSource.snapshot(new SnapshotParameters(), null);
            dragboard.setDragView(snapshot);
            dragboard.setContent(content);
            event.consume();
        });
    }

    public static void configureAsTarget(TableViewContainer eventTarget) {
        setOnDragOverHandler(eventTarget);
        setOnDragDroppedHandler(eventTarget);
    }

    private static void setOnDragOverHandler(TableViewContainer eventTarget) {
        eventTarget.getTable().setOnDragOver(event -> {
            Dragboard dragboard = event.getDragboard();
            if (dragboard.hasContent(COURS_PARALLEL_FORMAT)) {
                DnDData data = (DnDData) dragboard.getContent(COURS_PARALLEL_FORMAT);
                if (!dataInTarget.contains(data.coursId())) {
                    try {
                        Cours cours = (Cours) FlyWeight.getFlyWeight(1).get(data.coursId());
                        int classe = cours.getClasse().getValeur();
                        if (!eventTarget.getListClasses().contains(classe)) {
                            event.acceptTransferModes(TransferMode.COPY);
                        }
                    } catch (DatabaseAccessException dae) {
                        HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
                    } catch (TriggerException te) {
                        HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                    }
                }
                event.consume();
            }
        });
    }

    private static void setOnDragDroppedHandler(TableViewContainer eventTarget) {
        eventTarget.getTable().setOnDragDropped(event -> {
            Dragboard dragboard = event.getDragboard();
            if (dragboard.hasContent(COURS_PARALLEL_FORMAT)) {
                DnDData data = (DnDData) dragboard.getContent(COURS_PARALLEL_FORMAT);
                try {
                    Cours cours = (Cours) FlyWeight.getFlyWeight(1).get(data.coursId());
                    eventTarget.getTable().getItems().add(cours);
                    dataInTarget.add(data.coursId());
                    eventTarget.getListCours().add(cours);
                    eventTarget.getListClasses().add(cours.getClasse().getValeur());
                    event.setDropCompleted(true);
                } catch (DatabaseAccessException dae) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
                } catch (TriggerException te) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                }
            } else {
                event.setDropCompleted(false);
            }
        });
    }

    public static void removeAsTarget(TableViewContainer eventTarget) {
        eventTarget.getTable().setOnDragOver(null);
        eventTarget.getTable().setOnDragDropped(null);
    }

    public static void removeDataInTarget(int data) {
        dataInTarget.remove(data);
    }

    public static boolean addDataInTarget(int data) {
        return dataInTarget.add(data);
    }
}