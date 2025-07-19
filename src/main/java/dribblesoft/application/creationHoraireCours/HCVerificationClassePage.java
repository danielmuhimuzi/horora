package dribblesoft.application.creationHoraireCours;

import dribblesoft.DataRepresntation.DataModel.*;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.algorithms.hc.exceptions.CHCVerExc;
import dribblesoft.application.dialogBoxes.ErrorDialog;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.myControls.MyLabel;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.application.utilities.Fonts;
import dribblesoft.flyWeight.FlyWeight;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.ComboBoxTableCell;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Background;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.Objects;

public class HCVerificationClassePage extends ScrollPane {

    private final CHCVerExc exc;
    private Classe classe;
    private final ArrayList<Cours> listCours = new ArrayList<>();
    private final Label lNbrHeures;
    private final Label lChargeHor;
    private final VBox content = new VBox();
    private final TableView<Cours> tv = new TableView<>();
    private final HBox titleBox = new HBox();
    private int charge = 0;
    private String msgText = "";

    public HCVerificationClassePage(CHCVerExc exc) {
        this.exc = exc;

        try {
            this.classe = (Classe) FlyWeight.getFlyWeight(2).get(exc.getClasse());
            for (BaseDataModel base : FlyWeight.getFlyWeight(1).getForEach(this.classe.getListeCours())) {
                listCours.add((Cours) base);
            }
        } catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
        } catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }

        this.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/application/cssFiles/my-table-view-style.css")).toExternalForm());
        this.setFitToWidth(true);

        this.lNbrHeures = new MyLabel("Nombre d'heures disponibles à l'horaire : " + exc.getNombreHeures() + " heures");
        this.lChargeHor = new MyLabel();

        createTitleBox();
        computeChargeHoraire();
        createTable();
        createContent();
    }

    private void createTitleBox() {
        titleBox.setPadding(new Insets(5, 0, 15, 0));
        titleBox.setAlignment(Pos.CENTER);

        String title = "";
        try {
            Option opt = (Option) FlyWeight.getFlyWeight(22).get(classe.getOption().getValeur());
            title += classe.getDegre().getValeur().chiffre() + "e " + opt.getAbreviation().getValeur();
            String ordre = classe.getOrdre().getValeur();
            if (ordre != null && !ordre.isEmpty()) {
                title += " " + ordre;
            }
        } catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
        } catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }

        Label lTitle = new Label(title);
        lTitle.setFont(Fonts.getFont(4));
        titleBox.getChildren().addAll(lTitle, new Separator(Orientation.HORIZONTAL));
    }

    private void computeChargeHoraire() {
        charge = 0;
        try {
            for (Cours cours : listCours) {
                charge += cours.getContrCours().getNbrHeures().getValeur();
            }
        } catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
        } catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }

        lChargeHor.setText("Volume horaire total des cours : " + charge + " heures");

        int vol = exc.getNombreHeures();
        if (charge > vol) {
            msgText = "Il semble que le volume horaire total de tous les cours soit plus élevé que le nombre total d'heures disponibles par semaine.\nVeuillez ajuster les volumes horaires des cours là où c'est nécessaire afin d'égaliser les deux nombres.";
        } else if (charge < vol) {
            msgText = "Il semble que le nombre total d'heures disponibles soit plus élevé que le volume horaire total des cours.\nVeuillez ajuster les volumes horaires pour égaliser les deux.";
        }

        msgText += "\n\nPour modifier le volume horaire ou le nombre d'heures par séance, cliquez trois fois dans la cellule concernée.";
    }

    private void createTable() {
        tv.setEditable(true);
        tv.setMaxWidth(800);
        tv.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        TableColumn<Cours, String> coursCol = new TableColumn<>("Cours");
        coursCol.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getNom().getValeur() + " (" + cell.getValue().getAbrege().getValeur() + ")"));

        TableColumn<Cours, Number> nbrHCol = new TableColumn<>("Volume horaire");
        nbrHCol.setCellValueFactory(cell -> {
            try {
                return new SimpleIntegerProperty(cell.getValue().getContrCours().getNbrHeures().getValeur());
            } catch (DatabaseAccessException | TriggerException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e instanceof DatabaseAccessException ? ((DatabaseAccessException) e).getSource() : null);
                return null;
            }
        });
        nbrHCol.setCellFactory(ComboBoxTableCell.forTableColumn(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15));
        nbrHCol.setOnEditCommit(event -> {
            Cours cours = event.getRowValue();
            int nbrH = event.getNewValue().intValue();
            try {
                int nbrHC = cours.getContrCours().getNbrHeuresCons().getValeur();
                if (nbrH % nbrHC != 0) {
                    new ErrorDialog(msgText).showAndWait();
                }
                cours.getContrCours().setNbrHeures(nbrH);
                computeChargeHoraire();
            } catch (DatabaseAccessException | TriggerException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e instanceof DatabaseAccessException ? ((DatabaseAccessException) e).getSource() : null);
            }
        });

        TableColumn<Cours, Number> nbrHCCol = new TableColumn<>("Nbr d'heures par séance");
        nbrHCCol.setCellValueFactory(cell -> {
            try {
                return new SimpleIntegerProperty(cell.getValue().getContrCours().getNbrHeuresCons().getValeur());
            } catch (DatabaseAccessException | TriggerException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e instanceof DatabaseAccessException ? ((DatabaseAccessException) e).getSource() : null);
                return null;
            }
        });
        nbrHCCol.setCellFactory(ComboBoxTableCell.forTableColumn(1, 2, 3, 4, 5));
        nbrHCCol.setOnEditCommit(event -> {
            Cours cours = event.getRowValue();
            int nbrHC = event.getNewValue().intValue();
            try {
                int nbrH = cours.getContrCours().getNbrHeures().getValeur();
                if (nbrH % nbrHC != 0) {
                    new ErrorDialog(msgText).showAndWait();
                }
                cours.getContrCours().setNbrHeuresCons(nbrHC);
            } catch (DatabaseAccessException | TriggerException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e instanceof DatabaseAccessException ? ((DatabaseAccessException) e).getSource() : null);
            }
        });

        tv.getColumns().addAll(coursCol, nbrHCol, nbrHCCol);
        tv.getItems().addAll(listCours);
    }

    private void createContent() {
        content.setAlignment(Pos.CENTER_LEFT);
        content.setSpacing(15);
        content.setPadding(new Insets(20, 40, 20, 40));
        content.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        content.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, 15, 0, 5, 5));

        content.getChildren().addAll(titleBox, lNbrHeures, lChargeHor, tv);
        this.setContent(content);
    }

    public boolean chargeHoraireCompatible() {
        return this.charge == this.exc.getNombreHeures();
    }

    public boolean areContraintesCoursCorrect() {
        ArrayList<Integer> listIndices = new ArrayList<>();
        int index = 0;
        for (Cours cours : listCours) {
            try {
                ContrainteCours cc = cours.getContrCours();
                if (cc.getNbrHeures().getValeur() % cc.getNbrHeuresCons().getValeur() != 0) {
                    listIndices.add(index);
                }
            } catch (DatabaseAccessException | TriggerException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e instanceof DatabaseAccessException ? ((DatabaseAccessException) e).getSource() : null);
            }
            index++;
        }

        if (listIndices.isEmpty()) return true;
        tv.getSelectionModel().selectIndices(-1, listIndices.stream().mapToInt(i -> i).toArray());
        return false;
    }

    public void update() {
        for (Cours cours : listCours) {
            try {
                cours.update();
            } catch (DatabaseAccessException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.UPDATE, e.getSource());
            } catch (TriggerException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
            }
        }
    }
}