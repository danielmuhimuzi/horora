package dribblesoft.DatabaseAccess.RootAccess;

public class InsertBuilder extends QueryBuilder {

	@SuppressWarnings("rawtypes")
	@Override
	public void buildQuery(Query query) {
		// TODO Auto-generated method stub
		statement = "INSERT INTO " + query.getTableName() + " (";
		
		int i = 0;
		for(Data data : query.getData()) {
			i++;
			if(i < query.getData().size())
					statement = statement + data.getColonne() + ", ";
			else statement = statement + data.getColonne() + ") ";
		}
		
		statement = statement + "VALUES ( ";
		
		i = 0;
		for(Data data : query.getData()) {
			i++;
			if(i < query.getData().size())
					statement = statement + data.getValeur() + ", ";
			else statement = statement + data.getValeur() + ") ";
		}
	}

	@Override
	public String getQuery() {
		// TODO Auto-generated method stub
		return statement;
	}

	private String statement;
}
