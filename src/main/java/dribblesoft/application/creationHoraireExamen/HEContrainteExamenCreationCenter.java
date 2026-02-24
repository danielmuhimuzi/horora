package dribblesoft.application.creationHoraireExamen;

import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.ContrainteClasse;
import dribblesoft.DataRepresntation.DataModel.ContrainteExamen;
import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;
import javafx.scene.control.Accordion;
import javafx.scene.control.TitledPane;

import java.util.List;
import java.util.Objects;

public class HEContrainteExamenCreationCenter extends Accordion {
    private final Classe classe;
    private TitledPane lastExpandedPane;

    public HEContrainteExamenCreationCenter(Classe classe) {
        this.classe = classe;
        this.setId("constr-accordion");
        this.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/application/cssFiles/my-accordion-style.css")).toExternalForm());
        this.createPanes();
        this.createExpandedPropertyListener();
        this.createScenePropertyListener();
    }

    private void createPanes() {
        try {
            for (int idCours : classe.getListeCours()) {
                Cours cours = (Cours) FlyWeight.getFlyWeight(1).get(idCours);
                HEContrainteExamenCreation pane = new HEContrainteExamenCreation(cours);
                this.getPanes().add(pane);
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }

    private void createExpandedPropertyListener() {
        this.expandedPaneProperty().addListener((obs, oldPane, newPane) -> {
            if (oldPane != null) {
                this.processForPane(oldPane);
            }
            this.lastExpandedPane = newPane;
        });
    }

    private void createScenePropertyListener() {
        this.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null && lastExpandedPane != null) {
                this.processForPane(lastExpandedPane);
            }
        });
    }

    private void processForPane(TitledPane pane) {
        try {
            HEContrainteExamenCreation hePane = (HEContrainteExamenCreation) pane;
            Cours cours = hePane.getCours();
            List<ContrainteExamen> contrList = hePane.getContrList();

            for(ContrainteExamen contrEx : contrList) {
                contrEx.update();
            }

            ContrainteClasse parallele = (ContrainteClasse) FlyWeight.getFlyWeight(7).get(cours.getId());
            if (parallele != null) {
                for (int idCours : parallele.getListCours()) {
                    Cours coursBis = (Cours) FlyWeight.getFlyWeight(1).get(idCours);
                    ContrainteExamen contrExBis = coursBis.getContrEx();
                    contrExBis.setImportance(contrList.get(0).getImportance().getValeur());
                    contrExBis.setStatutEx(contrList.get(0).getStatutEx().getValeur());
                    contrExBis.update();
                }
            }
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.UPDATE, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }
}