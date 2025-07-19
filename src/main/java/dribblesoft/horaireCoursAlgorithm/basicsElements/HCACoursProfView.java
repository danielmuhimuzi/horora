package dribblesoft.horaireCoursAlgorithm.basicsElements;

import java.util.Objects;

public record HCACoursProfView(HCABasicElement basicElement) implements Comparable<HCACoursProfView> {

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;

        if (o == null || o.getClass() != this.getClass())
            return false;

        HCACoursProfView comp = (HCACoursProfView) o;
        return this.basicElement.getCours().equalsInRegardToProf(comp.basicElement.getCours());
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.basicElement.getCours());
    }

    @Override
    public int compareTo(HCACoursProfView o) {
        // TODO Auto-generated method stub
        return this.basicElement.compareTo(o.basicElement);
    }

    public HCABasicElement getBasicElement() {
        return this.basicElement;
    }
}