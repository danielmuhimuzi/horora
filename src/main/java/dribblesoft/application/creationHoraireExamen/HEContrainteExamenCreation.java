package dribblesoft.application.creationHoraireExamen;

import dribblesoft.DataRepresntation.DataModel.ContrainteExamen;
import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.myControls.InfoButton;
import dribblesoft.application.myControls.MyLabel;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.IntegerBinding;
import javafx.beans.binding.ObjectBinding;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TitledPane;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.*;

public class HEContrainteExamenCreation extends TitledPane {
    private final Cours cours;
    private final ContrainteExamen contrEx;

    public HEContrainteExamenCreation(Cours cours) throws DatabaseAccessException, TriggerException {
        this.cours = cours;
        this.contrEx = cours.getContrEx();

        String nom = cours.getNom().getValeur() + " (" + cours.getAbrege().getValeur() + ") ";
        this.setText(nom);

        Label lStatutEx = new MyLabel("Statut : ");
        Label lImportance = new MyLabel("Importance : ");

        RadioButton rbNoEx = new RadioButton("Pas d'examen");
        RadioButton rbHorsS = new RadioButton("Hors session");
        RadioButton rbOrdin = new RadioButton("Ordinaire");

        ToggleGroup tgStatutEx = new ToggleGroup();
        rbNoEx.setToggleGroup(tgStatutEx);
        rbHorsS.setToggleGroup(tgStatutEx);
        rbOrdin.setToggleGroup(tgStatutEx);

        switch (contrEx.getStatutEx().getValeur()) {
            case 1 -> rbNoEx.setSelected(true);
            case 2 -> rbOrdin.setSelected(true);
            case 3 -> rbHorsS.setSelected(true);
        }

        HBox hbStatutEx = new HBox(35, rbOrdin, rbHorsS, rbNoEx);
        hbStatutEx.setAlignment(Pos.BASELINE_LEFT);
        hbStatutEx.setPadding(new Insets(0, 0, 0, 30));

        RadioButton rbBlocus = new RadioButton("Blocus");
        RadioButton rbMajeur = new RadioButton("Majeur");
        RadioButton rbMineur = new RadioButton("Mineur");

        ToggleGroup tgImportance = new ToggleGroup();
        rbBlocus.setToggleGroup(tgImportance);
        rbMajeur.setToggleGroup(tgImportance);
        rbMineur.setToggleGroup(tgImportance);

        switch (contrEx.getImportance().getValeur()) {
            case BLOCUS -> rbBlocus.setSelected(true);
            case MAJEUR -> rbMajeur.setSelected(true);
            case MINEUR -> rbMineur.setSelected(true);
        }

        HBox hbImportance = new HBox(35, rbMajeur, rbMineur, rbBlocus);
        hbImportance.setAlignment(Pos.BASELINE_LEFT);
        hbImportance.setPadding(new Insets(0, 0, 0, 30));

        InfoButton statutExInfo = new InfoButton(
                "Examen (Statut du cours)",
                "La plupart des cours ont un examen ordinaire, d'autres passent en hors session et il y en a même qui n'ont pas du tout d'examen.\nSpécifiez le statut d'examen pour chaque cours et l'algorithme qui crée l'horaire des examens en tiendra compte."
        );

        InfoButton importanceInfo = new InfoButton(
                "Examen (Importance du cours)",
                "Certains cours nécessitent une journée de blocus pour la préparation.\nD'autres sont mineurs et peuvent être alignés avec un cours majeur sans submerger l'élève.\nPar exemple : physique + civisme le même jour est acceptable.\nL'algorithme respectera vos choix."
        );

        IntegerProperty pStatusEx = new SimpleIntegerProperty();
        IntegerBinding statutBinding = (IntegerBinding) Bindings
                .when(tgStatutEx.selectedToggleProperty().isEqualTo(rbNoEx)).then(1)
                .otherwise(Bindings
                        .when(tgStatutEx.selectedToggleProperty().isEqualTo(rbOrdin)).then(2)
                        .otherwise(3));
        pStatusEx.bind(statutBinding);

        ObjectProperty<ContrainteExamen.Importance> pImportance = new SimpleObjectProperty<>();
        ObjectBinding<ContrainteExamen.Importance> importanceBinding = Bindings
                .when(tgImportance.selectedToggleProperty().isEqualTo(rbBlocus)).then(ContrainteExamen.Importance.BLOCUS)
                .otherwise(Bindings
                        .when(tgImportance.selectedToggleProperty().isEqualTo(rbMajeur)).then(ContrainteExamen.Importance.MAJEUR)
                        .otherwise(ContrainteExamen.Importance.MINEUR));
        pImportance.bind(importanceBinding);

        pStatusEx.addListener((obs, oldV, newV) -> contrEx.setStatutEx((Integer) newV));
        pImportance.addListener((obs, oldV, newV) -> contrEx.setImportance(newV));

        GridPane content = new GridPane();
        content.setPadding(new Insets(25));
        content.setHgap(30);
        content.setVgap(15);
        content.addRow(0, lStatutEx, statutExInfo);
        content.add(hbStatutEx, 0, 1, 4, 1);
        content.addRow(2, lImportance, importanceInfo);
        content.add(hbImportance, 0, 3, 4, 1);

        content.getColumnConstraints().addAll(
                createColumn(HPos.LEFT, Priority.NEVER),
                createColumn(HPos.CENTER, Priority.SOMETIMES),
                createColumn(HPos.CENTER, Priority.ALWAYS),
                createColumn(HPos.LEFT, Priority.SOMETIMES)
        );

        for (int i = 0; i < 4; i++) {
            RowConstraints row = new RowConstraints();
            row.setValignment(VPos.CENTER);
            row.setVgrow(Priority.NEVER);
            content.getRowConstraints().add(row);
        }

        this.setContent(content);

        this.expandedProperty().addListener((obs, wasExpanded, isNowExpanded) -> {
           this.contrEx.setStatutEx(pStatusEx.get());
           this.contrEx.setImportance(pImportance.get());
        });
    }

    private ColumnConstraints createColumn(HPos hAlign, Priority hGrow) {
        ColumnConstraints col = new ColumnConstraints();
        col.setHalignment(hAlign);
        col.setHgrow(hGrow);
        return col;
    }

    public Cours getCours() {
        return cours;
    }

    public ContrainteExamen getContrEx() {
        return contrEx;
    }
}