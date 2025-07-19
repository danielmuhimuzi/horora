package dribblesoft.DatabaseAccess.RootAccess;
/*
 * cette enregistre toutes les donnees nécessaires pour effectuer une requette SQL
 * dans la base des donnees horora.
 */

import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;

import java.sql.ResultSet;
import java.util.ArrayList;


/**
 * @author ngabo
 *
 */

public class Query{
	
	@SuppressWarnings("rawtypes")
	private final ArrayList data;
	private DatabaseAccessException exception;
	private ResultSet resultat;
	private int queryType;
	private int rowCount;
	private boolean selectAll;
	private boolean queryState;
	private boolean hasResult;
	private String whereClause;
	private String OnClause;
	private String tableName;
	private String joinTable;
	
	@SuppressWarnings("rawtypes")
	public Query() {
		data = new ArrayList<Data>();
		whereClause = "";
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public ArrayList<Data> getData() {
		return data;
	}
	
	@SuppressWarnings("unchecked")
	public void putData(@SuppressWarnings("rawtypes") Data dat) {
		data.add(dat);
	}

	public void eraseData() {
		data.clear();
	}
	
	public ResultSet getResultatSet() {
		return resultat;
	}

	public void setResultatSet(ResultSet resultat) {
		this.resultat = resultat;
	}

	public int getQueryType() {
		return queryType;
	}

	public void setQueryType(int queryType) {
		this.queryType = queryType;
	}

	public int getRowCount() {
		return rowCount;
	}

	public void setRowCount(int rowCount) {
		this.rowCount = rowCount;
	}

	public boolean checkQueryState() {
		return queryState;
	}

	public void setQueryState(boolean queryState) {
		this.queryState = queryState;
	}

	public boolean hasHasResultSet() {
		return hasResult;
	}

	public void setHasResultSet(boolean hasResult) {
		this.hasResult = hasResult;
	}

	public String getWhereClause() {
		return whereClause;
	}

	public void setWhereClause(String whereClause) {
		this.whereClause = whereClause;
	}

	public String getOnClause() {
		return OnClause;
	}

	public void setOnClause(String onClause) {
		OnClause = onClause;
	}

	public String getTableName() {
		return tableName;
	}

	public void setTableName(String tableName) {
		this.tableName = tableName;
	}

	public String getJoinTable() {
		return joinTable;
	}

	public void setJoinTable(String joinTable) {
		this.joinTable = joinTable;
	}

	public DatabaseAccessException getException() {
		return exception;
	}

	public void setException(DatabaseAccessException exception) {
		this.exception = exception;
	}

	public boolean isSelectAll() {
		return selectAll;
	}

	public void setSelectAll() {
		this.selectAll = true;
	}
}
