package dribblesoft.application.tabulation.distribution;


import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DataRepresntation.DataModel.Option;
import dribblesoft.DataRepresntation.DataModel.SalleExamenData;
import dribblesoft.DataRepresntation.horaireExamen.AssignationPlacesSalle;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import dribblesoft.application.tabulation.*;
import dribblesoft.distributionExamens.CoursDispatch;
import dribblesoft.distributionExamens.Dispatch;
import dribblesoft.flyWeight.FlyWeight;

import java.util.ArrayList;
import java.util.HashSet;

public class DistributionPage extends TabPage<CoursDispatch> {
    private final Dispatch dispatch;
    private AssignationPlacesSalle ass;
    private final ArrayList<TabColumn<CoursDispatch>> columns;

    public DistributionPage(Dispatch dispatch) {
        super((new DistributionPageHeader(dispatch.getIdSalle(), dispatch.getDate())).getHeader());
        this.dispatch = dispatch;
        this.columns = new ArrayList<>();

        try {
            this.ass = new AssignationPlacesSalle(dispatch.getIdSalle());
        } catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
        } catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        }

        this.setPrefHeight(USE_COMPUTED_SIZE);

        this.buildColumns();
        this.populate();
    }

    private void buildColumns() {
        // Colonne No
        TabColumn<CoursDispatch> idCol = new TabColumn<>("No");
        idCol.setCellUpdater(new TabCellUpdater<>() {
            @Override
            public void update(TabCell<CoursDispatch> cell, boolean empty) {
                super.update(cell, empty);
                if (!empty) {
                    cell.getLabel().setText(String.valueOf(cell.getID()));
                }
            }
        });
        columns.add(idCol);

        // Colonne COURS
        TabColumn<CoursDispatch> coursCol = new TabColumn<>("COURS");
        coursCol.setCellUpdater(new TabCellUpdater<>() {
            @Override
            public void update(TabCell<CoursDispatch> cell, boolean empty) {
                super.update(cell, empty);
                if (!empty) {
                    try {
                        CoursDispatch cd = cell.getValue().getValue();
                        Cours cours = (Cours) FlyWeight.getFlyWeight(FlyWeight.COURS).get(cd.getId());

                        StringBuilder coursName = new StringBuilder(cours.getNom().getValeur()).append(" (");

                        int i = 1;
                        for (int idCl : cd.getListClasse()) {
                            Classe classe = (Classe) FlyWeight.getFlyWeight(FlyWeight.CLASSE).get(idCl);
                            Option opt = (Option) FlyWeight.getFlyWeight(FlyWeight.OPTION).get(classe.getOption().getValeur());

                            coursName.append(classe.getDegre().getValeur().chiffre())
                                    .append("e ")
                                    .append(opt.getAbreviation().getValeur());

                            if (classe.getOrdre().getValeur() != null)
                                coursName.append(classe.getOrdre().getValeur());

                            if (i < cd.getListClasse().size())
                                coursName.append(", ");

                            i++;
                        }

                        coursName.append(")");
                        cell.getLabel().setText(coursName.toString());

                    } catch (DatabaseAccessException e) {
                        HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
                    } catch (TriggerException e) {
                        HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
                    }
                }
            }
        });
        columns.add(coursCol);

        // Colonne NOMBRE DE COPIES
        TabColumn<CoursDispatch> nbrCopiesCol = new TabColumn<>("NOMBRE DE COPIES");
        nbrCopiesCol.setCellUpdater(new TabCellUpdater<>() {
            @Override
            public void update(TabCell<CoursDispatch> cell, boolean empty) {
                super.update(cell, empty);
                if (!empty) {
                    CoursDispatch cd = cell.getValue().getValue();
                    int nbrCopies = 0;

                    for (int idCl : cd.getListClasse()) {
                        HashSet<SalleExamenData> eleves = ass.getListEleves().get(idCl);
                        if (eleves != null)
                            nbrCopies += eleves.size();
                    }

                    cell.getLabel().setText(String.valueOf(nbrCopies));
                }
            }
        });
        columns.add(nbrCopiesCol);

        this.cloneColumns(columns);
    }

    private void populate() {
        int i = 1;

        for (CoursDispatch cd : this.dispatch.getListCours()) {
            ArrayList<TabCell<CoursDispatch>> cells = new ArrayList<>();
            RowValue<CoursDispatch> row = new RowValue<>(i, cd);

            for (TabColumn<CoursDispatch> col : this.columns) {
                TabCell<CoursDispatch> cell = new TabCell<>(i, col);
                cell.update(row, false);
                cells.add(cell);
            }

            this.putRow(i, cells);
            i++;
        }
    }
}