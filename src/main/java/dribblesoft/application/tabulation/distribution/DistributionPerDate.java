package dribblesoft.application.tabulation.distribution;


import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.horaireExamen.HoraireExamen;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.distributionExamens.Dispatching;
import dribblesoft.flyWeight.FlyWeight;
import javafx.geometry.Pos;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Background;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.ArrayList;

public class DistributionPerDate extends ScrollPane {
    private final ArrayList<DistributionPage> pages;
    private final ArrayList<Dispatching> dispatchingArray;
    private final VBox contentPane;
    private final LocalDate date;
    private final int session;

    public DistributionPerDate(LocalDate date, int session) {
        this.pages = new ArrayList<>();
        this.dispatchingArray = new ArrayList<>();
        this.contentPane = new VBox();
        this.date = date;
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
            ArrayList<BaseDataModel> dispatchingArrayBase =
                    new ArrayList<>(FlyWeight.getFlyWeight(fwArg).getValues());

            for (BaseDataModel base : dispatchingArrayBase) {
                Dispatching disp = (Dispatching) base;
                this.dispatchingArray.add(disp);

                DistributionPage page = new DistributionPage(disp.getData(date));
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