package dribblesoft.horaireCoursAlgorithm.basicsElements;

public record HCACoursClassView(HCABasicElement basicElement) implements Comparable<HCACoursClassView> {

    @Override
    public boolean equals(Object o) {
        if (this == o) { // Check for reference equality
            return true;
        }
        if (o == null || getClass() != o.getClass()) { // Check for null and class type
            return false;
        }
        HCACoursClassView comp = (HCACoursClassView) o;
        // Check for null safety in the compared fields
        return basicElement != null && basicElement.getCours().equals(comp.basicElement.getCours());
    }

    @Override
    public int compareTo(HCACoursClassView o) {
        return this.basicElement.compareTo(o.basicElement);
    }
}