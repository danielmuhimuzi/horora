package dribblesoft.application.creationHoraireExamen;

import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Option;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.algorithms.hc.verification.HECVer;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.myControls.MyLabel;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.application.utilities.Fonts;
import dribblesoft.flyWeight.FlyWeight;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

public class HEVerificationClassePage extends VBox {
    private final Classe classe;
    private final HECVer ver;

    public HEVerificationClassePage(HECVer ver) {
        super(15.0);
        this.ver = ver;
        this.classe = ver.getClasse();

        this.setAlignment(Pos.TOP_CENTER);
        this.setPadding(new Insets(25.0, 40.0, 25.0, 40.0));
        this.setBackground(new Background(new BackgroundFill[]{Backgrounds.get(2)}));
        this.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15.0, 0.0, 5.0, 5.0));

        this.buildUI();
    }

    private void buildUI() {
        String nom = "";
        try {
            Option opt = (Option) FlyWeight.getFlyWeight(22).get(classe.getOption().getValeur());
            nom = classe.getDegre().getValeur().chiffre() + "e " + opt.getAbreviation().getValeur();
            String ordre = classe.getOrdre().getValeur();
            if (ordre != null && !ordre.isEmpty()) {
                nom += " " + ordre;
            }
        } catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
        } catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }

        Label title = new Label(nom);
        title.setFont(Fonts.getFont(4));
        this.getChildren().add(title);

        if (ver.isInvalid()) {
            Text text = new Text(ver.getAllMessages());
            text.setWrappingWidth(600.0);
            text.setTextAlignment(TextAlignment.LEFT);
            text.setStyle("-fx-fill: #333333; -fx-font-size: 13px;");

            VBox wrapper = new VBox(text);
            wrapper.setAlignment(Pos.CENTER);
            wrapper.setPadding(new Insets(10.0, 50.0, 10.0, 50.0));
            this.getChildren().add(wrapper);
        } else {
            MyLabel okLabel = new MyLabel("Aucune erreur détectée. L'horaire d'examen est compatible avec les contraintes des cours.");
            this.getChildren().add(okLabel);
        }
    }

    public HECVer getVer() {
        return this.ver;
    }
}