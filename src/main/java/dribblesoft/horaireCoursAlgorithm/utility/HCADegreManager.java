package dribblesoft.horaireCoursAlgorithm.utility;

import dribblesoft.DataRepresntation.DataModel.Classe.Degre;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.horaireCoursAlgorithm.heavyComponents.HCADegre;

public class HCADegreManager {
    private final HCADegre septieme;
    private final HCADegre huitieme;
    private final HCADegre premiere;
    private final HCADegre deuxieme;
    private final HCADegre troisieme;
    private final HCADegre quatrieme;

    private static HCADegreManager instance;

    private HCADegreManager() throws DatabaseAccessException, TriggerException {
        this.septieme = new HCADegre(Degre.SEPTIEME);
        this.huitieme = new HCADegre(Degre.HUITIEME);
        this.premiere = new HCADegre(Degre.PREMIERE);
        this.deuxieme = new HCADegre(Degre.DEUXIEME);
        this.troisieme = new HCADegre(Degre.TROISIEME);
        this.quatrieme = new HCADegre(Degre.QUATRIEME);
    }

    public HCADegre getSeptieme() {
        return this.septieme;
    }

    public HCADegre getHuitieme() {
        return this.huitieme;
    }

    public HCADegre getPremiere() {
        return this.premiere;
    }

    public HCADegre getDeuxieme() {
        return this.deuxieme;
    }

    public HCADegre getTroisieme() {
        return this.troisieme;
    }

    public HCADegre getQuatrieme() {
        return this.quatrieme;
    }

    public HCADegre getHCADegre(Degre degre) {
        return switch (degre) {
            case SEPTIEME -> this.septieme;
            case HUITIEME -> this.huitieme;
            case PREMIERE -> this.premiere;
            case DEUXIEME -> this.deuxieme;
            case TROISIEME -> this.troisieme;
            case QUATRIEME -> this.quatrieme;
            default -> null;
        };
    }

    public static HCADegreManager getInstance() throws DatabaseAccessException, TriggerException {
        if (instance == null) {
            instance = new HCADegreManager();
        }
        return instance;
    }
}