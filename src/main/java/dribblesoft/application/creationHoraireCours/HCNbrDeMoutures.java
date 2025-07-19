package dribblesoft.application.creationHoraireCours;

import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.myControls.InfoButton;
import dribblesoft.application.myControls.MyLabel;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.flyWeight.FlyWeight;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Background;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class HCNbrDeMoutures extends VBox {

    private final ComboBox<Integer> box = new ComboBox<>();
    private RadioButton rb1;
    private RadioButton rb2;
    private int nbrOfStruct;
    private boolean useStructInDB;
    private boolean noStructsInDatabase = false;

    public HCNbrDeMoutures() {
        this.setSpacing(30.0);
        this.setAlignment(Pos.CENTER);
        this.setPadding(new Insets(40));
        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15.0, 0.0, 5.0, 5.0));

        // ComboBox setup
        box.getItems().addAll(1, 2, 3, 4, 5);
        box.getSelectionModel().select(Integer.valueOf(1));
        nbrOfStruct = 1;
        useStructInDB = false;

        box.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if(newV != null)
                nbrOfStruct = newV;
        });

        Label label = new MyLabel("Nombre de moutures :");
        HBox hBox = new HBox(label, box);
        hBox.setSpacing(30.0);
        hBox.setPadding(new Insets(0, 50, 0, 50));
        hBox.setAlignment(Pos.CENTER);

        InfoButton info = new InfoButton("Nombre de mouture d'horaires", getInfoText());
        createRadioButtons();

        this.getChildren().addAll(rb1, rb2, hBox, new HBox(), info);
    }

    private void createRadioButtons() {
        rb1 = new RadioButton("Utiliser la(les) mouture(s) existante(s)");
        rb2 = new RadioButton("Créer une(des) nouvelle(s) mouture(s)");

        rb1.selectedProperty().addListener((obs, ov, nv) -> {
            if (nv != null && nv) {
                box.getSelectionModel().select(null);
                useStructInDB = true;
            } else {
                box.getSelectionModel().select(0);
                useStructInDB = false;
            }
            box.setDisable(nv != null && nv);
        });

        ToggleGroup toggleGroup = new ToggleGroup();
        toggleGroup.getToggles().addAll(rb1, rb2);

        try {
            if (FlyWeight.getFlyWeight(23).getValues().isEmpty()) {
                toggleGroup.selectToggle(rb2);
                noStructsInDatabase = true;
            } else {
                toggleGroup.selectToggle(rb1);
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }

    private String getInfoText() {
        return "Les moutures d’horaires de cours diffèrent parfois d’une classe à une autre. Par exemple, les classes de l’éducation de base peuvent avoir moins d’heures de cours par jour par rapport à celles des humanités, les classes des options techniques peuvent avoir plus d’heures de cours par rapport à celles d’autres options, etc.";
    }

    public int getNbrOfStruct() {
        return nbrOfStruct;
    }

    public boolean isUsingExistingStructs() {
        return useStructInDB;
    }

    public boolean isNoStructsInDatabase() {
        return noStructsInDatabase;
    }
}