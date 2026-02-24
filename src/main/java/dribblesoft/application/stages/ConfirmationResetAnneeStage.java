package dribblesoft.application.stages;

import dribblesoft.DatabaseAccess.RootAccess.HororaConnection;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.dialogBoxes.HororaErrorAlert.HororaErrorType;
import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.myControls.MyLabel;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.application.utilities.Fonts;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.Background;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.sql.SQLException;

public class ConfirmationResetAnneeStage extends Stage {

    public ConfirmationResetAnneeStage() {
        setTitle("Nouvelle année scolaire");
        this.getIcons().add(new Image("/application/icons/logo_horora_titlebar.png"));
        initModality(Modality.APPLICATION_MODAL);

        VBox root = new VBox(20);
        root.setPadding(new Insets(25));
        root.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        root.setAlignment(Pos.CENTER);

        MyLabel title = new MyLabel("Confirmer la réinitialisation");
        title.setFont(Fonts.getFont(Fonts.MAIN_TITLE));

        Label message = new Label();
        message.setText(
                """
                        Cette opération supprimera définitivement toutes les données suivantes :
                        
                        - Les horaires des cours
                        - Les salles d'examens
                        - Les élèves
                        - Les horaires des examens
                        
                        Il faudra ensuite pour chaque classe, importer manuellement les nouvelle listes \
                        depuis des fichiers excel.
                        
                        Souhaitez-vous continuer ?"""
        );
        message.setFont(Fonts.getFont(Fonts.PLAIN_TEXT));
        message.setWrapText(true);

        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER);

        MyButton btnCancel = new MyButton("Annuler");
        btnCancel.setOnAction(e -> close());

        MyButton btnConfirm = new MyButton("Continuer");
        btnConfirm.setOnAction(e -> {
            try {
                // Use the cleanSchoolYear method from HororaConnection
                HororaConnection.getConnectionInstance().cleanSchoolYear();
                close();
            } catch (SQLException ex) {
                HororaErrorAlert.showError(HororaErrorType.GENERIC, ex);
            }
        });

        buttonBox.getChildren().addAll(btnCancel, btnConfirm);
        root.getChildren().addAll(title, message, buttonBox);

        Scene scene = new Scene(root, 600, 380);
        setScene(scene);
    }
}