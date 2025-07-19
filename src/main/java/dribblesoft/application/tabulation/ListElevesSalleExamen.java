package dribblesoft.application.tabulation;

import dribblesoft.DataRepresntation.DataModel.*;
import dribblesoft.DataRepresntation.horaireExamen.AssignationPlacesSalle;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;

import java.util.Comparator;
import java.util.HashSet;
import java.util.Map.Entry;


public class ListElevesSalleExamen extends Tabulation<SalleExamenData> {
    private AssignationPlacesSalle ass;

    public ListElevesSalleExamen(int idSalle) {
        super();
        try {
            this.ass = new AssignationPlacesSalle(idSalle);
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        } catch (Exception e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
        }

        this.createIdColumn();
        this.createNameColumn();
        this.createClasseColumn();
        this.createHeaderArgs();
        this.createComparator();
        this.populate();
    }

    private void createIdColumn() {
        TabColumn<SalleExamenData> id = new TabColumn<>("No");
        id.setCellUpdater(new TabCellUpdater<>() {
            @Override
            public void update(TabCell<SalleExamenData> cell, boolean empty) {
                super.update(cell, empty);
                if (!empty) {
                    cell.getLabel().setText(String.valueOf(cell.getID()));
                }
            }
        });
        this.addColumn(id);
    }

    private void createNameColumn() {
        TabColumn<SalleExamenData> name = new TabColumn<>("NOM DE L'ÉLÈVE");
        name.setCellUpdater(new TabCellUpdater<>() {
            @Override
            public void update(TabCell<SalleExamenData> cell, boolean empty) {
                super.update(cell, empty);
                if (!empty) {
                    try {
                        Eleve eleve = (Eleve) FlyWeight.getFlyWeight(FlyWeight.ELEVE)
                                .get(cell.getValue().getValue().getEleve());
                        String text = eleve.getNom().getValeur() + " " +
                                eleve.getPostNom().getValeur() + " " +
                                eleve.getPrenom().getValeur();
                        cell.getLabel().setText(text);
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
        this.addColumn(name);
    }

    private void createClasseColumn() {
        TabColumn<SalleExamenData> classe = new TabColumn<>("CLASSE");
        classe.setCellUpdater(new TabCellUpdater<>() {
            @Override
            public void update(TabCell<SalleExamenData> cell, boolean empty) {
                super.update(cell, empty);
                if (!empty) {
                    try {
                        SalleExamenData data = cell.getValue().getValue();
                        Classe classe = (Classe) FlyWeight.getFlyWeight(FlyWeight.CLASSE).get(data.getClasse());
                        Option opt = (Option) FlyWeight.getFlyWeight(FlyWeight.OPTION)
                                .get(classe.getOption().getValeur());

                        String text = classe.getDegre().getValeur().chiffre() + "e " +
                                opt.getAbreviation().getValeur() + " ";

                        if (classe.getOrdre().getValeur() != null) {
                            text += classe.getOrdre().getValeur();
                        }

                        cell.getLabel().setText(text);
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

    private void createHeaderArgs() {
        try {
            SalleExamen salle = (SalleExamen) FlyWeight.getFlyWeight(FlyWeight.SALLE_EX).get(this.ass.getId());
            String salleArg = salle.getNom();
            if (salle.getAbrege() != null) {
                salleArg += " (" + salle.getAbrege() + ")";
            }

            String nameArg = "ASSIGNATION DES SALLES D'EXAMEN AUX ÉLÈVES";
            this.setHeadArgs(salleArg, nameArg);
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        } catch (Exception e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
        }
    }

    private void createComparator() {
        Comparator<RowValue<SalleExamenData>> comparator = new Comparator<>() {
            @Override
            public int compare(RowValue<SalleExamenData> o1, RowValue<SalleExamenData> o2) {
                String text1 = "";
                String text2 = "";

                try {
                    Eleve eleve1 = (Eleve) FlyWeight.getFlyWeight(FlyWeight.ELEVE).get(o1.getValue().getEleve());
                    text1 = eleve1.getNom().getValeur() + " " +
                            eleve1.getPostNom().getValeur() + " " +
                            eleve1.getPrenom().getValeur();

                    Eleve eleve2 = (Eleve) FlyWeight.getFlyWeight(FlyWeight.ELEVE).get(o2.getValue().getEleve());
                    text2 = eleve2.getNom().getValeur() + " " +
                            eleve2.getPostNom().getValeur() + " " +
                            eleve2.getPrenom().getValeur();

                } catch (DatabaseAccessException dae) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
                } catch (TriggerException te) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
                } catch (Exception e) {
                    HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
                }

                return text1.compareTo(text2);
            }
        };
        this.setComparator(comparator);
    }

    private void populate() {
        for (Entry<Integer, HashSet<SalleExamenData>> entry : ass.getListEleves().entrySet()) {
            for (SalleExamenData data : entry.getValue()) {
                this.addRow(data);
            }
        }
        this.refresh();
    }
}