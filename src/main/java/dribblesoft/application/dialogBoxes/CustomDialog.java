package dribblesoft.application.dialogBoxes;

import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.stages.MainStage;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.application.utilities.Fonts;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public abstract class CustomDialog extends Stage {

    private final HBox titleArea;
    private final Text content;
    private final HBox buttonsArea;

    public CustomDialog(String title, String header, String message) {
        this.initStyle(StageStyle.UTILITY);
        this.initModality(Modality.APPLICATION_MODAL);
        this.initOwner(MainStage.getInstance());
        this.setTitle(title);
        this.getIcons().add(new Image("/application/icons/logo_horora_titlebar.png"));
        this.setWidth(600.0);
        this.setHeight(320.0);

        BorderPane root = new BorderPane();
        root.setBackground(new Background(new BackgroundFill[] { Backgrounds.get(2) }));
        root.setPadding(new Insets(15.0));
        this.setScene(new Scene(root));

        this.titleArea = new HBox();
        this.titleArea.setPadding(new Insets(0.0, 0.0, 10.0, 0.0));
        this.titleArea.setAlignment(Pos.CENTER);

        Label headerLabel = new Label(header);
        headerLabel.setFont(Fonts.getFont(1));
        this.titleArea.getChildren().add(headerLabel);

        VBox contentArea = new VBox();
        contentArea.setSpacing(10.0);
        contentArea.setPadding(new Insets(0.0, 0.0, 10.0, 0.0));

        this.content = new Text(message);
        this.content.setFont(Fonts.getFont(3));
        this.content.wrappingWidthProperty().bind(this.widthProperty().subtract(60));
        VBox.setVgrow(this.content, Priority.ALWAYS);

        contentArea.getChildren().add(this.content);

        this.buttonsArea = new HBox(10.0);
        this.buttonsArea.setAlignment(Pos.CENTER);

        root.setTop(this.titleArea);
        root.setCenter(contentArea);
        root.setBottom(this.buttonsArea);
    }

    public HBox getTitleArea() {
        return titleArea;
    }

    public Text getContent() {
        return content;
    }

    public HBox getButtonsArea() {
        return buttonsArea;
    }

    public void setButtons(MyButton... buttons) {
        buttonsArea.getChildren().setAll(buttons);
    }
}