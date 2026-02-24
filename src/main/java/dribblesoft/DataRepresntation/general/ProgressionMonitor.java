/*
 * Decompiled with CFR 0.152.
 */
package dribblesoft.DataRepresntation.general;


import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.Query;
import dribblesoft.DatabaseAccess.RootAccess.QueryBuilderDirector;
import dribblesoft.DatabaseAccess.RootAccess.Data;

import java.sql.ResultSet;
import java.sql.SQLException;

public class ProgressionMonitor
extends BaseDataModel {
    private boolean ecole;
    private boolean options;
    private boolean classe;
    private boolean eleves;
    private boolean cours;
    private boolean profs;
    private boolean horaireCours;
    private boolean horaireEx1hs;
    private boolean horaireEx1so;
    private boolean horaireEx2hs;
    private boolean horaireEx2so;
    private boolean horaireExRatt;
    private boolean assignPlaces1s;
    private boolean assignPlaces2s;
    private boolean sallesEx1s;
    private boolean sallesEx2s;
    private static ProgressionMonitor uniqueInstance;
    private boolean activationCompleted;

    private ProgressionMonitor() throws DatabaseAccessException, TriggerException {
        this.select();
    }

    public boolean isEcoleReady() {
        return this.ecole;
    }

    public void setEcole(boolean ecole) {
        this.ecole = ecole;
    }

    public boolean isOptionsReady() {
        return this.options;
    }

    public void setOptions(boolean options) {
        this.options = options;
    }

    public boolean isClasseReady() {
        return this.classe;
    }

    public void setClasse(boolean classe) {
        this.classe = classe;
    }

    public boolean isElevesReady() {
        return this.eleves;
    }

    public void setEleves(boolean eleves) {
        this.eleves = eleves;
    }

    public boolean isCoursReady() {
        return this.cours;
    }

    public void setCours(boolean cours) {
        this.cours = cours;
    }

    public boolean isProfsReady() {
        return this.profs;
    }

    public void setProfs(boolean profs) {
        this.profs = profs;
    }

    public boolean isHoraireCoursReady() {
        return this.horaireCours;
    }

    public void setHoraireCours(boolean horaireCours) {
        this.horaireCours = horaireCours;
    }

    public boolean isHoraireEx1hsReady() {
        return this.horaireEx1hs;
    }

    public void setHoraireEx1hs(boolean horaireEx1hs) {
        this.horaireEx1hs = horaireEx1hs;
    }

    public boolean isHoraireEx1soReady() {
        return this.horaireEx1so;
    }

    public void setHoraireEx1so(boolean horaireEx1so) {
        this.horaireEx1so = horaireEx1so;
    }

    public boolean isHoraireEx2hsReady() {
        return this.horaireEx2hs;
    }

    public void setHoraireEx2hs(boolean horaireEx2hs) {
        this.horaireEx2hs = horaireEx2hs;
    }

    public boolean isHoraireEx2soReady() {
        return this.horaireEx2so;
    }

    public void setHoraireEx2so(boolean horaireEx2so) {
        this.horaireEx2so = horaireEx2so;
    }

    public boolean isHoraireExRattready() {
        return this.horaireExRatt;
    }

    public void setHoraireExRatt(boolean horaireExRatt) {
        this.horaireExRatt = horaireExRatt;
    }

    public boolean isAssignPlaces1sReady() {
        return this.assignPlaces1s;
    }

    public void setAssignPlaces1s(boolean assignPlaces1s) {
        this.assignPlaces1s = assignPlaces1s;
    }

    public boolean isAssignPlaces2sReady() {
        return this.assignPlaces2s;
    }

    public void setAssignPlaces2s(boolean assignPlaces2s) {
        this.assignPlaces2s = assignPlaces2s;
    }

    public boolean isSallesEx1sReady() {
        return this.sallesEx1s;
    }

    public void setSallesEx1s(boolean sallesEx1s) {
        this.sallesEx1s = sallesEx1s;
    }

    public boolean isSallesEx2sReady() {
        return this.sallesEx2s;
    }

    public void setSallesEx2s(boolean sallesEx2s) {
        this.sallesEx2s = sallesEx2s;
    }

    @Override
    public void insert() throws DatabaseAccessException, TriggerException {
    }

    @Override
    public void update() throws DatabaseAccessException, TriggerException {
        Data<Boolean> data;
        Query query = this.getQuery();
        query.setQueryType(3);

        if (this.ecole) {
            query.eraseData();
            data = new Data<Boolean>("valeur", this.ecole);
            data.setUpdated();
            query.putData(data);
            query.setWhereClause("WHERE attribut = 'creation_ecole'");
            QueryBuilderDirector.execute(query);
        }

        if (this.options) {
            query.eraseData();
            data = new Data<Boolean>("valeur", this.options);
            data.setUpdated();
            query.putData(data);
            query.setWhereClause("WHERE attribut = 'creation_options'");
            QueryBuilderDirector.execute(query);
        }

        if (this.classe) {
            query.eraseData();
            data = new Data<Boolean>("valeur", this.classe);
            data.setUpdated();
            query.putData(data);
            query.setWhereClause("WHERE attribut = 'creation_classes'");
            QueryBuilderDirector.execute(query);
        }

        if (this.cours) {
            query.eraseData();
            data = new Data<Boolean>("valeur", this.cours);
            data.setUpdated();
            query.putData(data);
            query.setWhereClause("WHERE attribut = 'creation_cours'");
            QueryBuilderDirector.execute(query);
        }

        if (this.eleves) {
            query.eraseData();
            data = new Data<Boolean>("valeur", this.eleves);
            data.setUpdated();
            query.putData(data);
            query.setWhereClause("WHERE attribut = 'enregistrement_eleves'");
            QueryBuilderDirector.execute(query);
        }

        if (this.profs) {
            query.eraseData();
            data = new Data<Boolean>("valeur", this.profs);
            data.setUpdated();
            query.putData(data);
            query.setWhereClause("WHERE attribut = 'enregistrement_enseignants'");
            QueryBuilderDirector.execute(query);
        }

        if (this.horaireCours) {
            query.eraseData();
            data = new Data<Boolean>("valeur", this.horaireCours);
            data.setUpdated();
            query.putData(data);
            query.setWhereClause("WHERE attribut = 'creation_horaires_des_cours'");
            QueryBuilderDirector.execute(query);
        }

        if (this.horaireEx1so) {
            query.eraseData();
            data = new Data<Boolean>("valeur", this.horaireEx1so);
            data.setUpdated();
            query.putData(data);
            query.setWhereClause("WHERE attribut = 'creation_horaire_ex_1s_so'");
            QueryBuilderDirector.execute(query);
        }

        if (this.horaireEx1hs) {
            query.eraseData();
            data = new Data<Boolean>("valeur", this.horaireEx1hs);
            data.setUpdated();
            query.putData(data);
            query.setWhereClause("WHERE attribut = 'creation_horaire_ex_1s_hs'");
            QueryBuilderDirector.execute(query);
        }

        if (this.horaireEx2so) {
            query.eraseData();
            data = new Data<Boolean>("valeur", this.horaireEx2so);
            data.setUpdated();
            query.putData(data);
            query.setWhereClause("WHERE attribut = 'creation_horaire_ex_2s_so'");
            QueryBuilderDirector.execute(query);
        }

        if (this.horaireEx2hs) {
            query.eraseData();
            data = new Data<Boolean>("valeur", this.horaireEx2hs);
            data.setUpdated();
            query.putData(data);
            query.setWhereClause("WHERE attribut = 'creation_horaire_ex_2s_hs'");
            QueryBuilderDirector.execute(query);
        }

        if (this.assignPlaces1s) {
            query.eraseData();
            data = new Data<Boolean>("valeur", this.assignPlaces1s);
            data.setUpdated();
            query.putData(data);
            query.setWhereClause("WHERE attribut = 'assignation_place_ex_1s'");
            QueryBuilderDirector.execute(query);
        }

        if (this.assignPlaces2s) {
            query.eraseData();
            data = new Data<Boolean>("valeur", this.assignPlaces2s);
            data.setUpdated();
            query.putData(data);
            query.setWhereClause("WHERE attribut = 'assignation_place_ex_2s'");
            QueryBuilderDirector.execute(query);
        }

        if (this.sallesEx1s) {
            query.eraseData();
            data = new Data<Boolean>("valeur", this.sallesEx1s);
            data.setUpdated();
            query.putData(data);
            query.setWhereClause("WHERE attribut = 'creation_salles_examens1s'");
            QueryBuilderDirector.execute(query);
        }

        if (this.sallesEx2s) {
            query.eraseData();
            data = new Data<Boolean>("valeur", this.sallesEx2s);
            data.setUpdated();
            query.putData(data);
            query.setWhereClause("WHERE attribut = 'creation_salles_examens2s'");
            QueryBuilderDirector.execute(query);
        }

        if (this.horaireExRatt) {
            query.eraseData();
            data = new Data<Boolean>("valeur", this.horaireExRatt);
            data.setUpdated();
            query.putData(data);
            query.setWhereClause("WHERE attribut = 'horaire_ex_ratt'");
            QueryBuilderDirector.execute(query);
        }

        if (this.activationCompleted) {
            query.eraseData();
            data = new Data<Boolean>("valeur", this.activationCompleted);
            data.setUpdated();
            query.putData(data);
            query.setWhereClause("WHERE attribut = 'av'");
            QueryBuilderDirector.execute(query);
        }
    }

    @Override
    public void select() throws DatabaseAccessException, TriggerException {
        this.getQuery().setQueryType(1);
        QueryBuilderDirector.execute(this.getQuery());
        ResultSet rs = this.getQuery().getResultatSet();
        try {
            while (rs.next()) {
                if (rs.getString("attribut").equals("creation_ecole")) {
                    this.ecole = rs.getBoolean("valeur");
                    continue;
                }
                if (rs.getString("attribut").equals("creation_options")) {
                    this.options = rs.getBoolean("valeur");
                    continue;
                }
                if (rs.getString("attribut").equals("creation_classes")) {
                    this.classe = rs.getBoolean("valeur");
                    continue;
                }
                if (rs.getString("attribut").equals("creation_cours")) {
                    this.cours = rs.getBoolean("valeur");
                    continue;
                }
                if (rs.getString("attribut").equals("enregistrement_eleves")) {
                    this.eleves = rs.getBoolean("valeur");
                    continue;
                }
                if (rs.getString("attribut").equals("enregistrement_enseignants")) {
                    this.profs = rs.getBoolean("valeur");
                    continue;
                }
                if (rs.getString("attribut").equals("creation_horaires_des_cours")) {
                    this.horaireCours = rs.getBoolean("valeur");
                    continue;
                }
                if (rs.getString("attribut").equals("creation_horaire_ex_1s_so")) {
                    this.horaireEx1so = rs.getBoolean("valeur");
                    continue;
                }
                if (rs.getString("attribut").equals("creation_horaire_ex_1s_hs")) {
                    this.horaireEx1hs = rs.getBoolean("valeur");
                    continue;
                }
                if (rs.getString("attribut").equals("creation_horaire_ex_2s_so")) {
                    this.horaireEx2so = rs.getBoolean("valeur");
                    continue;
                }
                if (rs.getString("attribut").equals("creation_horaire_ex_2s_hs")) {
                    this.horaireEx2hs = rs.getBoolean("valeur");
                    continue;
                }
                if (rs.getString("attribut").equals("assignation_place_ex_1s")) {
                    this.assignPlaces1s = rs.getBoolean("valeur");
                    continue;
                }
                if (rs.getString("attribut").equals("assignation_place_ex_2s")) {
                    this.assignPlaces2s = rs.getBoolean("valeur");
                    continue;
                }
                if (rs.getString("attribut").equals("creation_salles_examens1s")) {
                    this.sallesEx1s = rs.getBoolean("valeur");
                    continue;
                }
                if (rs.getString("attribut").equals("creation_salles_examens2s")) {
                    this.sallesEx2s = rs.getBoolean("valeur");
                    continue;
                }
                if (rs.getString("attribut").equals("horaire_ex_ratt")) {
                    this.horaireExRatt = rs.getBoolean("valeur");
                    continue;
                }
                if (rs.getString("attribut").equals("av")) {
                    this.activationCompleted = rs.getBoolean("valeur");
                }
            }
        }
        catch (SQLException e) {
            System.exit(0);
        }
    }

    @Override
    public void delete() throws DatabaseAccessException, TriggerException {
    }

    @Override
    public void buildQuery() {
        Query query = this.getQuery();
        query.setTableName("ETAT_BASE_DES_DONNEES");
        query.setSelectAll();
    }

    public static ProgressionMonitor get() throws DatabaseAccessException, TriggerException {
        if (uniqueInstance == null) {
            uniqueInstance = new ProgressionMonitor();
        }
        return uniqueInstance;
    }

    public boolean isActivationCompleted() {
        return activationCompleted;
    }

    public void setActivationCompleted(boolean activationCompleted) {
        this.activationCompleted = activationCompleted;
    }
}
