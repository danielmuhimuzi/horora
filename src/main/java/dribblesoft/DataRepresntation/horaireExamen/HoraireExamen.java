package dribblesoft.DataRepresntation.horaireExamen;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.DataModel.StructHorEx;
import dribblesoft.DataRepresntation.DataModel.StructHorExAssigner;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;

public abstract class HoraireExamen extends BaseDataModel {
    private StructHorEx struct;
    private StructHorExAssigner assigner;
    private final ExamPeriod kernel;
    private final int type;
    private final int session;

    public static final int SESSION_PREMIER_SEMESTRE = 1;
    public static final int SESSION_SECOND_SEMESTRE = 2;

    public HoraireExamen(int type, int session) throws DatabaseAccessException, TriggerException {
        super(0);
        this.type = type;
        this.session = session;
        this.kernel = new ExamPeriod();
        this.kernel.setSession(session);
    }

    public HoraireExamen(int id, int type, int session) throws DatabaseAccessException, TriggerException {
        super(id);
        this.type = type;
        this.session = session;
        this.kernel = new ExamPeriod();
        this.kernel.setSession(session);
        this.selectStruct();
        this.buildKernel();
    }

    public abstract void buildKernel() throws DatabaseAccessException, TriggerException;

    @Override
    public abstract void insert() throws DatabaseAccessException, TriggerException;

    @Override
    public abstract void update() throws DatabaseAccessException, TriggerException;

    @Override
    public abstract void select() throws DatabaseAccessException, TriggerException;

    @Override
    public abstract void delete() throws DatabaseAccessException, TriggerException;

    @Override
    public abstract void buildQuery();

    public abstract void selectStruct() throws DatabaseAccessException, TriggerException;

    public StructHorEx getStruct() {
        return this.struct;
    }

    public void setStruct(StructHorEx struct) {
        this.struct = struct;
    }

    public ExamPeriod getKernel() {
        return this.kernel;
    }

    public StructHorExAssigner getAssigner() {
        return this.assigner;
    }

    public void setAssigner(StructHorExAssigner assigner) {
        this.assigner = assigner;
    }

    public int getType() {
        return this.type;
    }

    public int getSession() {
        return this.session;
    }
}