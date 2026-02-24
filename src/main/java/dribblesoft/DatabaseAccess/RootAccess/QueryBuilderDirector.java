
package dribblesoft.DatabaseAccess.RootAccess;

import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.Triggers.Trigger;
import dribblesoft.DatabaseAccess.Triggers.TriggersKeeper;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class QueryBuilderDirector {

	public static Query execute(Query query) throws DatabaseAccessException, TriggerException {
		Connection connect = null;

		try {
			connect = HororaConnection.getConnectionInstance().getConnection();
		} catch (SQLException e) {
			HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
		}

		QueryBuilder builder = QueryBuilderFactory.getQueryBuilder(query.getQueryType());

		Trigger trigger;
		if (query.getQueryType() == QueryTypes.SELECT) {
			trigger = TriggersKeeper.getTriggerKeeper().getTrigger("");
		} else {
			trigger = TriggersKeeper.getTriggerKeeper().getTrigger(query.getTableName());
		}

		trigger.setQuery(query);
		trigger.before();
		trigger.check();
		trigger.removeQuery();

		assert builder != null;

		if (query.getQueryType() != QueryTypes.SELECT) {
			builder.formatData(query);
			QueryBuilder.formatWhereClause(query);
		} else QueryBuilder.formatWhereClause(query);

		builder.buildQuery(query);

		try {
			String queryString = builder.getQuery();
            assert connect != null;
            Statement stm = connect.createStatement();
			//System.out.println(queryString);
			stm.execute(queryString);

			if (query.getQueryType() == QueryTypes.SELECT) {
				query.setHasResultSet(true);
				query.setResultatSet(stm.getResultSet());
			}

			query.setRowCount(stm.getUpdateCount());
		} catch (SQLException e) {
			HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
		}

		return query;
	}
}