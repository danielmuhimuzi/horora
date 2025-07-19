package dribblesoft.application.tabulation;

import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.ContrainteCours;
import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;

public class ListCoursParClasseLarge extends ListCoursParClasse {

    public ListCoursParClasseLarge(int idCl) {
        super(idCl);
    }

    public ListCoursParClasseLarge(Classe classe) {
        super(classe);
    }

    @Override
    protected void construct() {
        this.createIdColumn();
        this.createNameColumn();
        this.createAbregColumn();
        this.createProfColumn();
        this.createHeaderArgs();
        this.createVHColumn();
        this.createHCColumn();
        this.createPrefColumn();
        this.populate();
    }

    protected void createVHColumn() {
        TabColumn<Cours> vh = new TabColumn<>("VOLUME HORAIRE");
        vh.setCellUpdater(new TabCellUpdater<Cours>() {
            @Override
            public void update(TabCell<Cours> cell, boolean empty) {
                super.update(cell, empty);
                if (!empty) {
                    try {
                        Cours cours = cell.getValue().getValue();
                        ContrainteCours cc = cours.getContrCours();
                        if (cc != null && cc.getNbrHeures().getValeur() != null) {
                            String text = String.valueOf(cc.getNbrHeures().getValeur());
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
        this.addColumn(vh);
    }

    protected void createHCColumn() {
        TabColumn<Cours> hc = new TabColumn<>("NOMBRE D'HEURES PAR SÉANCE");
        hc.setCellUpdater(new TabCellUpdater<Cours>() {
            @Override
            public void update(TabCell<Cours> cell, boolean empty) {
                super.update(cell, empty);
                if (!empty) {
                    try {
                        Cours cours = cell.getValue().getValue();
                        ContrainteCours cc = cours.getContrCours();
                        if (cc != null && cc.getNbrHeuresCons().getValeur() != null) {
                            String text = String.valueOf(cc.getNbrHeuresCons().getValeur());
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
        this.addColumn(hc);
    }

    protected void createPrefColumn() {
        TabColumn<Cours> pref = new TabColumn<>("PRÉFÉRENCE");
        pref.setCellUpdater(new TabCellUpdater<Cours>() {
            @Override
            public void update(TabCell<Cours> cell, boolean empty) {
                super.update(cell, empty);
                if (!empty) {
                    try {
                        Cours cours = cell.getValue().getValue();
                        ContrainteCours cc = cours.getContrCours();
                        if (cc != null && cc.getPreference().getValeur() != null) {
                            String text = switch (cc.getPreference().getValeur()) {
                                case 1 -> "AVANT PAUSE";
                                case 2 -> "APRÈS PAUSE";
                                default -> "HEURES SUPPLÉMENTAIRES";
                            };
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
        this.addColumn(pref);
    }
}
