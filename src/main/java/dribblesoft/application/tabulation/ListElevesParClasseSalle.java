package dribblesoft.application.tabulation;

import dribblesoft.DataRepresntation.DataModel.Option;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Eleve;
import dribblesoft.DataRepresntation.DataModel.SalleExamen;
import dribblesoft.DataRepresntation.DataModel.SalleExamenData;
import dribblesoft.DataRepresntation.horaireExamen.AssignationPlacesClasse;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.flyWeight.FlyWeight;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Map.Entry;

public class ListElevesParClasseSalle extends Tabulation<SalleExamenData> {
    private AssignationPlacesClasse ass;

    public ListElevesParClasseSalle(int idCl) {
        super();
        try {
            this.ass = new AssignationPlacesClasse(idCl);
        } catch (DatabaseAccessException dae) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, dae.getSource());
        } catch (TriggerException te) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, te);
        } catch (Exception e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
        }

        this.createIdColumn();
        this.createNameColumn();
        this.createSalleColumn();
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

    private void createSalleColumn() {
        TabColumn<SalleExamenData> salle = new TabColumn<>("SALLE");
        salle.setCellUpdater(new TabCellUpdater<>() {
            @Override
            public void update(TabCell<SalleExamenData> cell, boolean empty) {
                super.update(cell, empty);
                if (!empty) {
                    try {
                        SalleExamen salleObj = (SalleExamen) FlyWeight.getFlyWeight(FlyWeight.SALLE_EX)
                                .get(cell.getValue().getValue().getSalle());
                        String text = salleObj.getNom();
                        if (salleObj.getAbrege() != null) {
                            text += " (" + salleObj.getAbrege() + ")";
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
        this.addColumn(salle);
    }

    private void createHeaderArgs() {
        try {
            Classe classe = (Classe) FlyWeight.getFlyWeight(FlyWeight.CLASSE).get(this.ass.getId());
            Option opt = (Option) FlyWeight.getFlyWeight(FlyWeight.OPTION).get(classe.getOption().getValeur());
            String classeArg = classe.getDegre().getValeur().chiffre() + "e " + opt.getNom().getValeur();
            String nameArg = "ASSIGNATION DES SALLES D'EXAMEN AUX ÉLÈVES";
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
        for (Entry<Integer, ArrayList<SalleExamenData>> entry : ass.getListEleves().entrySet()) {
            for (SalleExamenData data : entry.getValue()) {
                this.addRow(data);
            }
        }
        this.refresh();
    }
}