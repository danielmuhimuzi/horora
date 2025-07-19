package dribblesoft.application.panes;

import dribblesoft.application.myControls.MyLabel;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.application.utilities.Fonts;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.Background;
import javafx.scene.layout.VBox;

public class ContactPane extends VBox {

    private ContactPane() {
        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.setSpacing(15);
        this.setPadding(new Insets(40));
        this.setAlignment(Pos.TOP_CENTER);

        MyLabel title = new MyLabel("Contactez-nous");
        title.setFont(Fonts.getFont(Fonts.MAIN_TITLE));

        MyLabel email = new MyLabel("Mail : dribblesoft_soft@gmail.com");
        MyLabel website = new MyLabel("Web : www.dribblesoft.com");
        MyLabel phone = new MyLabel("Téléphone : 0970553075");
        MyLabel whatsapp = new MyLabel("WhatsApp : 0901518795");

        this.getChildren().addAll(title, email, website, phone, whatsapp);
    }

    private static ContactPane instance;

    public static ContactPane getInstance() {
        if (instance == null) {
            instance = new ContactPane();
        }
        return instance;
    }
}