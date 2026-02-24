package dribblesoft.application.scheduleView;

import dribblesoft.DataRepresntation.DataModel.*;
import dribblesoft.DataRepresntation.Horaire_Cours.HCours;
import dribblesoft.DataRepresntation.Horaire_Cours.HoraireCours;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.flyWeight.FlyWeight;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.OverrunStyle;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Screen;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ScheduleCell extends Pane {
    private final Rectangle shape;
    private final VBox container;
    private double height;
    private double width;
    private Background fill;

    private final ReadOnlyBooleanWrapper selected;
    private int jour;

    public ScheduleCell() {
        super();
        this.selected = new ReadOnlyBooleanWrapper(false);
        this.computeSizes();
        this.shape = new Rectangle(this.width, this.height);
        this.container = new VBox();
        this.container.setPrefSize(this.width, this.height);
        this.container.setMaxSize(this.width, this.height);
        this.container.setMinSize(this.width, this.height);
        this.paint();
        this.getChildren().addAll(shape, container);
    }

    private void computeSizes() {
        double dpi = Screen.getPrimary().getDpi();
        this.width = 27/25.4* dpi;
        this.height = 12/25.4* dpi;
        this.setPrefHeight(this.height);
        this.setPrefWidth(this.width);
        this.setMaxHeight(Region.USE_PREF_SIZE);
        this.setMinHeight(Region.USE_PREF_SIZE);
        this.setMaxWidth(Region.USE_PREF_SIZE);
        this.setMinWidth(Region.USE_PREF_SIZE);


    }

    private void paint() {
        fill = new Background(new BackgroundFill(Color.WHITE, new CornerRadii(0), new Insets(0)));
        this.setBackground(fill);
        this.container.setBackground(fill);
        this.shape.setFill(Color.TRANSPARENT);
        this.shape.setStroke(Color.BLACK);

        this.shape.setStroke(null);
        this.container.setBorder(null);
        this.container.setAlignment(Pos.CENTER);
        this.container.layoutXProperty().bind(this.shape.layoutXProperty().add(1));
        this.container.layoutYProperty().bind(this.shape.layoutYProperty().add(1));
        this.container.prefHeightProperty().bind(this.shape.heightProperty().add(-2));
        this.container.prefWidthProperty().bind(this.shape.widthProperty().add(-2));
        this.container.setMaxHeight(USE_PREF_SIZE);
        this.container.setMaxWidth(USE_PREF_SIZE);
        this.container.setMinHeight(USE_PREF_SIZE);
        this.container.setMinWidth(USE_PREF_SIZE);
    }

    public void populate(HCours hCours, int type) {
        if(hCours != null)
            try {
                Cours cours = (Cours) FlyWeight.getFlyWeight(FlyWeight.COURS).get(hCours.getCours());
                ContrainteClasse ctrCl = (ContrainteClasse) FlyWeight.getFlyWeight(FlyWeight.TRONC_COMMUN).get(hCours.getCours());
                List<Integer> listClasses = new ArrayList<>();

                if(ctrCl == null){
                    listClasses.add(hCours.getClasse());
                } else {
                    listClasses.addAll(ctrCl.getListClasse());
                }

                String coursName = cours.getAbrege().getValeur();
                StringBuilder classeName = new StringBuilder();

                for(int i = 0; i < listClasses.size(); i++) {
                    Classe classe = (Classe) FlyWeight.getFlyWeight(FlyWeight.CLASSE).get(listClasses.get(i));
                    Option opt = (Option) FlyWeight.getFlyWeight(FlyWeight.OPTION).get(classe.getOption().getValeur());
                    int dg = classe.getDegre().getValeur().chiffre();
                    String ordre = classe.getOrdre().getValeur();

                    if (ordre == null | Objects.equals(ordre, ""))
                        classeName.append(dg).append(opt.getAbreviation().getValeur());
                    else classeName.append(dg).append(opt.getAbreviation().getValeur()).append(" ").append(ordre);

                    if(i+1 < listClasses.size()){
                        classeName.append(", ");
                    }
                }

                Label lClasse = new Label(classeName.toString());
                lClasse.setAlignment(Pos.BASELINE_CENTER);
                lClasse.setEllipsisString("...");
                lClasse.setTextOverrun(OverrunStyle.CENTER_ELLIPSIS);
                lClasse.setStyle("-fx-font-style: italic; -fx-font-size: 70%;");

                Label lCours = new Label(coursName);
                lCours.setAlignment(Pos.BASELINE_CENTER);

                Prof prof = (Prof) FlyWeight.getFlyWeight(FlyWeight.PROF).get(hCours.getProf());
                String profName = prof.getPrenom().getValeur();

                Label lProf = new Label(profName);
                lProf.setAlignment(Pos.BASELINE_CENTER);
                lProf.setStyle("-fx-font-style: italic; -fx-font-size: 75%;");

                if(type == HoraireCours.TYPE_CLASSE) {
                    this.container.getChildren().addAll(lCours, lProf);
                } else if(type == HoraireCours.TYPE_PROF)
                    this.container.getChildren().addAll(lCours, lClasse);
            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
            }
    }

    public boolean getSelected() {
        return this.selected.get();
    }

    public void setSelected(boolean selected) {
        this.selected.set(selected);
    }

    public ReadOnlyBooleanProperty selectedProperty() {
        return this.selected.getReadOnlyProperty();
    }

    public void enableSelection() {
        this.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                // TODO Auto-generated method stub
                if(event.getButton() == MouseButton.PRIMARY) {
                    selected.set(!selected.get());
                }
            }
        });

        this.selected.addListener((obs, oldV, newV) -> {
            if(newV) {
                Background bg = new Background(Backgrounds.get(Backgrounds.NODES));
                this.container.setBackground(bg);
            } else this.container.setBackground(fill);
        });
    }

    public int getJour() {
        return jour;
    }

    public void setJour(int jour) {
        this.jour = jour;
    }

    public void setText(String text) {
        this.container.getChildren().clear();
        this.container.getChildren().add(new Label(text));
    }
}