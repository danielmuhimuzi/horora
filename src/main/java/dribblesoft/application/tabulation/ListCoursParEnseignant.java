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

public class ListCoursParEnseignant extends Tabulation<Cours> {
    private Prof prof;

    public ListCoursParEnseignant(Prof prof) {
        super();
        this.prof = prof;
        this.construct();
    }

    public ListCoursParEnseignant(int idPr) {
        super();
        try {
            this.prof = (Prof) FlyWeight.getFlyWeight(FlyWeight.PROF).get(idPr);
            this.construct();
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        } catch (Exception e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
        }
    }

    protected void construct() {
        this.createIdColumn();
        this.createNameColumn();
        this.createAbregColumn();
        this.createClasseColumn();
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
        id.setPrefWidth(50);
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

    protected void createClasseColumn() {
        TabColumn<Cours> classe = new TabColumn<>("CLASSE");
        classe.setCellUpdater(new TabCellUpdater<Cours>() {
            @Override
            public void update(TabCell<Cours> cell, boolean empty) {
                super.update(cell, empty);
                if (!empty) {
                    try {
                        Cours cours = cell.getValue().getValue();
                        if (cours.getProf().getValeur() != 0) {
                            Classe cl = (Classe) FlyWeight.getFlyWeight(FlyWeight.CLASSE).get(cours.getClasse().getValeur());
                            Option opt = (Option) FlyWeight.getFlyWeight(FlyWeight.OPTION).get(cl.getOption().getValeur());
                            String text = cl.getDegre().getValeur().chiffre() + "e " + opt.getAbreviation().getValeur();
                            if (cl.getOrdre().getValeur() != null) {
                                text += " " + cl.getOrdre().getValeur();
                            }
                            cell.getLabel().setText(text);
                        }
                    } catch (DatabaseAccessException dae) {
                        HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
                    } catch (TriggerException te) {
                        HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                    } catch (Exception e) {
                        HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
                    }
                }
            }
        });
        this.addColumn(classe);
    }

    protected void createHeaderArgs() {
        String profArg = this.prof.getNom().getValeur() + " ";
        profArg += this.prof.getPostNom().getValeur() + " ";
        profArg += this.prof.getPrenom().getValeur();
        this.setHeadArgs(profArg, "LISTE DES COURS");
    }

    protected void populate() {
        try {
            for (BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.COURS).getForEach(this.prof.getListeCours())) {
                Cours cours = (Cours) base;
                this.addRow(cours);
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