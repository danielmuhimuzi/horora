package dribblesoft.horaireCoursAlgorithm.utility;

import dribblesoft.DataRepresntation.DataModel.Classe.Degre;
import dribblesoft.DataRepresntation.Horaire_Cours.Day;
import dribblesoft.DataRepresntation.Horaire_Cours.HCours;
import dribblesoft.DataRepresntation.Horaire_Cours.HoraireClasse;
import dribblesoft.DataRepresntation.Horaire_Cours.HoraireProf;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.flyWeight.FlyWeight;
import dribblesoft.horaireCoursAlgorithm.basicsElements.HCABasicElement;
import dribblesoft.horaireCoursAlgorithm.basicsElements.HCACoursClassView;
import dribblesoft.horaireCoursAlgorithm.basicsElements.HCACoursProfView;
import dribblesoft.horaireCoursAlgorithm.heavyComponents.HCAClasse;
import dribblesoft.horaireCoursAlgorithm.heavyComponents.HCADegre;
import dribblesoft.horaireCoursAlgorithm.heavyComponents.HCAProf;
import dribblesoft.horaireCoursAlgorithm.heavyComponents.HCAProfsSet;

import java.util.Map.Entry;

public class HCAConverter {

    public static HCours convertToHCours(HCABasicElement element) {
        HCours retour = new HCours();

        retour.setCours(element.getCours().idCoursProperty().get());
        retour.setClasse(element.getCours().classeProperty().get());
        retour.setProf(element.getCours().profProperty().get());
        retour.setNbrHC(element.getCours().nbrHConsProperty().get());

        return retour;
    }


    public static void convertAllHCAClasseToHorairesClassesInFlyWeiht() throws DatabaseAccessException, TriggerException {
        HCADegreManager degreManager = HCADegreManager.getInstance();

        for (Degre dg : Degre.values()) {
            HCADegre degre = degreManager.getHCADegre(dg);

            for (Entry<Integer, HCAClasse> entry : degre.getListClasses().entrySet()) {
                int idClasse = entry.getKey();
                HCAClasse classe = entry.getValue();
                HoraireClasse horaire = (HoraireClasse) FlyWeight.getFlyWeight(FlyWeight.HORAIRE_CLASSE).get(idClasse);
                HCAConverter.convertToHoraireClasse(classe, horaire);
            }
        }
    }


    public static void convertToHoraireClasse(HCAClasse classe, HoraireClasse horaire) {
        for (HCACoursClassView cours : classe.getListCours()) {
            HCours hCours = HCAConverter.convertToHCours(cours.basicElement());

            if (cours.basicElement().getLocation().getJournee() != 0) {
                Day day = horaire.getKernel().getChildren().get(
                        cours.basicElement().getLocation().getJournee() - 1);

                int debut = cours.basicElement().getLocation().getDebut();
                int fin = cours.basicElement().getLocation().getFin();

                for (int i = debut; i <= fin; i++) {
                    day.getChildren().get(i - 1).setCours(hCours);
                }
            }
        }
    }


    public static void convertToHoraireProf(HCAProf prof, HoraireProf horaire) {
        for (HCACoursProfView cours : prof.getListCours()) {
            HCours hCours = HCAConverter.convertToHCours(cours.basicElement());

            if (cours.basicElement().getLocation().getJournee() != 0) {
                Day day = horaire.getKernel().getChildren().get(
                        cours.basicElement().getLocation().getJournee() - 1);

                int debut = cours.basicElement().getLocation().getDebut();
                int fin = cours.basicElement().getLocation().getFin();

                for (int i = debut; i <= fin; i++) {
                    day.getChildren().get(i - 1).setCours(hCours);
                }
            }
        }
    }


    public static void convertAllHCAProfToHorairesProfInFlyWeiht() throws DatabaseAccessException, TriggerException {
        HCAFactoryManager manager = HCAFactoryManager.getInstance();
        HCAProfsSet profSet = manager.getProfsSet();

        for (Entry<Integer, HCAProf> entry : profSet.getListProf().entrySet()) {
            int idPr = entry.getKey();
            HCAProf prof = entry.getValue();
            HoraireProf horaire = (HoraireProf) FlyWeight.getFlyWeight(FlyWeight.HORAIRE_PROF).get(idPr);
            HCAConverter.convertToHoraireProf(prof, horaire);
        }
    }
}