package dribblesoft.algorithms.hc.verification;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DataRepresntation.horaireExamen.DayEx;
import dribblesoft.DataRepresntation.horaireExamen.HEComponent;
import dribblesoft.DataRepresntation.horaireExamen.HoraireExamenClasse;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.flyWeight.FlyWeight;

import java.util.ArrayList;
import java.util.List;

public class HECVer {
    private final Classe classe;
    private final HoraireExamenClasse horaire;
    private final ArrayList<Cours> listCours;

    private int nbrOfBlocus = 0;
    private int nbrOfOrd = 0;
    private int nbrOfExPerDay = 0;

    private int nbrOfBlocusCourses = 0;
    private int nbrOfMajorCourses = 0;
    private int nbrOfMinorCourses = 0;

    private String blocusText = "";
    private String majorText = "";
    private String minorText = "";
    private String recommandationText = "";

    private boolean blocusInvalid = false;
    private boolean majorInvalid = false;
    private boolean minorInvalid = false;

    public HECVer(Classe classe, int session) throws DatabaseAccessException, TriggerException {
        this.classe = classe;
        this.listCours = new ArrayList<>();

        int fwArg = switch (session) {
            case 1 -> FlyWeight.HORAIRE_EX_CL_S1;
            case 2 -> FlyWeight.HORAIRE_EX_CL_S2;
            default -> 0;
        };

        this.horaire = (HoraireExamenClasse) FlyWeight.getFlyWeight(fwArg).get(classe.getId());
        this.horaire.selectStruct();
        this.horaire.getKernel().getChildren().clear();
        this.horaire.buildKernel();

        buildListCours();
        computeScheduleProperties();
        computeCoursesProperties();
    }

    private void buildListCours() throws DatabaseAccessException, TriggerException {
        for (BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.COURS).getForEach(this.classe.getListeCours())) {
            this.listCours.add((Cours) base);
        }
    }

    private void computeScheduleProperties() {
        for (List<HEComponent> listComponent : this.horaire.getKernel().getChildren().values()) {
            DayEx day = (DayEx) listComponent.get(0);
            if (!day.isDisponibility()) continue;
            if (day.isBlocus()) {
                nbrOfBlocus++;
            } else {
                nbrOfOrd++;
            }
        }
        this.nbrOfExPerDay = this.horaire.getStruct().getNbrExParJour();
    }

    private void computeCoursesProperties() throws DatabaseAccessException, TriggerException {
        for (Cours cours : this.listCours) {
            if (cours.getContrEx().getStatutEx().getValeur() != 2) continue;
            switch (cours.getContrEx().getImportance().getValeur()) {
                case BLOCUS -> nbrOfBlocusCourses++;
                case MAJEUR -> nbrOfMajorCourses++;
                case MINEUR -> nbrOfMinorCourses++;
            }
        }
    }

    public void computeValidity() {
        if (nbrOfBlocus < nbrOfBlocusCourses) {
            blocusInvalid = true;
            blocusText = "Il y a " + nbrOfBlocusCourses + " cours de blocus mais seulement " + nbrOfBlocus + " jours de blocus.";
        }

        if (nbrOfOrd < nbrOfMajorCourses) {
            majorInvalid = true;
            majorText = "Il y a " + nbrOfMajorCourses + " cours majeurs mais seulement " + nbrOfOrd + " jours d'examens ordinaires.";
        }

        if (nbrOfExPerDay > 1 && nbrOfMinorCourses > 0 && nbrOfOrd * 2 < nbrOfMajorCourses + nbrOfMinorCourses) {
            minorInvalid = true;
            minorText = "Il y a " + nbrOfMinorCourses + " cours mineurs mais seulement " + nbrOfOrd + " jours d'examens ordinaires.";
        }

        if (isInvalid()) {
            recommandationText = "Veuillez ajuster les contraintes des cours ou les dates d'examen (début, fin, blocus).";
        }
    }

    public String getAllMessages() {
        StringBuilder sb = new StringBuilder();
        if (blocusInvalid && !blocusText.isEmpty()) sb.append(blocusText).append("\n");
        if (majorInvalid && !majorText.isEmpty()) sb.append(majorText).append("\n");
        if (minorInvalid && !minorText.isEmpty()) sb.append(minorText).append("\n");
        if (isInvalid() && !recommandationText.isEmpty()) sb.append("\n").append(recommandationText);
        return sb.toString().trim();
    }

    public int getNbrOfBlocus() {
        return nbrOfBlocus;
    }

    public int getNbrOfOrd() {
        return nbrOfOrd;
    }

    public int getNbrOfBlocusCourses() {
        return nbrOfBlocusCourses;
    }

    public int getNbrOfMajorCourses() {
        return nbrOfMajorCourses;
    }

    public int getNbrOfMinorCourses() {
        return nbrOfMinorCourses;
    }

    public String getBlocusText() {
        return blocusText;
    }

    public String getMajorText() {
        return majorText;
    }

    public String getMinorText() {
        return minorText;
    }

    public boolean isBlocusInvalid() {
        return blocusInvalid;
    }

    public boolean isMajorInvalid() {
        return majorInvalid;
    }

    public boolean isMinorInvalid() {
        return minorInvalid;
    }

    public boolean isInvalid() {
        return blocusInvalid || majorInvalid || minorInvalid;
    }

    public String getRecommandationText() {
        return recommandationText;
    }

    public Classe getClasse() {
        return classe;
    }
}