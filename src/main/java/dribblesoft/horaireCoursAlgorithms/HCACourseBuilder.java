package dribblesoft.horaireCoursAlgorithms;

import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DataRepresntation.Horaire_Cours.Day;
import dribblesoft.DataRepresntation.Horaire_Cours.HoraireClasse;
import dribblesoft.DataRepresntation.Horaire_Cours.HoraireProf;
import dribblesoft.DataRepresntation.Horaire_Cours.StructHoraireCours;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.flyWeight.FlyWeight;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class  HCACourseBuilder {
    private HCACourseSet courseSet;
    private HCASignalHandler signalHandler;

    /**
     * Constructeur par défaut
     */
    public HCACourseBuilder() {
        this.courseSet = new HCACourseSet();
    }

    /**
     * Constructeur avec un HCACourseSet spécifique
     *
     * @param courseSet L'ensemble de cours à utiliser
     */
    public HCACourseBuilder(HCACourseSet courseSet) {
        this.courseSet = courseSet;
    }

    public void buildCourse(Cours course) throws TriggerException, DatabaseAccessException {
        int nbrCours = course.getContrCours().getNbrHeures().getValeur() /
            course.getContrCours().getNbrHeuresCons().getValeur();

        for(int n = 1; n <= nbrCours; n++) {
            HCACourse hcaCourse = new HCACourse(course, n);

            if (courseSet.addCourse(hcaCourse)) {
                HoraireClasse horaireClasse = (HoraireClasse) FlyWeight.getFlyWeight(FlyWeight.HORAIRE_CLASSE).get(course.getClasse().getValeur());
                StructHoraireCours classStruct = horaireClasse.getStruct();
                HoraireProf horaireProf = (HoraireProf) FlyWeight.getFlyWeight(FlyWeight.HORAIRE_PROF).get(course.getProf().getValeur());
                StructHoraireCours profStruct = horaireProf.getStruct();

                int nbrHCons = hcaCourse.getNbrHoursCons();

                // Créer des slots pour chaque jour de la semaine (1=lundi à 6=samedi)
                for (int day = 1; day <= 6; day++) {
                    // Déterminer le nombre d'heures disponibles pour ce jour
                    int nbrHDay = getAvailableHoursForDay(day, classStruct, profStruct);

                    // Vérifier si le jour est disponible en tenant compte du nombre d'heures
                    boolean isDayAvailable = isDayAvailable(day, horaireClasse, horaireProf, nbrHDay);

                    if (isDayAvailable) {
                        // Pour chaque heure de début possible dans la journée
                        for (int i = 1; i <= nbrHDay - nbrHCons + 1; i++) {
                            boolean isSlotAvailable = true;
                            Day classDay = horaireClasse.getKernel().getDay(day - 1);
                            Day profDay = horaireProf.getKernel().getDay(day - 1);

                            // Vérifier la disponibilité de chaque heure consécutive
                            for (int j = 0; j < nbrHCons; j++) {
                                if (!classDay.getHour(i + j - 1).isDisponible() || !profDay.getHour(i + j - 1).isDisponible()) {
                                    isSlotAvailable = false;
                                    break;
                                }
                            }

                            if (isSlotAvailable) {
                                HCASlot slot = new HCASlot(hcaCourse.getId(), n, i, i + nbrHCons - 1, day);
                                hcaCourse.getSuitableSlots().add(slot);
                            }
                        }
                    }
                }

                Collections.shuffle(hcaCourse.getSuitableSlots());
            }
        }
    }

    /**
     * Vérifie si un jour est disponible pour à la fois la classe et le professeur
     * Cette méthode gère également le cas où le jour n'est pas défini dans le kernel
     *
     * @param dayOfWeek jour de la semaine (1=lundi à 6=samedi)
     * @param horaireClasse horaire de la classe
     * @param horaireProf horaire du professeur
     * @param availableHours nombre d'heures disponibles ce jour-là
     * @return true si le jour est disponible, false sinon
     */
    private boolean isDayAvailable(int dayOfWeek, HoraireClasse horaireClasse, HoraireProf horaireProf, int availableHours) {
        // Si le nombre d'heures est 0, le jour n'est pas disponible
        if (availableHours <= 0) {
            return false;
        }

        // Vérifier si les objets kernel et day existent
        if (horaireClasse.getKernel() == null || horaireProf.getKernel() == null) {
            return false;
        }

        Day classDay = horaireClasse.getKernel().getDay(dayOfWeek -1);
        Day profDay = horaireProf.getKernel().getDay(dayOfWeek -1);

        // Si l'un des jours n'est pas défini dans le kernel, le jour n'est pas disponible
        if (classDay == null || profDay == null) {
            return false;
        }

        // Vérifier si les deux jours sont disponibles
        return classDay.isDisponible() && profDay.isDisponible();
    }

    /**
     * Détermine le nombre d'heures disponibles pour un jour donné
     * @param dayOfWeek jour de la semaine (1=lundi à 6=samedi)
     * @param classStruct structure horaire de la classe
     * @param profStruct structure horaire du professeur
     * @return nombre d'heures disponibles pour ce jour
     */
    private int getAvailableHoursForDay(int dayOfWeek, StructHoraireCours classStruct, StructHoraireCours profStruct) {
        return switch (dayOfWeek) {
            case 1 -> // Lundi
                    Math.min(classStruct.getLundi().getValeur(), profStruct.getLundi().getValeur());
            case 2 -> // Mardi
                    Math.min(classStruct.getMardi().getValeur(), profStruct.getMardi().getValeur());
            case 3 -> // Mercredi
                    Math.min(classStruct.getMercredi().getValeur(), profStruct.getMercredi().getValeur());
            case 4 -> // Jeudi
                    Math.min(classStruct.getJeudi().getValeur(), profStruct.getJeudi().getValeur());
            case 5 -> // Vendredi
                    Math.min(classStruct.getVendredi().getValeur(), profStruct.getVendredi().getValeur());
            case 6 -> // Samedi
                    Math.min(classStruct.getSamedi().getValeur(), profStruct.getSamedi().getValeur());
            default -> 0;
        };
    }

    public void linkSlots(){
        for(HCACourse currentCourse : this.courseSet.getAllCourses()){
            for(HCASlot currentSlot : currentCourse.getSuitableSlots()){
                Set<HCASlot> linkedSlots = new HashSet<>();

                for(HCACourse teacherCourse : this.courseSet.getCoursesPerTeacherMap().get(currentCourse.getTeacher())){
                    for(HCASlot teacherCourseSlot : teacherCourse.getSuitableSlots()){
                        if(teacherCourseSlot.traverse(currentSlot)){
                            linkedSlots.add(teacherCourseSlot);
                        }
                    }
                }

                for(int idCl : currentCourse.getListClasses()){
                    for(HCACourse classCourse : this.courseSet.getCoursesPerClassMap().get(idCl)){
                        for(HCASlot classCourseSlot : classCourse.getSuitableSlots()){
                            if(classCourseSlot.traverse(currentSlot)){
                                linkedSlots.add(classCourseSlot);
                            }
                        }
                    }
                }

                currentSlot.setLinkedSlots(linkedSlots);
            }
        }
    }

    public HCACourseSet getCourseSet() {
        return courseSet;
    }

    public void setCourseSet(HCACourseSet courseSet) {
        this.courseSet = courseSet;
    }

    public HCASignalHandler getSignalHandler() {
        return signalHandler;
    }

    public void setSignalHandler(HCASignalHandler signalHandler) {
        this.signalHandler = signalHandler;
    }
}
