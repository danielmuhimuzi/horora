package dribblesoft.horaireCoursAlgorithm.strategy;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;

class ExtractorKey {
    private final int prof;
    private final int duree;
    private final HashSet<Integer> classes;

    public ExtractorKey(int prof, int duree, List<Integer> classes) {
        this.prof = prof;
        this.duree = duree;
        this.classes = new HashSet<>(classes);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || this.getClass() != o.getClass()) return false;

        ExtractorKey comp = (ExtractorKey) o;
        return this.prof == comp.prof &&
                this.duree == comp.duree &&
                this.classes.equals(comp.classes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.prof, this.duree, this.classes);
    }
}