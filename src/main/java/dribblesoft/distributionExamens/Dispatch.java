package dribblesoft.distributionExamens;

import java.time.LocalDate;
import java.util.HashSet;

public class Dispatch {
    private final int idSalle;
    private final LocalDate date;
    private final HashSet<CoursDispatch> listCours;

    public Dispatch(int salle, LocalDate date) {
        this.idSalle = salle;
        this.date = date;
        this.listCours = new HashSet<>();
    }

    public int getIdSalle() {
        return this.idSalle;
    }

    public LocalDate getDate() {
        return this.date;
    }

    public void addCoursDispatch(CoursDispatch cours) {
        this.listCours.add(cours);
    }

    public HashSet<CoursDispatch> getListCours() {
        return this.listCours;
    }
}
