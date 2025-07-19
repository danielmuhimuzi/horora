package dribblesoft.salleExamenAlgorithm.heavyComponents;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.Classe;
import dribblesoft.DataRepresntation.DataModel.Classe.Degre;
import dribblesoft.DataRepresntation.DataModel.Eleve;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.flyWeight.FlyWeight;
import dribblesoft.salleExamenAlgorithm.basics.SEAEleve;
import dribblesoft.salleExamenAlgorithm.utility.SEAHachage;
import javafx.beans.Observable;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.util.Callback;

import java.util.LinkedList;

public class SEAClasse {
    private final int id;
    private final int option;
    private final Classe.Degre degre;

    private ObservableList<SEAEleve> listEleves;
    private final LinkedList<SEAEleve> waitingQueue;

    private final ReadOnlyIntegerWrapper index;
    private final ReadOnlyIntegerWrapper remaining;
    private final int size;

    private SEAHachage hachageCourrant;

    public SEAClasse(Classe classe) throws DatabaseAccessException, TriggerException {
        this.id = classe.getId();
        this.option = classe.getOption().getValeur();
        this.degre = classe.getDegre().getValeur();
        this.waitingQueue = new LinkedList<>();
        this.size = classe.getListeEleves().size();
        this.index = new ReadOnlyIntegerWrapper(0);
        this.remaining = new ReadOnlyIntegerWrapper(0);
        this.remaining.bind(Bindings.createIntegerBinding(() -> size - index.get(), index));

        this.createListEleves(classe);
    }


    private void createListEleves(Classe classe) throws DatabaseAccessException, TriggerException {
        // TODO Auto-generated method stub
        Callback<SEAEleve, Observable[]> callback = new Callback<>() {

            @Override
            public Observable[] call(SEAEleve eleve) {
                // TODO Auto-generated method stub
                return new Observable[] {eleve.getHashedProperty()};
            }
        };

        this.listEleves = FXCollections.observableArrayList(callback);

        this.listEleves.addListener(new ListChangeListener<SEAEleve>() {

            @Override
            public void onChanged(Change<? extends SEAEleve> change) {
                // TODO Auto-generated method stub
                while(change.next()) {
                    if(change.wasUpdated()) {
                        int i = change.getFrom();
                        int j = change.getTo();

                        for(int k = i; k < j; k++) {
                            SEAEleve eleve = change.getList().get(k);

                            if(eleve.getHashedProperty().get()) {
                                waitingQueue.add(eleve);
                                int oldValue = index.get();
                                index.set(++oldValue);
                            }
                        }
                    }
                }
            }
        });


        for(BaseDataModel base : FlyWeight.getFlyWeight(FlyWeight.ELEVE).getForEach(classe.getListeEleves())) {
            SEAEleve eleve = new SEAEleve((Eleve)base);
            eleve.setDegre(degre);
            eleve.setOption(option);
            this.listEleves.add(eleve);
        }
    }


    public int getId() {
        return this.id;
    }


    public int getOption() {
        return this.option;
    }


    public Degre getDegre() {
        return this.degre;
    }


    public ObservableList<SEAEleve> getListEleves(){
        return FXCollections.unmodifiableObservableList(this.listEleves);
    }


    public LinkedList<SEAEleve> getWaitingList(){
        return this.waitingQueue;
    }


    public int getIndex() {
        return this.index.get();
    }


    public ReadOnlyIntegerProperty remainingProperty() {
        return this.remaining.getReadOnlyProperty();
    }


    public void hash(int range, SEAHachage hachage) {
        int i = index.get();

        for(int j = 0; j < range; j++)
            this.listEleves.get(i + j).setHachage(hachage);

        this.hachageCourrant = hachage;
        index.set(i + range);
    }


    public SEAHachage getHachageCourrant() {
        return hachageCourrant;
    }
}