package dribblesoft.application.dialogBoxes;

import dribblesoft.application.myControls.MyButton;
import javafx.stage.Stage;

public class SaveMessageDialog extends CustomDialog {
    public SaveMessageDialog(Stage owner) {
        super(
                "Confirmation d'enregistrement",
                "Succès de l'enregistrement",
                "Les données ont été enregistrées avec succès."
        );

        MyButton ok = new MyButton("Ok");
        ok.setOnAction(e -> this.close());

        this.setButtons(ok);
    }
}