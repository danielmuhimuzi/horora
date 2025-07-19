package dribblesoft.DatabaseAccess.RootAccess;

public class UpdateBuilder extends QueryBuilder {

	@SuppressWarnings("rawtypes")
	@Override
	public void buildQuery(Query query) {
		// TODO Auto-generated method stub
		statement = "UPDATE " + query.getTableName() + " SET ";
		
		int i = 0;
		
		for(Data data : query.getData()) {
			if(data.isUpdated())
				i++;
		}
		
		int j = 1;
		
		for(Data data : query.getData()) {
			if(j < i && data.isUpdated()) {
				statement = statement + data.getColonne() + " = ";
				statement = statement + data.getValeur() + ", ";
			}
					
			else if(data.isUpdated()) {
				statement = statement + data.getColonne() + " = ";
				statement = statement + data.getValeur() + " ";
			}
			j++;
		}
		
		statement = statement + query.getWhereClause();
	}

	@Override
	public String getQuery() {
		// TODO Auto-generated method stub
		return statement;
	}

	private String statement;
}
