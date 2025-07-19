package dribblesoft.application.creationHoraireCours;

import dribblesoft.DataRepresntation.DataModel.ContrainteCours;
import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.myControls.InfoButton;
import dribblesoft.application.myControls.MyLabel;
import javafx.geometry.Insets;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;

public class HCContrainteCoursCreation extends TitledPane {

    private final Cours cours;
    private final ContrainteCours contr;
    private final ComboBox<Integer> cbNbrHeures;
    private final ComboBox<Integer> cbNbrHeuresCons;

    public HCContrainteCoursCreation(Cours cours) throws DatabaseAccessException, TriggerException {
        this.cours = cours;
        this.contr = cours.getContrCours();

        String nom = cours.getNom().getValeur() + " (" + cours.getAbrege().getValeur() + ") ";
        Label lNbrHeures = new MyLabel("Volume horaire par semaine :");
        Label lNbrHeuresCons = new MyLabel("Heures consécutives par séance :");

        this.cbNbrHeures = new ComboBox<>();
        for (int i = 1; i <= 15; i++) {
            cbNbrHeures.getItems().add(i);
        }
        cbNbrHeures.setPrefWidth(200.0);
        cbNbrHeures.setOnAction(e -> contr.setNbrHeures(cbNbrHeures.getValue()));

        this.cbNbrHeuresCons = new ComboBox<>();
        for (int i = 1; i <= 15; i++) {
            cbNbrHeuresCons.getItems().add(i);
        }
        cbNbrHeuresCons.setPrefWidth(200.0);
        cbNbrHeuresCons.setOnAction(e -> contr.setNbrHeuresCons(cbNbrHeuresCons.getValue()));

        InfoButton infoNbrHeures = getInfoButton();

        String text2 = """
                Le nombre d'heures consécutives indique combien d'heures ce cours est censé être dispensé en une seule séance.
                Par exemple, un cours avec 6 heures de volume horaire hebdomadaire et 2 heures consécutives aura 3 séances dans la semaine.
                Cette valeur influence directement la structure de l'emploi du temps.
                Assurez-vous qu'elle divise le volume horaire total.""";
        InfoButton infoNbrHeuresCons = new InfoButton("Heures consécutives", text2);

        GridPane content = new GridPane();
        content.setHgap(30.0);
        content.setVgap(20.0);
        content.setPadding(new Insets(20.0));

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setHgrow(Priority.NEVER);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setHgrow(Priority.ALWAYS);
        content.getColumnConstraints().addAll(col1, col2);

        content.add(lNbrHeures, 0, 0);
        content.add(cbNbrHeures, 1, 0);
        content.add(infoNbrHeures, 2, 0);

        content.add(lNbrHeuresCons, 0, 1);
        content.add(cbNbrHeuresCons, 1, 1);
        content.add(infoNbrHeuresCons, 2, 1);

        this.cbNbrHeures.getSelectionModel().select(contr.getNbrHeures().getValeur());
        this.cbNbrHeuresCons.getSelectionModel().select(contr.getNbrHeuresCons().getValeur());

        this.setText(nom);
        this.setContent(content);

        this.expandedProperty().addListener((obs, wasExpanded, isNowExpanded) -> {
            if (!isNowExpanded) {
                checkValidityAndShowDialog();
            }
        });

        this.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null && this.isExpanded()) {
                this.setExpanded(false);
                checkValidityAndShowDialog();
            }
        });
    }

    private static InfoButton getInfoButton() {
        String text1 = """
                Le volume horaire représente le nombre total d'heures de cours à dispenser par semaine pour ce cours.
                Ce nombre est utilisé pour répartir le cours sur plusieurs jours dans l'horaire.
                Un volume plus élevé signifie que le cours sera présent plus souvent dans la semaine.
                Il est essentiel de bien le définir pour garantir une répartition équilibrée.""";
        return new InfoButton("Volume horaire hebdomadaire", text1);
    }

    private void checkValidityAndShowDialog() {
        if (!isValid()) {
            SaveLogicContrainteCours logic = new SaveLogicContrainteCours();
            logic.setValid(false);
            logic.handleSave();
            logic.getDialog().showAndWait();
        }
    }

    public boolean isValid() {
        int nbrH = contr.getNbrHeures().getValeur();
        int nbrHC = contr.getNbrHeuresCons().getValeur();
        return nbrH % nbrHC == 0;
    }

    public Cours getCours() {
        return cours;
    }

    public ContrainteCours getContr() {
        return contr;
    }
}