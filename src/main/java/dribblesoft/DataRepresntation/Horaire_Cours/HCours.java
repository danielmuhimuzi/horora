package dribblesoft.DataRepresntation.Horaire_Cours;

import dribblesoft.DataRepresntation.DataModel.ContrainteClasse;
import dribblesoft.DataRepresntation.DataModel.Cours;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.flyWeight.FlyWeight;

import java.util.ArrayList;
import java.util.HashSet;

public class HCours {
	private int cours;
	private int classe;
	private int prof;
	private int preference;
	private int nbrH;
	private int nbrHC;
	private int empreinte;
	private int priority;
	private boolean ctrCl;
	private ContrainteClasse cc;
	private String msg;
	private ArrayList<Integer> classes;
	private static final HashSet<Integer> empreintesTruck = new HashSet<>();

	public HCours() {
	}

	public HCours(Cours cours) throws DatabaseAccessException, TriggerException {
		this.cours = cours.getId();
		this.setProf(cours.getProf().getValeur());
		this.preference = cours.getContrCours().getPreference().getValeur();
		this.nbrH = cours.getContrCours().getNbrHeures().getValeur();
		this.nbrHC = cours.getContrCours().getNbrHeuresCons().getValeur();
		this.classe = cours.getClasse().getValeur();
		this.ctrCl = false;
		this.cc = (ContrainteClasse)FlyWeight.getFlyWeight(6).get(this.cours);
		if (this.cc != null) {
			this.classes = this.cc.getListClasse();
			this.ctrCl = true;
		}
		this.empreinte = this.createEmpreinte();
	}

	private int createEmpreinte() {
		int retour = (int)(Math.random() * 1.0E8);
		if (empreintesTruck.add(retour)) {
			return retour;
		}
		return this.createEmpreinte();
	}

	public int getCours() {
		return this.cours;
	}

	public void setCours(int cours) {
		this.cours = cours;
	}

	public int getProf() {
		return this.prof;
	}

	public void setProf(int prof) {
		this.prof = prof;
	}

	public int getPreference() {
		return this.preference;
	}

	public void setPreference(int preference) {
		this.preference = preference;
	}

	public int getNbrH() {
		return this.nbrH;
	}

	public void setNbrH(int nbrH) {
		this.nbrH = nbrH;
	}

	public int getNbrHC() {
		return this.nbrHC;
	}

	public void setNbrHC(int nbrHC) {
		this.nbrHC = nbrHC;
	}

	public int getEmpreinte() {
		return this.empreinte;
	}

	public void setEmpreinte(int empreinte) {
		this.empreinte = empreinte;
	}

	public static ArrayList<HCours> getHCours(Cours cours) throws DatabaseAccessException, TriggerException {
		int x = cours.getContrCours().getNbrHeures().getValeur();
		int y = cours.getContrCours().getNbrHeuresCons().getValeur();
		int n = 0;
		ArrayList<HCours> liste = new ArrayList<HCours>();
		n = y > 0 ? x / y : x;
		int i = 0;
		while (i < n) {
			HCours hCours = new HCours(cours);
			liste.add(hCours);
			++i;
		}
		return liste;
	}

	public String getMsg() {
		return this.msg;
	}

	public void setMsg(String msg) {
		this.msg = msg;
	}

	public int getClasse() {
		return this.classe;
	}

	public void setClasse(int classe) {
		this.classe = classe;
	}

	public boolean hasContrClasse() {
		return this.ctrCl;
	}

	public ArrayList<Integer> getListClasses() {
		return this.classes;
	}

	public int getPriority() {
		return this.priority;
	}

	public ContrainteClasse getContrainteClasse() {
		return this.cc;
	}

	@Override
	public boolean equals(Object o) {
    // Check for reference equality
    if (this == o) {
        return true;
    }
    
    // Check for null and type compatibility
    if (o == null || getClass() != o.getClass()) {
        return false;
    }

    // Cast and compare relevant fields
    HCours comp = (HCours) o;

    // Compare cc field if present
    if (this.cc != null && comp.cc != null) {
        if (!Integer.valueOf(this.cc.getId()).equals(comp.cc.getId())) {
            return false;
        }
    } else if (this.cc != comp.cc) { // Ensure consistency if cc is null in either object
        return false;
    }

    // Compare other significant fields if needed
    return this.cours == comp.cours
        && this.classe == comp.classe
        && this.prof == comp.prof
        && this.empreinte == comp.empreinte;
}
}