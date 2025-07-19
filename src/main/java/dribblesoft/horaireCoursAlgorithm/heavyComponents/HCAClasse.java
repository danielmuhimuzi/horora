package dribblesoft.horaireCoursAlgorithm.heavyComponents;

import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Classe.Degre;
import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DataRepresntation.Horaire_Cours.Day;
import dribblesoft.DataRepresntation.Horaire_Cours.HoraireClasse;
import dribblesoft.DataRepresntation.Horaire_Cours.Hour;
import dribblesoft.DataRepresntation.Horaire_Cours.StructHoraireCours;
import dribblesoft.DataRepresntation.Utility.Paire;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;
import dribblesoft.horaireCoursAlgorithm.basicsElements.HCABasicElement;
import dribblesoft.horaireCoursAlgorithm.basicsElements.HCACoursClassView;
import dribblesoft.horaireCoursAlgorithm.basicsElements.HCAJournee;
import javafx.beans.Observable;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.ObservableMap;
import javafx.util.Callback;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Map.Entry;
import java.util.TreeMap;

public class HCAClasse {
    private final int id;
    private final Degre degre;
    private final ObservableMap<Integer, HCAJournee> listJournee;
    private final ObservableList<HCACoursClassView> listCours;

    public HCAClasse(Classe classe) throws DatabaseAccessException, TriggerException {
        this.id = classe.getId();
        this.degre = classe.getDegre().getValeur();
        this.listJournee = FXCollections.observableMap(new TreeMap<>());

        Callback<HCACoursClassView, Observable[]> callback = elem -> new Observable[] {
                elem.basicElement().getLocationChangeTracker()
        };

        this.listCours = FXCollections.observableArrayList(callback);

        this.listCours.addListener((ListChangeListener<HCACoursClassView>) change -> {
            while (change.next()) {
                if (change.wasUpdated()) {
                    int from = change.getFrom();
                    int to = change.getTo();
                    for (int i = from; i < to; i++) {
                        HCACoursClassView cours = change.getList().get(i);
                        int jour = cours.basicElement().getLocation().getJournee();
                        if (jour != 0) {
                            listJournee.get(jour).getChildren().add(cours.basicElement());
                            cours.basicElement().setPlaced(true);
                        } else {
                            cours.basicElement().setPlaced(false);
                        }
                    }
                }
            }
        });

        this.buildListJournees();
    }

    public int getId() {
        return id;
    }

    public Degre getDegre() {
        return degre;
    }

    public ObservableList<HCACoursClassView> getListCours() {
        return FXCollections.unmodifiableObservableList(listCours);
    }

    public void addCours(HCACoursClassView... cours) {
        this.listCours.addAll(cours);
    }

    public boolean isDisponible(int journee) {
        return listJournee.get(journee).isDisponible();
    }

    public int getSize(int journee) {
        return listJournee.get(journee).getSize();
    }

    public int getFreeSize(int journee) {
        return listJournee.get(journee).getFreeSize();
    }

    public int getNbrJours() {
        return listJournee.size();
    }

    public int getJourneeRandomly() {
        ArrayList<Integer> jours = new ArrayList<>(listJournee.keySet());
        Collections.shuffle(jours);
        return jours.get(0);
    }

    public ReadOnlyIntegerProperty getFreeSizeProperty(int journee) {
        return listJournee.get(journee).freeSizeProperty();
    }

    public Paire<Boolean, Boolean> getCellStatus(int journee, int cell) {
        return listJournee.get(journee).checkCellStatus(cell);
    }

    public void setProfShiftStatus(int journee, int indice, boolean status) {
        listJournee.get(journee).setProfShiftStatus(indice, status);
    }

    public boolean getProfShiftStatus(int journee, int indice) {
        return listJournee.get(journee).getProfShiftStatus(indice);
    }

    public HCABasicElement getCoursIfTraverseCell(int cell, int journee) {
        return listJournee.get(journee).traverseCell(cell);
    }

    public ObservableList<HCABasicElement> getChildren(int journee) {
        return FXCollections.unmodifiableObservableList(listJournee.get(journee).getChildren());
    }

    public HCAJournee getJournee(int indice) {
        return listJournee.get(indice);
    }

    private void buildListJournees() throws DatabaseAccessException, TriggerException {
        HoraireClasse hc = (HoraireClasse) FlyWeight.getFlyWeight(FlyWeight.HORAIRE_CLASSE).get(id);
        StructHoraireCours struct = hc.getStruct();

        int[] valeurs = {
                struct.getLundi().getValeur(),
                struct.getMardi().getValeur(),
                struct.getMercredi().getValeur(),
                struct.getJeudi().getValeur(),
                struct.getVendredi().getValeur(),
                struct.getSamedi().getValeur()
        };

        for (int i = 0; i < valeurs.length; i++) {
            if (valeurs[i] != 0) {
                HCAJournee jour = new HCAJournee(i + 1, valeurs[i]);
                jour.setClasse(id);
                listJournee.put(i + 1, jour);
            }
        }

        for (Day day : hc.getKernel().getChildren()) {
            HCAJournee jour = listJournee.get(day.getIndice() + 1);
            jour.setDisponible(day.isDisponible());
            for (Hour hour : day.getChildren()) {
                int indice = hour.getIndice() + 1;
                jour.putCell(indice, hour.isDisponible());
            }
        }
    }

    @Override
    public String toString() {
        StringBuilder retour = new StringBuilder();

        int nbrJour = this.getNbrJours();
        for (int i = 1; i <= nbrJour; i++) {
            retour.append("jour ").append(i)
                    .append(" size : ").append(listJournee.get(i).getChildren().size()).append(" :\n");

            try {
                for (HCABasicElement basic : listJournee.get(i).getChildren()) {
                    Cours cours = (Cours) FlyWeight.getFlyWeight(FlyWeight.COURS).get(
                            basic.getCours().idCoursProperty().get()
                    );
                    retour.append("\t").append(cours)
                            .append(" jour : ").append(basic.getLocation().getJournee())
                            .append(" debut : ").append(basic.getLocation().getDebut())
                            .append(" fin : ").append(basic.getLocation().getFin()).append("\n");
                }
            } catch (DatabaseAccessException dae) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
            } catch (TriggerException te) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
            } catch (Exception e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
            }
            retour.append("\n");
        }

        return retour.toString();
    }

    public void removeFromJournee(int journee, HCABasicElement element) {
        for (HCACoursClassView cours : listCours) {
            if (element.getCours().equalsInRegardToProf(cours.basicElement().getCours())) {
                listJournee.get(journee).deleteFromJournee(cours.basicElement());
                return;
            }
        }
    }

    public String toStringJournees() {
        StringBuilder retour = new StringBuilder();
        for (Entry<Integer, HCAJournee> entry : listJournee.entrySet()) {
            retour.append("journee : ").append(entry.getKey()).append("\n");
            retour.append(entry.getValue().toString()).append("\n");
        }
        return retour.toString();
    }
}