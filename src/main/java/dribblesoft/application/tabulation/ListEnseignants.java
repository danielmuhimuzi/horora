package dribblesoft.application.tabulation;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Prof;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;

import java.util.Comparator;

public class ListEnseignants extends Tabulation<Prof> {

    public ListEnseignants() {
        super();
        this.createIdColumn();
        this.createNameColumn();
        this.createHeaderArgs();
        this.createComparator();
        this.populate();
    }

    private void createIdColumn() {
        TabColumn<Prof> id = new TabColumn<>("No");
        id.setCellUpdater(new TabCellUpdater<>() {
            @Override
            public void update(TabCell<Prof> cell, boolean empty) {
                super.update(cell, empty);
                if (!empty) {
                    cell.getLabel().setText(String.valueOf(cell.getID()));
                }
            }
        });
        id.setPrefWidth(60);
        id.setMaxWidth(USE_PREF_SIZE);
        id.setMinWidth(USE_PREF_SIZE);
        this.addColumn(id);
    }

    private void createNameColumn() {
        TabColumn<Prof> name = new TabColumn<>("NOM DE L'ENSEIGNANT");
        name.setCellUpdater(new TabCellUpdater<>() {
            @Override
            public void update(TabCell<Prof> cell, boolean empty) {
                super.update(cell, empty);
                if (!empty) {
                    Prof prof = cell.getValue().getValue();
                    String text = prof.getNom().getValeur() + " " +
                            prof.getPostNom().getValeur() + " " +
                            prof.getPrenom().getValeur();
                    cell.getLabel().setText(text);
                }
            }
        });
        this.addColumn(name);
    }

    private void createHeaderArgs() {
        String nameArg = "LISTE DES ENSEIGNANTS";
        this.setHeadArgs(nameArg);
    }

    private void createComparator() {
        Comparator<RowValue<Prof>> comparator = new Comparator<>() {
            @Override
            public int compare(RowValue<Prof> o1, RowValue<Prof> o2) {
                String text1 = o1.getValue().getNom().getValeur() + " " +
                        o1.getValue().getPostNom().getValeur() + " " +
                        o1.getValue().getPrenom().getValeur();

                String text2 = o2.getValue().getNom().getValeur() + " " +
                        o2.getValue().getPostNom().getValeur() + " " +
                        o2.getValue().getPrenom().getValeur();

                return text1.compareTo(text2);
            }
        };
        this.setComparator(comparator);
    }

    private void populate() {
        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.PROF).getValues()) {
                Prof prof = (Prof) base;
                this.addRow(prof);
            }
            this.refresh();
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }
}