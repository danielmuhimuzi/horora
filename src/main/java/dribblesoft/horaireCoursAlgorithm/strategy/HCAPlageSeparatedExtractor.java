package dribblesoft.horaireCoursAlgorithm.strategy;

import dribblesoft.DataRepresntation.Utility.Paire;
import dribblesoft.horaireCoursAlgorithm.basicsElements.HCABasicElement;
import dribblesoft.horaireCoursAlgorithm.heavyComponents.HCAClasse;
import dribblesoft.horaireCoursAlgorithm.heavyComponents.HCAProf;
import dribblesoft.horaireCoursAlgorithm.utility.HCAFactoryManager;
import dribblesoft.horaireCoursAlgorithm.utility.HCAPlage;

import java.util.ArrayList;
import java.util.Collections;

public class HCAPlageSeparatedExtractor {
    private final HCAFactoryManager manager;
    private HCAClasse classe;
    private HCAProf prof;

    public HCAPlageSeparatedExtractor(HCAFactoryManager manager) {
        this.manager = manager;
    }

    public HCAPlage extractFor(int prId, int clId) {
        this.classe = this.manager.getClasse(clId);
        this.prof = this.manager.getProfsSet().getProf(prId);

        HCAPlage retour = this.firstSearch();
        if (retour == null) retour = this.secondSearch();
        if (retour == null) retour = this.thirdSearch();

        return retour;
    }

    private HCAPlage firstSearch() {
        int nbrJournees = this.manager.getNbrJours(new ArrayList<>(this.classe.getId()));
        ArrayList<Integer> journees = new ArrayList<>();
        for (int k = 1; k <= nbrJournees; k++) journees.add(k);
        Collections.shuffle(journees);

        for (int i : journees) {
            ArrayList<Integer> classes = new ArrayList<>();
            classes.add(this.classe.getId());
            int size = this.manager.getJourneeSize(i, classes);
            ArrayList<Integer> indices = new ArrayList<>();
            for (int l = 1; l <= size; l++) indices.add(l);
            Collections.shuffle(indices);

            for (int j : indices) {
                Paire<Boolean, Boolean> cellStatus1 = this.prof.getJournee(i).checkCellStatus(j);
                Paire<Boolean, Boolean> cellStatus2 = this.classe.getJournee(i).checkCellStatus(j);

                if (!cellStatus1.getFirst() || cellStatus1.getLast() || !cellStatus2.getFirst()) continue;

                HCABasicElement element = this.classe.getCoursIfTraverseCell(j, i);
                int nbrH = element.getCours().nbrHConsProperty().get();
                int sizeCl = element.getCours().listClasses().size();

                if (nbrH != 1 || sizeCl != 1) continue;

                HCAPlage plage = new HCAPlage(new ArrayList<>(this.classe.getId()));
                plage.setJournee(i);
                plage.setDebut(j);
                plage.setNbrHeures(nbrH);
                plage.setFin();
                plage.setProf(this.prof.getId());
                return plage;
            }
        }
        return null;
    }

    private HCAPlage secondSearch() {
        int nbrJournees = this.manager.getNbrJours(new ArrayList<>(this.classe.getId()));
        ArrayList<Integer> journees = new ArrayList<>();
        for (int k = 1; k <= nbrJournees; k++) journees.add(k);
        Collections.shuffle(journees);

        for (int i : journees) {
            ArrayList<Integer> classes = new ArrayList<>();
            classes.add(this.classe.getId());
            int size = this.manager.getJourneeSize(i, classes);
            ArrayList<Integer> indices = new ArrayList<>();
            for (int l = 1; l <= size; l++) indices.add(l);
            Collections.shuffle(indices);

            for (int j : indices) {
                Paire<Boolean, Boolean> cellStatus1 = this.classe.getJournee(i).checkCellStatus(j);
                Paire<Boolean, Boolean> cellStatus2 = this.prof.getJournee(i).checkCellStatus(j);

                if (!cellStatus1.getFirst() || cellStatus1.getLast() || !cellStatus2.getFirst()) continue;

                HCABasicElement element = this.prof.getCoursIfTraverseCell(j, i);
                int nbrH = element.getCours().nbrHConsProperty().get();
                int sizeCl = element.getCours().listClasses().size();

                if (nbrH != 1 || sizeCl != 1) continue;

                HCAPlage plage = new HCAPlage(new ArrayList<>(this.classe.getId()));
                plage.setJournee(i);
                plage.setDebut(j);
                plage.setNbrHeures(nbrH);
                plage.setFin();
                plage.setProf(this.prof.getId());
                return plage;
            }
        }
        return null;
    }

    private HCAPlage thirdSearch() {
        int nbrJournees = this.manager.getNbrJours(new ArrayList<>(this.classe.getId()));
        ArrayList<Integer> journees = new ArrayList<>();
        for (int k = 1; k <= nbrJournees; k++) journees.add(k);
        Collections.shuffle(journees);

        for (int i : journees) {
            ArrayList<Integer> classes = new ArrayList<>();
            classes.add(this.classe.getId());
            int size = this.manager.getJourneeSize(i, classes);
            ArrayList<Integer> indices = new ArrayList<>();
            for (int l = 1; l <= size; l++) indices.add(l);
            Collections.shuffle(indices);

            for (int j : indices) {
                Paire<Boolean, Boolean> cellStatus1 = this.prof.getJournee(i).checkCellStatus(j);
                Paire<Boolean, Boolean> cellStatus2 = this.classe.getJournee(i).checkCellStatus(j);

                if (!cellStatus1.getFirst() || !cellStatus1.getLast() || !cellStatus2.getFirst() || !cellStatus2.getLast())
                    continue;

                HCABasicElement element = this.classe.getCoursIfTraverseCell(j, i);
                int nbrH = element.getCours().nbrHConsProperty().get();
                int sizeCl = element.getCours().listClasses().size();
                if (nbrH != 1 || sizeCl != 1) continue;

                element = this.prof.getCoursIfTraverseCell(j, i);
                nbrH = element.getCours().nbrHConsProperty().get();
                sizeCl = element.getCours().listClasses().size();
                if (nbrH != 1 || sizeCl != 1) continue;

                HCAPlage plage = new HCAPlage(new ArrayList<>(this.classe.getId()));
                plage.setJournee(i);
                plage.setDebut(j);
                plage.setNbrHeures(nbrH);
                plage.setFin();
                plage.setProf(this.prof.getId());
                return plage;
            }
        }
        return null;
    }
}
