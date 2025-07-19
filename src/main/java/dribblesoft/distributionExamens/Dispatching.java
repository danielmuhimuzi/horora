package dribblesoft.distributionExamens;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.SalleExamenData;
import dribblesoft.DataRepresntation.horaireExamen.AssignationPlacesSalle;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.flyWeight.FlyWeight;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.TreeMap;


public class Dispatching extends BaseDataModel {
    private final int salle;
    private final int session;
    private final TreeMap<LocalDate, Dispatch> dispatchData;
    private final HashMap<Integer, Integer> classes;

    public Dispatching(int salle, int session) throws DatabaseAccessException, TriggerException {
        super(salle);
        this.salle = salle;
        this.session = session;
        this.dispatchData = new TreeMap<>();
        this.classes = new HashMap<>();

        AssignationPlacesSalle assPlaces = (AssignationPlacesSalle) FlyWeight.getFlyWeight(FlyWeight.ASS_PLACES_SALLE).get(this.salle);
        for (Map.Entry<Integer, HashSet<SalleExamenData>> entry : assPlaces.getListEleves().entrySet()) {
            this.classes.put(entry.getKey(), entry.getValue().size());
        }
    }

    @Override
    public int getId() {
        return this.salle;
    }

    public void setCoursDispatch(CoursDispatch cours, LocalDate date) {
        Dispatch dispatch = this.dispatchData.get(date);

        if (dispatch == null) {
            dispatch = new Dispatch(this.salle, date);
            cours.setNbrEleves(this.classes.get(cours.getClasse()));
            dispatch.addCoursDispatch(cours);
            this.dispatchData.put(date, dispatch);
        } else if (dispatch.getListCours().contains(cours)) {
            for (CoursDispatch oldCours : dispatch.getListCours()) {
                if (!cours.equals(oldCours)) continue;
                int oldNbrEleves = oldCours.getNbrEleves();
                int newNbrEleves = this.classes.get(cours.getClasse());
                oldCours.setNbrEleves(oldNbrEleves + newNbrEleves);
            }
        } else {
            cours.setNbrEleves(this.classes.get(cours.getClasse()));
            dispatch.addCoursDispatch(cours);
        }
    }

    public Dispatch getData(LocalDate date) {
        return this.dispatchData.get(date);
    }

    public TreeMap<LocalDate, Dispatch> getDispatchData() {
        return this.dispatchData;
    }

    @Override
    public void insert() throws DatabaseAccessException, TriggerException {
        // Méthode volontairement vide selon version décompilée
    }

    @Override
    public void update() throws DatabaseAccessException, TriggerException {
        // Méthode volontairement vide selon version décompilée
    }

    @Override
    public void select() throws DatabaseAccessException, TriggerException {
        // Méthode volontairement vide selon version décompilée
    }

    @Override
    public void delete() throws DatabaseAccessException, TriggerException {
        // Méthode volontairement vide selon version décompilée
    }

    @Override
    public void buildQuery() {
        // Méthode volontairement vide selon version décompilée
    }

    public int getSession() {
        return this.session;
    }
}
