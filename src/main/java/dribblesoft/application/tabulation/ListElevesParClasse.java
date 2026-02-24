package dribblesoft.application.tabulation;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Eleve;
import dribblesoft.DataRepresntation.DataModel.Option;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;

import java.util.Comparator;

public class ListElevesParClasse extends Tabulation<Eleve> {
    private Classe classe;

    public ListElevesParClasse(Classe classe) {
        super();
        this.classe = classe;
        this.construct();
    }

    public ListElevesParClasse(int idCl) {
        super();
        try {
            this.classe = (Classe) FlyWeight.getFlyWeight(FlyWeight.CLASSE).get(idCl);
            this.construct();
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }

    private void construct() {
        this.createIdColumn();
        this.createNameColumn();
        this.createHeaderArgs();
        this.createComparator();
        this.populate();
    }

    private void createIdColumn() {
        TabColumn<Eleve> id = new TabColumn<>("No");
        id.setCellUpdater(new TabCellUpdater<Eleve>() {
            @Override
            public void update(TabCell<Eleve> cell, boolean empty) {
                super.update(cell, empty);
                if (!empty) {
                    cell.getLabel().setText(String.valueOf(cell.getID()));
                }
            }
        });

        id.setMinWidth(30);
        id.setMaxWidth(30);
        this.addColumn(id);
    }

    private void createNameColumn() {
        TabColumn<Eleve> name = new TabColumn<>("NOM DE L'ÉLÈVE");
        name.setCellUpdater(new TabCellUpdater<Eleve>() {
            @Override
            public void update(TabCell<Eleve> cell, boolean empty) {
                super.update(cell, empty);
                if (!empty) {
                    Eleve eleve = cell.getValue().getValue();
                    String text = eleve.getNom().getValeur() + " " +
                            eleve.getPostNom().getValeur() + " " +
                            eleve.getPrenom().getValeur();
                    cell.getLabel().setText(text);
                }
            }
        });
        this.addColumn(name);
    }

    private void createHeaderArgs() {
        try {
            Option opt = (Option) FlyWeight.getFlyWeight(FlyWeight.OPTION)
                    .get(this.classe.getOption().getValeur());
            String classeArg = this.classe.getDegre().getValeur().chiffre() + "e " +
                    opt.getNom().getValeur();
            String nameArg = "LISTE DES ÉLÈVES";
            this.setHeadArgs(classeArg, nameArg);
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        } catch (Exception e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
        }
    }

    private void createComparator() {
        Comparator<RowValue<Eleve>> comparator = new Comparator<>() {
            @Override
            public int compare(RowValue<Eleve> o1, RowValue<Eleve> o2) {
                Eleve eleve1 = o1.getValue();
                Eleve eleve2 = o2.getValue();

                String text1 = eleve1.getNom().getValeur() + " " +
                        eleve1.getPostNom().getValeur() + " " +
                        eleve1.getPrenom().getValeur();

                String text2 = eleve2.getNom().getValeur() + " " +
                        eleve2.getPostNom().getValeur() + " " +
                        eleve2.getPrenom().getValeur();

                return text1.compareTo(text2);
            }
        };
        this.setComparator(comparator);
    }

    private void populate() {
        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.ELEVE).getForEach(this.classe.getListeEleves())) {
                Eleve eleve = (Eleve) base;
                this.addRow(eleve);
            }
            this.refresh();
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        } catch (Exception e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
        }
    }
}