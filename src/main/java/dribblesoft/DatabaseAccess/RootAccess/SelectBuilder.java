package dribblesoft.DatabaseAccess.RootAccess;


public class SelectBuilder extends QueryBuilder {

	@Override
	public void buildQuery(Query query) {
		// TODO Auto-generated method stub
		if(query.isSelectAll())
			selectAllCoulumns(query);
		else select(query);
	}

	@Override
	public String getQuery() {
		// TODO Auto-generated method stub
		return statement;
	}

	@SuppressWarnings("rawtypes")
	private void select(Query query) {
		statement = "SELECT ";
		int i = 0;
		for(Data data : query.getData()) {
			i++;
			if(i < query.getData().size())
					statement = statement + data.getColonne() + ", ";
			else statement = statement + data.getColonne() + " ";
		}
		
		statement = statement + "FROM " + query.getTableName() + " ";
		
		if(query.getJoinTable() != null) {
			statement = statement + "JOIN " + query.getJoinTable() + " ";
			statement = statement + query.getOnClause() + " ";
		}
		
		if(query.getWhereClause() != null)
			statement = statement + query.getWhereClause();

	}
	
	private void selectAllCoulumns(Query query) {
		statement = "SELECT * FROM " + query.getTableName() + " ";
		if(query.getJoinTable() != null) {
			statement = statement + "JOIN " + query.getJoinTable() + " ";
			statement = statement + query.getOnClause() + " ";
		}
		
		if(query.getWhereClause() != null)
			statement = statement + query.getWhereClause();
	}
	
	private String statement;
}
