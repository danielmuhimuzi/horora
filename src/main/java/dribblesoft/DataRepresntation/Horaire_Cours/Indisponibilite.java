package dribblesoft.DataRepresntation.Horaire_Cours;

import dribblesoft.DataRepresntation.DataModel.BaseDataModel;
import dribblesoft.DataRepresntation.Utility.Field;
import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.*;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class Indisponibilite extends BaseDataModel {

	private final Field<Integer> typeHoraire;
	private final Field<Integer> typeIndispo;
	private Field<Integer> classe;
	private Field<Integer> enseignant;
	private final Field<Integer> indice;
	private final Field<Integer> jour;
	private final Field<String> msg;

	public Indisponibilite(int typeHoraire, int idOwner) throws DatabaseAccessException, TriggerException {
		super();
		// TODO Auto-generated constructor stub
		this.typeHoraire = new Field<Integer>("TYPE_HORAIRE", typeHoraire);
		this.typeIndispo = (new Field<Integer>("TYPE_INDISPONIBILITE", 0));
		this.indice = new Field<Integer>("INDICE", 0);
		this.msg = new Field<String>("MESSAGE");
		this.classe = new Field<Integer>("CLASSE", 0);
		this.enseignant = new Field<Integer>("ENSEIGNANT", 0);
		this.jour = new Field<Integer>("JOUR", 0);
		
		if(typeHoraire == Indisponibilite.HORAIRE_CLASSE)
			this.classe = new Field<Integer>("CLASSE", idOwner);
		
		if(typeHoraire == Indisponibilite.HORAIRE_ENSEIGNANT)
			this.enseignant = new Field<Integer>("ENSEIGNANT", idOwner);
	}

	public Indisponibilite(int id) throws DatabaseAccessException, TriggerException{
		super(id);
		this.typeHoraire = new Field<Integer>("TYPE_HORAIRE");
		this.typeIndispo = (new Field<Integer>("TYPE_INDISPONIBILITE"));
		this.indice = new Field<Integer>("INDICE");
		this.msg = new Field<String>("MESSAGE");
		this.classe = new Field<Integer>("CLASSE");
		this.enseignant = new Field<Integer>("ENSEIGNANT");
		this.jour = new Field<Integer>("JOUR");
		this.classe = new Field<Integer>("CLASSE");
		this.enseignant = new Field<Integer>("ENSEIGNANT");
		
		select();
	}
	
	@Override
	public void insert() throws DatabaseAccessException, TriggerException {
		// TODO Auto-generated method stub
		Query query = getQuery();
		query.eraseData();
		query.setQueryType(QueryTypes.INSERT);
		
		if(typeHoraire.getValeur() != null)
			query.putData(new Data<Integer>(typeHoraire.getAttribut(), typeHoraire.getValeur()));
		
		if(typeIndispo.getValeur() != null)
			query.putData(new Data<Integer>(typeIndispo.getAttribut(), typeIndispo.getValeur()));
		
		if(this.typeHoraire.getValeur() == Indisponibilite.HORAIRE_CLASSE)
			if(classe.getValeur() != null)
				query.putData(new Data<Integer>(classe.getAttribut(), classe.getValeur()));
		
		if(this.typeHoraire.getValeur() == Indisponibilite.HORAIRE_ENSEIGNANT)
			if(enseignant.getValeur() != null)
				query.putData(new Data<Integer>(enseignant.getAttribut(), enseignant.getValeur()));
		
		if(indice.getValeur() != null)
			query.putData(new Data<Integer>(indice.getAttribut(), indice.getValeur()));
		
		if(jour.getValeur() != null)
			query.putData(new Data<Integer>(jour.getAttribut(), jour.getValeur()));
		
		if(msg.getValeur() != null)
			query.putData(new Data<String>(msg.getAttribut(), msg.getValeur()));
		
		QueryBuilderDirector.execute(query);
	}

	@Override
	public void update() throws DatabaseAccessException, TriggerException {
		// TODO Auto-generated method stub

	}

	@Override
	public void select() throws DatabaseAccessException, TriggerException {
		// TODO Auto-generated method stub
		Query query = getQuery();
		query.eraseData();
		query.setQueryType(QueryTypes.SELECT);
		query.setWhereClause("WHERE ID = " + getId());
		
		QueryBuilderDirector.execute(query);
		
		ResultSet rs = query.getResultatSet();
		
		try {
			if(rs.next()) {
				typeHoraire.setValeur(rs.getInt(typeHoraire.getAttribut()));
				typeIndispo.setValeur(rs.getInt(typeIndispo.getAttribut()));
				classe.setValeur(rs.getInt(classe.getAttribut()));
				enseignant.setValeur(rs.getInt(enseignant.getAttribut()));
				indice.setValeur(rs.getInt(indice.getAttribut()));
				jour.setValeur(rs.getInt(jour.getAttribut()));
				msg.setValeur(rs.getString(msg.getAttribut()));
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			System.exit(0);
		}
	}

	@Override
	public void delete() throws DatabaseAccessException, TriggerException {
		// TODO Auto-generated method stub
		Query query = getQuery();
		query.eraseData();
		query.setQueryType(QueryTypes.DELETE);
		query.setWhereClause("WHERE ID = " + getId());
		
		QueryBuilderDirector.execute(query);
	}

	@Override
	public void buildQuery() {
		// TODO Auto-generated method stub
		getQuery().setTableName(DatabaseObjects.CONTRAINTES_HOR_COURS);
		getQuery().setSelectAll();
	}
	
	public static void deleteAll() throws DatabaseAccessException, TriggerException {
		Query query = new Query();
		query.setTableName(DatabaseObjects.CONTRAINTES_HOR_COURS);
		query.eraseData();
		query.setQueryType(QueryTypes.DELETE);
		
		QueryBuilderDirector.execute(query);
	}
	
	public Field<Integer> getTypeIndispo() {
		return typeIndispo;
	}

	public void setTypeIndispo(Integer typeIndispo) {
		this.typeIndispo.setValeur(typeIndispo);
	}

	public Field<Integer> getIndice() {
		return indice;
	}

	public void setIndice(Integer indice) {
		this.indice.setValeur(indice);
	}

	public Field<String> getMsg() {
		return msg;
	}

	public void setMsg(String msg) {
		this.msg.setValeur(msg);
	}

	public Field<Integer> getClasse() {
		return classe;
	}

	public void setClasse(Integer classe) {
		this.classe.setValeur(classe);;
	}

	public Field<Integer> getEnseignant() {
		return enseignant;
	}

	public void setEnseignant(Integer enseignant) {
		this.enseignant.setValeur(enseignant);
	}
	
	public Field<Integer> getJour() {
		return jour;
	}

	public void setJour(Integer jour) {
		this.jour.setValeur(jour);
	}

	public static ArrayList<Indisponibilite> getListe(int typeHoraire, int idOwner) throws DatabaseAccessException, TriggerException{
		ArrayList<Indisponibilite> liste = new ArrayList<Indisponibilite>();
		
		Query query = new Query();
		query.setTableName(DatabaseObjects.CONTRAINTES_HOR_COURS);
		query.setQueryType(QueryTypes.SELECT);
		query.putData(new Data<Integer>("ID"));
		
		if(typeHoraire == Indisponibilite.HORAIRE_CLASSE)
			query.setWhereClause("WHERE TYPE_HORAIRE = " + typeHoraire + " AND CLASSE = " + idOwner);
		
		if(typeHoraire == Indisponibilite.HORAIRE_ENSEIGNANT)
			query.setWhereClause("WHERE TYPE_HORAIRE = " + typeHoraire + " AND ENSEIGNANT = " + idOwner);
		
		QueryBuilderDirector.execute(query);
		
		ResultSet rs = query.getResultatSet();
		
		try {
			while(rs.next()) {
				Indisponibilite i = new Indisponibilite(rs.getInt("ID"));
				liste.add(i);
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			System.exit(0);
		}
		
		return liste;
	}
	
	
	public static final int HEURE = 0;
	public static final int AVP = 1;
	public static final int APP = 2;
	public static final int SUPP = 3;
	public static final int JOURNEE = 4;
	
	public static final int HORAIRE_CLASSE = 1;
	public static final int HORAIRE_ENSEIGNANT = 2;
}
