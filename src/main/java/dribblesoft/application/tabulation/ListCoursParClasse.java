package dribblesoft.application.tabulation;


import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Option;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DataRepresntation.DataModel.Prof;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;

public class ListCoursParClasse extends Tabulation<Cours> {
    private Classe classe;

    public ListCoursParClasse(Classe classe) {
        super();
        this.classe = classe;
        this.construct();
    }

    public ListCoursParClasse(int idCl) {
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

    protected void construct() {
        this.createIdColumn();
        this.createNameColumn();
        this.createAbregColumn();
        this.createProfColumn();
        this.createHeaderArgs();
        this.populate();
    }

    protected void createIdColumn() {
        TabColumn<Cours> id = new TabColumn<>("No");
        id.setCellUpdater(new TabCellUpdater<Cours>() {
            @Override
            public void update(TabCell<Cours> cell, boolean empty) {
                super.update(cell, empty);
                if (!empty) {
                    cell.getLabel().setText("" + cell.getID());
                }
            }
        });

        id.setPrefWidth(30);
        this.addColumn(id);
    }

    protected void createNameColumn() {
        TabColumn<Cours> name = new TabColumn<>("NOM DU COURS");
        name.setCellUpdater(new TabCellUpdater<Cours>() {
            @Override
            public void update(TabCell<Cours> cell, boolean empty) {
                super.update(cell, empty);
                if (!empty) {
                    Cours cours = cell.getValue().getValue();
                    String text = cours.getNom().getValeur();
                    cell.getLabel().setText(text);
                }
            }
        });
        this.addColumn(name);
    }

    protected void createAbregColumn() {
        TabColumn<Cours> abrege = new TabColumn<>("ABRÉVIATION");
        abrege.setCellUpdater(new TabCellUpdater<Cours>() {
            @Override
            public void update(TabCell<Cours> cell, boolean empty) {
                super.update(cell, empty);
                if (!empty) {
                    Cours cours = cell.getValue().getValue();
                    String text = cours.getAbrege().getValeur();
                    cell.getLabel().setText(text);
                }
            }
        });
        this.addColumn(abrege);
    }

    protected void createProfColumn() {
        TabColumn<Cours> prof = new TabColumn<>("ENSEIGNANT");
        prof.setCellUpdater(new TabCellUpdater<Cours>() {
            @Override
            public void update(TabCell<Cours> cell, boolean empty) {
                super.update(cell, empty);
                if (!empty) {
                    try {
                        Cours cours = cell.getValue().getValue();
                        if (cours.getProf().getValeur() != null && cours.getProf().getValeur() != 0) {
                            Prof p = (Prof) FlyWeight.getFlyWeight(FlyWeight.PROF).get(cours.getProf().getValeur());
                            String text = p.getNom().getValeur() + " ";
                            text += p.getPostNom().getValeur().charAt(0) + ". ";
                            text += p.getPrenom().getValeur().charAt(0) + ".";
                            cell.getLabel().setText(text);
                        }
                    } catch (DatabaseAccessException dae) {
                        HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
                    } catch (TriggerException te) {
                        HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                    }
                }
            }
        });
        this.addColumn(prof);
    }

    protected void createHeaderArgs() {
        try {
            String classeArg = "";
            Option opt = (Option) FlyWeight.getFlyWeight(FlyWeight.OPTION).get(this.classe.getOption().getValeur());
            classeArg = this.classe.getDegre().getValeur().chiffre() + "e ";
            classeArg += opt.getNom().getValeur() + " ";
            if (this.classe.getOrdre().getValeur() != null)
                classeArg += this.classe.getOrdre().getValeur();
            this.setHeadArgs(classeArg, "LISTE DES COURS");
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }

    protected void populate() {
        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.COURS).getForEach(this.classe.getListeCours())) {
                Cours cours = (Cours) base;
                this.addRow(cours);
            }
            this.refresh();
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        }
    }
}