package dribblesoft.application.tabulation.distribution;

import dribblesoft.DataRepresntation.horaireExamen.HoraireExamen;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.distributionExamens.Dispatch;
import dribblesoft.distributionExamens.Dispatching;
import dribblesoft.flyWeight.FlyWeight;
import javafx.geometry.Pos;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Background;
import javafx.scene.layout.VBox;

import java.util.ArrayList;

public class DistributionPerSalle extends ScrollPane {
    private final ArrayList<DistributionPage> pages;
    private Dispatching dispatching;
    private final VBox contentPane;
    private final int salle;
    private final int session;

    public DistributionPerSalle(int salle, int session) {
        this.pages = new ArrayList<>();
        this.contentPane = new VBox();
        this.salle = salle;
        this.session = session;

        this.createContent();
        this.createContentPane();

        this.setContent(this.contentPane);
    }

    private void createContent() {
        int fwArg = switch (session) {
            case HoraireExamen.SESSION_PREMIER_SEMESTRE -> FlyWeight.DISPATCHER_S1;
            case HoraireExamen.SESSION_SECOND_SEMESTRE -> FlyWeight.DISPATCHER_S2;
            default -> 0;
        };

        try {
            this.dispatching = (Dispatching) FlyWeight.getFlyWeight(fwArg).get(this.salle);

            for (Dispatch disp : this.dispatching.getDispatchData().values()) {
                DistributionPage page = new DistributionPage(disp);
                this.pages.add(page);
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }

    private void createContentPane() {
        this.contentPane.setAlignment(Pos.CENTER);
        this.contentPane.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.contentPane.setSpacing(20);
        this.contentPane.getChildren().addAll(this.pages);
    }
}