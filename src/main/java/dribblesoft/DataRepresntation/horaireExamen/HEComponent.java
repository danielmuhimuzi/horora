package dribblesoft.DataRepresntation.horaireExamen;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

public abstract class HEComponent implements Comparable<HEComponent> {
    private boolean disponibility;
    private boolean full = false;
    private HEComponent parent;
    private TreeMap<Integer, List<HEComponent>> children = new TreeMap<>();
    private int indice;
    private int session;

    public HEComponent() {
        this.children = new TreeMap<>();
        this.disponibility = true;
        this.full = false;
    }

    public boolean isDisponibility() {
        return this.disponibility;
    }

    public void setDisponibility(boolean disponibility) {
        this.disponibility = disponibility;
    }

    public boolean isFull() {
        return this.full;
    }

    public void setFull(boolean full) {
        this.full = full;
    }

    public HEComponent getParent() {
        return this.parent;
    }

    public void setParent(HEComponent parent) {
        this.parent = parent;
    }

    public TreeMap<Integer, List<HEComponent>> getChildren() {
        return this.children;
    }

    public int getIndice() {
        return this.indice;
    }

    public void setIndice(int indice) {
        this.indice = indice;
    }

    public void addChild(HEComponent child) {
        child.setSession(this.session);
        List<HEComponent> compList = this.children.computeIfAbsent(child.getIndice(), k -> new ArrayList<>());
        compList.add(child);
    }

    @Override
    public int compareTo(HEComponent comp) {
        return Integer.compare(this.indice, comp.indice);
    }

    public int getSession() {
        return this.session;
    }

    public void setSession(int session) {
        this.session = session;
    }
}
