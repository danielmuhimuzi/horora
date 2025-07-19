package dribblesoft.DataRepresntation.horaireExamen;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Objects;

public class DayEx extends HEComponent {
    private final LocalDate date;
    private final DayOfWeek dayOfWeek;
    private boolean blocus;

    public DayEx(LocalDate date) {
        super();
        this.date = date;
        this.dayOfWeek = date.getDayOfWeek();
    }

    public void setParent(ExamPeriod parent) {
        super.setParent(parent);
    }

    public void addChild(CellEx child) {
        super.addChild(child);
    }

    public LocalDate getDate() {
        return this.date;
    }

    public DayOfWeek getDayOfWeek() {
        return this.dayOfWeek;
    }

    public boolean isBlocus() {
        return this.blocus;
    }

    public void setBlocus(boolean blocus) {
        this.blocus = blocus;
    }

    @Override
    public int compareTo(HEComponent comp) {
        DayEx day = (DayEx) comp;
        return this.getDate().compareTo(day.getDate());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || o.getClass() != this.getClass())
            return false;
        return Objects.equals(this.date, ((DayEx) o).date);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.date);
    }
}