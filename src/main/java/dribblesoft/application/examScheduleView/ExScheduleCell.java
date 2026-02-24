package dribblesoft.application.examScheduleView;

import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DataRepresntation.DataModel.HoraireExamenData;
import dribblesoft.DataRepresntation.DataModel.Option;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Screen;

import java.util.List;

public class ExScheduleCell extends ExSchComponent {

    private final VBox container;
    private int type;

    public ExScheduleCell() {
        this.computeSizes();
        this.container = new VBox();
        this.container.setSpacing(3.0);
        this.paint();
        this.getChildren().add(container);
    }

    private void computeSizes() {
        double dpi = Screen.getPrimary().getDpi();
        double width = 1.062992125984252 * dpi;      // ≈ 27 mm
        double height = 0.4724409448818898 * dpi;    // ≈ 12 mm

        this.setPrefSize(width, height);
        //this.setMaxSize(Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY);
        //this.setMinSize(Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY);
    }

    public void paint() {
        Background fill = new Background(
                new BackgroundFill(Color.WHITE, CornerRadii.EMPTY, Insets.EMPTY)
        );
        this.setBackground(fill);
        this.container.setBackground(fill);

        BorderStroke stroke = new BorderStroke(
                Color.BLACK,
                BorderStrokeStyle.SOLID,
                CornerRadii.EMPTY,
                new BorderWidths(0.0, 1.0, 1.0, 1.0),
                Insets.EMPTY
        );
        this.setBorder(new Border(stroke));

        this.container.setBorder(null);
        this.container.setAlignment(Pos.CENTER);
        this.container.setMaxSize(Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY);
        this.container.setMinSize(Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY);
    }

    public void populate(List<HoraireExamenData> dataList) {
        for( HoraireExamenData data : dataList) {
            if (data != null && data.getCours() != 0) {
                try {
                    Cours cours = (Cours) FlyWeight.getFlyWeight(1).get(data.getCours());
                    Label nLabel = new Label(cours.getAbrege().getValeur());

                    if (this.type == 2) {
                        Classe classe = (Classe) FlyWeight.getFlyWeight(2).get(data.getClasse());
                        Option opt = (Option) FlyWeight.getFlyWeight(22).get(classe.getOption().getValeur());

                        String nomClasse = classe.getDegre().getValeur().chiffre() + "e " + opt.getAbreviation().getValeur();
                        String ordre = classe.getOrdre().getValeur();

                        if (ordre != null && !ordre.isEmpty()) {
                            nomClasse += " " + ordre;
                        }

                        String courseText = nLabel.getText();
                        nLabel.setText(courseText + " (" + nomClasse + ")");
                    }

                    this.container.getChildren().add(nLabel);

                } catch (DatabaseAccessException e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
                } catch (TriggerException e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
                }
            }
        }
    }

    public VBox getContainer() {
        return container;
    }

    public void setType(int type) {
        this.type = type;
    }
}