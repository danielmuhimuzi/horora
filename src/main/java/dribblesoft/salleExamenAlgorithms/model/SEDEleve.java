package dribblesoft.salleExamenAlgorithms.model;

import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Classe.Degre;
import dribblesoft.DataRepresntation.DataModel.Eleve;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.flyWeight.FlyWeight;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

import java.util.Objects;

/**
 * Représente un élève pour l'algorithme de diversité des salles d'examen.
 * Cette classe stocke les informations essentielles d'un élève nécessaires
 * pour l'algorithme de placement.
 */
public class SEDEleve {

    private final int id;
    private final int classe;
    private final int option;
    private final int numOrdre;
    private final Degre degre;
    private final BooleanProperty placed;

    /**
     * Constructeur pour SEDEleve
     */
    public SEDEleve(Eleve eleve) throws TriggerException, DatabaseAccessException {
        this.id = eleve.getId();
        this.classe = eleve.getClasse().getValeur();
        this.numOrdre = eleve.getNumero();

        Classe cl = (Classe) FlyWeight.getFlyWeight(FlyWeight.CLASSE).get(classe);
        this.option = cl.getOption().getValeur();
        this.degre = cl.getDegre().getValeur();

        this.placed = new SimpleBooleanProperty(false);
    }

    /**
     * @return L'identifiant unique de l'élève
     */
    public int getId() {
        return id;
    }

    /**
     * @return La classe à laquelle l'élève appartient
     */
    public int getClasse() {
        return classe;
    }

    /**
     * @return L'option de l'élève
     */
    public int getOption() {
        return option;
    }

    /**
     * @return Le degré de l'élève
     */
    public Degre getDegre() {
        return degre;
    }

    /**
     * @return La propriété qui indique si l'élève est placé
     */
    public BooleanProperty placedProperty() {
        return placed;
    }

    /**
     * @return Vrai si l'élève est placé, faux sinon
     */
    public boolean isPlaced() {
        return placed.get();
    }

    /**
     * Définit si l'élève est placé ou non
     *
     * @param isPlaced Vrai pour marquer l'élève comme placé, faux sinon
     */
    public void setPlaced(boolean isPlaced) {
        placed.set(isPlaced);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SEDEleve sedEleve = (SEDEleve) o;
        return id == sedEleve.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "SEDEleve{" +
                "id=" + id +
                ", classe=" + classe +
                ", option=" + option +
                ", degre=" + degre +
                ", placed=" + placed.get() +
                '}';
    }

    public int getNumOrdre() {
        return numOrdre;
    }
}
