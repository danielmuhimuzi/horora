package dribblesoft.application.examScheduleView;

import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Prof;
import dribblesoft.DataRepresntation.horaireExamen.HoraireExamen;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.printing.HororaPrintable;
import dribblesoft.flyWeight.FlyWeight;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.print.PageOrientation;
import javafx.print.Paper;
import javafx.scene.Node;
import javafx.scene.control.Separator;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Screen;

import java.util.ArrayList;
import java.util.List;

public class ExamenScheduleView extends VBox implements HororaPrintable {

    private final HoraireExamen horaire;
    private ScheduleExam schedule;
    private ExScHeader header;
    private Separator separator;

    public ExamenScheduleView(HoraireExamen horaire) {
        this.horaire = horaire;
        this.horaire.getKernel().getChildren().clear();

        try {
            this.horaire.selectStruct();
            this.horaire.buildKernel();
        } catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
        } catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }

        this.computeSize();
        this.createHeader();
        this.createSchedule();
        this.createSeparator();
        this.getChildren().addAll(header, separator, schedule);
    }

    private void computeSize() {
        double dpi = Screen.getPrimary().getDpi();
        double height = 5.826771653543307 * dpi;  // ≈ 148 mm (A5 height)
        double width = 8.267716535433072 * dpi;   // ≈ 210 mm (A5 width)

        this.setPrefSize(width, height);
        this.setMaxSize(width, height);
        this.setMinSize(width, height);

        this.setBackground(new Background(
                new BackgroundFill(Color.WHITE, CornerRadii.EMPTY, Insets.EMPTY)
        ));
        this.setAlignment(Pos.CENTER);
        this.setSpacing(15.0);
    }

    private void createHeader() {
        try {
            if (horaire.getType() == 1) {
                Classe classe = (Classe) FlyWeight.getFlyWeight(2).get(horaire.getId());
                this.header = new ExScHeader(classe, horaire.getSession());
            } else if (horaire.getType() == 2) {
                Prof prof = (Prof) FlyWeight.getFlyWeight(3).get(horaire.getId());
                this.header = new ExScHeader(prof, horaire.getSession());
            }
        } catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
        } catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }
    }

    private void createSchedule() {
        this.schedule = new ScheduleExam(horaire);
    }

    private void createSeparator() {
        this.separator = new Separator(Orientation.HORIZONTAL);
        this.separator.setPadding(new Insets(0.0, 80.0, 0.0, 80.0));
    }

    @Override
    public List<Node> getPages() {
        List<Node> pages = new ArrayList<>();
        pages.add(this);
        return pages;
    }

    @Override
    public Paper getPreferredPaperFormat() {
        return Paper.A5;
    }

    @Override
    public PageOrientation getPreferredPageOrientation() {
        return PageOrientation.LANDSCAPE;
    }
}