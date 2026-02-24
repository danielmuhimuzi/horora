package dribblesoft.application.panes.update;

import dribblesoft.DataRepresntation.general.GeneralInfo;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.myControls.MyButton;
import dribblesoft.application.myControls.MyLabel;
import dribblesoft.application.utilities.Backgrounds;
import dribblesoft.application.utilities.Fonts;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Background;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.stage.Stage;

public class MEcole extends GridPane {

    private GeneralInfo ecole;

    private Label lTitle;
    private TextField tfNomEcole;
    private ComboBox<String> cbAnneeScolaire;
    private ComboBox<String> cbProvince;
    private TextField tfVille;
    private TextField tfCommune;
    private TextField tfAdresse;
    private TextField tfMail;
    private TextField tfWebsite;
    private TextField tfTele;

    private MyButton save;

    private boolean isNomEcoleValid;
    private boolean isAnneeScolaireValid;
    private boolean isProvinceValid;
    private boolean isVilleValid;

    private Stage owner;

    public MEcole() {
        super();

        try {
            this.ecole = GeneralInfo.get();
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }

        this.setBackground(new Background(Backgrounds.get(Backgrounds.CONTAINEUR)));
        this.setPadding(new Insets(0, 0, 0, 200));

        createNodes();
        layingoutNodes();
        fillFields();
    }

    private void createNodes() {
        lTitle = new Label("Modification de l'école");
        lTitle.setFont(Fonts.getFont(Fonts.MAIN_TITLE));

        tfNomEcole = new TextField();

        cbAnneeScolaire = new ComboBox<>();
        for (int year = 2023; year <= 2044; year++) {
            cbAnneeScolaire.getItems().add(year + "-" + (year + 1));
        }
        cbAnneeScolaire.setVisibleRowCount(5);

        cbProvince = new ComboBox<>();
        cbProvince.getItems().addAll(
                "KINSHASA", "HAUT-KATANGA", "LUALABA", "NORD-KIVU", "SUD-KIVU", "TANGANYIKA",
                "ITURI", "MANIEMA", "TSHOPO", "EQUATEUR", "SUD-UBANGI", "NORD-UBANGI",
                "MONGALA", "BAS-UELE", "HAUT-UELE", "KONGO-CENTRAL", "MAI-NDOMBE",
                "KWILU", "KWANGO", "TSHUAPA", "SANKURU", "KASAÏ", "KASAÏ ORIENTAL",
                "KASAÏ CENTRAL", "LOMAMI", "HAUT-LOMAMI"
        );
        cbProvince.setVisibleRowCount(5);

        tfVille = new TextField();
        tfCommune = new TextField();
        tfAdresse = new TextField();
        tfMail = new TextField();
        tfWebsite = new TextField();
        tfTele = new TextField();
        save = new MyButton("Enregistrer les modifications");
        save.setOnAction(e -> saveChanges());
    }

    private void layingoutNodes() {
        this.setVgap(10);
        this.setHgap(20);
        this.setPadding(new Insets(40));

        ColumnConstraints col0 = new ColumnConstraints();
        col0.setHalignment(HPos.LEFT);
        col0.setHgrow(Priority.NEVER);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setHalignment(HPos.LEFT);
        col1.setHgrow(Priority.ALWAYS);

        this.getColumnConstraints().addAll(col0, col1);

        int row = 0;
        this.add(lTitle, 0, row++, 2, 1);

        addRow("Nom de l'école", tfNomEcole, row++);
        addRow("Année scolaire", cbAnneeScolaire, row++);
        addRow("Province", cbProvince, row++);
        addRow("Ville", tfVille, row++);
        addRow("Commune", tfCommune, row++);
        addRow("Adresse", tfAdresse, row++);
        addRow("E-mail", tfMail, row++);
        addRow("Site web", tfWebsite, row++);
        addRow("Téléphone", tfTele, row++);

        this.add(save, 0, row, 2, 1);
    }

    private void addRow(String labelText, javafx.scene.Node input, int rowIndex) {
        Label label = new MyLabel(labelText);
        this.add(label, 0, rowIndex);
        this.add(input, 1, rowIndex);
    }

    private void fillFields() {
        tfNomEcole.setText(ecole.getNom().getValeur());
        cbAnneeScolaire.getSelectionModel().select(ecole.getAnneeScolaire().getValeur());
        cbProvince.getSelectionModel().select(ecole.getProvince().getValeur());
        tfVille.setText(ecole.getVille().getValeur());
        tfCommune.setText(ecole.getAgreement().getValeur());
        tfAdresse.setText(ecole.getAdresse().getValeur());
        tfMail.setText(ecole.getE_mail().getValeur());
        tfWebsite.setText(ecole.getWebSite().getValeur());
        tfTele.setText(ecole.getTele().getValeur());
    }

    private void saveChanges() {
        validateData();

        if (!isNomEcoleValid || !isAnneeScolaireValid || !isProvinceValid || !isVilleValid) {
            UpdateLogic updateLogic = new UpdateLogic(isNomEcoleValid, isAnneeScolaireValid, isProvinceValid, isVilleValid);
            updateLogic.handleUpdate();
            updateLogic.getDialog().showAndWait();
            return;
        }

        ecole.setNom(tfNomEcole.getText());
        ecole.setAnneeScolaire(cbAnneeScolaire.getValue());
        ecole.setProvince(cbProvince.getValue());
        ecole.setVille(tfVille.getText());
        ecole.setAgreement(tfCommune.getText());
        ecole.setAdresse(tfAdresse.getText());
        ecole.setE_mail(tfMail.getText());
        ecole.setWebSite(tfWebsite.getText());
        ecole.setTele(tfTele.getText());

        try {
            ecole.update();
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.INSERT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }

        this.owner.close();
    }

    private void validateData() {
        isNomEcoleValid = tfNomEcole.getText() != null && !tfNomEcole.getText().trim().isEmpty();
        isAnneeScolaireValid = cbAnneeScolaire.getSelectionModel().getSelectedItem() != null;
        isProvinceValid = cbProvince.getSelectionModel().getSelectedItem() != null;
        isVilleValid = tfVille.getText() != null && !tfVille.getText().trim().isEmpty();
    }

    public Button getSave(){
        return save;
    }

    public Stage getOwner() {
        return owner;
    }

    public void setOwner(Stage owner) {
        this.owner = owner;
    }
}