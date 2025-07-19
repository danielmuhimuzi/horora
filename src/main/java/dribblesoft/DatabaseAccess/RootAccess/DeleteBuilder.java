package dribblesoft.DatabaseAccess.RootAccess;

public class DeleteBuilder extends QueryBuilder {

	@Override
	public void buildQuery(Query query) {
		// TODO Auto-generated method stub
		statement = "DELETE FROM " + query.getTableName() + " " 
					+ query.getWhereClause();
	}

	@Override
	public String getQuery() {
		// TODO Auto-generated method stub
		return statement;
	}

	private String statement;
}
