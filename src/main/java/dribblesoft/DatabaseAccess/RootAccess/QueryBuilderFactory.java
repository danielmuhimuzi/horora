package dribblesoft.DatabaseAccess.RootAccess;


public class QueryBuilderFactory {

	public static QueryBuilder getQueryBuilder(int queryType) {
        return switch (queryType) {
            case QueryTypes.DELETE -> new DeleteBuilder();
            case QueryTypes.INSERT -> new InsertBuilder();
            case QueryTypes.SELECT -> new SelectBuilder();
            case QueryTypes.UPDATE -> new UpdateBuilder();
            default -> null;
        };
	}
}
