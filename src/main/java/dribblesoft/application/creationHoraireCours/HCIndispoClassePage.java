package dribblesoft.application.creationHoraireCours;

import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.Horaire_Cours.HoraireClasse;
import dribblesoft.DataRepresntation.Horaire_Cours.Indisponibilite;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.contextMenu.ContextMenuForScheduleView;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.myControls.InfoButton;
import dribblesoft.application.scheduleView.ScheduleCell;
import dribblesoft.application.scheduleView.ScheduleColumn;
import dribblesoft.application.scheduleView.ScheduleView;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.flyWeight.FlyWeight;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Background;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

import java.util.ArrayList;
import java.util.Map;

public class HCIndispoClassePage extends ScrollPane {
    private final VBox content;
    private final Classe classe;
    private ScheduleView sv;
    private final ArrayList<Indisponibilite> listIndi;
    private InfoButton infoButton;

    public HCIndispoClassePage(Classe classe) {
        this.setFitToWidth(true);
        this.setFitToHeight(true);

        this.content = new VBox();
        this.content.setAlignment(Pos.CENTER);
        this.content.setSpacing(20.0);
        this.content.setPadding(new Insets(20.0));
        this.content.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));

        DropShadow effect = new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15.0, 0.0, 5.0, 5.0);
        this.content.setEffect(effect);

        this.classe = classe;
        this.listIndi = new ArrayList<>();

        this.createNote();
        this.createScheduleView();
        this.createListeners();
        this.createInfoButton();

        this.content.getChildren().addAll(sv, infoButton);
        this.setContent(this.content);
    }

    private void createInfoButton() {
        String titre = "Contraintes d'indisponibilités";
        String text = """
                Les contraintes d’indisponibilités sont dues aux circonstances dans lesquelles certaines cellules de l’horaire, voire une journée entière, sont réquisitionnées d’avance et dans lesquelles l’algorithme ne peut pas intervenir.
                
                Voici quelques exemples :
                - La journée pédagogique d’un enseignant.
                - Pour des raisons logistiques, les séances pratiques peuvent être programmées à un jour et une heure précis.
                - Un enseignant membre de la direction peut être indisponible aux premières heures de la journée, etc.
                
                Si, pour une raison ou une autre, une cellule de l’horaire ne doit pas être utilisée par l’algorithme, il faut le signifier explicitement.""";
        this.infoButton = new InfoButton(titre, text);
    }

    private void createNote() {
        String text = """
                Notice :
                - Pour rendre une journée indisponible, cliquez sur l’en-tête de la colonne.
                - Pour rendre indisponible une cellule de l’horaire, faites un clic dans cette dernière.
                - Pour préciser le texte à afficher, faites un clic droit dans la cellule concernée ou dans l’en-tête pour le cas d’une journée. Un menu contextuel apparaîtra et vous permettra de définir ce texte.""";

        Text textNode = new Text(text);
        textNode.setWrappingWidth(600.0);
        textNode.setTextAlignment(TextAlignment.LEFT);
        textNode.setStyle("-fx-fill: #333333; -fx-font-size: 13px;");

        VBox wrapper = new VBox(textNode);
        wrapper.setAlignment(Pos.CENTER);
        wrapper.setPadding(new Insets(10.0, 75.0, 10.0, 75.0));
        this.content.getChildren().add(wrapper);
    }

    private void createScheduleView() {
        try {
            HoraireClasse hc = (HoraireClasse) FlyWeight.getFlyWeight(4).get(this.classe.getId());
            this.sv = new ScheduleView(hc);
            this.sv.enableSelection();
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }

    private void createListeners() {
        for (Map.Entry<Integer, ScheduleColumn> entry : this.sv.getSchedule().getWeek().entrySet()) {
            ScheduleColumn col = entry.getValue();
            DayListener dayListener = new DayListener(col);
            col.selectedProperty().addListener(dayListener);

            for (Map.Entry<Integer, ScheduleCell> entryCell : col.getCells().entrySet()) {
                ScheduleCell cell = entryCell.getValue();
                int heure = entryCell.getKey();
                HourListener hourListener = new HourListener(cell, heure);
                cell.selectedProperty().addListener(hourListener);
            }
        }
    }

    public ArrayList<Indisponibilite> getIndispoList() {
        return this.listIndi;
    }

    public void insertIndi() {
        try {
            for (Indisponibilite i : this.listIndi) {
                i.insert();
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.INSERT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }

    private class DayListener implements ChangeListener<Boolean> {
        private final ScheduleColumn col;
        private final Indisponibilite indi;
        private ContextMenuForScheduleView cm;

        public DayListener(ScheduleColumn col) {
            this.col = col;
            Indisponibilite tmp = null;
            try {
                tmp = new Indisponibilite(1, classe.getId());
            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
            }
            this.indi = tmp;
        }

        @Override
        public void changed(ObservableValue<? extends Boolean> obs, Boolean oldV, Boolean newV) {
            if (Boolean.TRUE.equals(newV)) {
                indi.setTypeIndispo(4);
                indi.setJour(col.getJour());
                listIndi.add(indi);

                cm = new ContextMenuForScheduleView(indi);
                cm.selectedTextProperty().addListener((ob, o, n) -> {
                    for (ScheduleCell cell : col.getCells().values()) {
                        cell.setText(n);
                    }
                });

                col.getHeader().setOnContextMenuRequested(e -> cm.show(col.getHeader(), e.getSceneX(), e.getSceneY()));
            } else {
                listIndi.remove(indi);
                if (cm != null) {
                    cm.selectedTextProperty().set(null);
                }
                col.getHeader().setOnContextMenuRequested(null);
            }
        }
    }

    private class HourListener implements ChangeListener<Boolean> {
        private final ScheduleColumn col;
        private final ScheduleCell cell;
        private final Indisponibilite indi;
        private ContextMenuForScheduleView cm;
        private final int indiceHeure;

        public HourListener(ScheduleCell cell, int indiceHeure) {
            this.cell = cell;
            this.indiceHeure = indiceHeure;
            this.col = sv.getSchedule().getWeek().get(cell.getJour());

            Indisponibilite tmp = null;
            try {
                tmp = new Indisponibilite(1, classe.getId());
            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
            }
            this.indi = tmp;
        }

        @Override
        public void changed(ObservableValue<? extends Boolean> obs, Boolean oldV, Boolean newV) {
            if (Boolean.TRUE.equals(newV)) {
                if (!col.getHeader().selectedProperty().get()) {
                    indi.setTypeIndispo(0);
                    indi.setJour(col.getJour());
                    indi.setIndice(indiceHeure);
                    listIndi.add(indi);

                    cm = new ContextMenuForScheduleView(indi);
                    cm.selectedTextProperty().addListener((ob, o, n) -> cell.setText(n));
                    cell.setOnContextMenuRequested(e -> cm.show(col.getHeader(), e.getSceneX(), e.getSceneY()));
                }
            } else {
                listIndi.remove(indi);
                if (cm != null) {
                    cm.selectedTextProperty().set(null);
                }
                cell.setOnContextMenuRequested(null);
            }
        }
    }
}