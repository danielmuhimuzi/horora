
package dribblesoft.DatabaseAccess.RootAccess;

import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.Triggers.Trigger;
import dribblesoft.DatabaseAccess.Triggers.TriggersKeeper;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class QueryBuilderDirector {

	public static Query execute(Query query) throws DatabaseAccessException, TriggerException {
		Connection connect;

		try {
			connect = HororaConnection.getConnectionInstance().getConnection();
		} catch (SQLException e) {
			e.printStackTrace();
			DatabaseAccessException error = new DatabaseAccessException();
			error.setSource(e);
			error.setErrorMessage("Problème de connexion à la base de données. "
					+ "Veuillez fermer l'application puis recommencer. "
					+ "Si le problème persiste, contactez votre éditeur de logiciel.");
			throw error;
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
			builder.formatWhereClause(query);
		} else builder.formatWhereClause(query);

		builder.buildQuery(query);

		try {
			String queryString = builder.getQuery();
			Statement stm = connect.createStatement();
			System.out.println(queryString);
			stm.execute(queryString);

			if (query.getQueryType() == QueryTypes.SELECT) {
				query.setHasResultSet(true);
				query.setResultatSet(stm.getResultSet());
			}

			query.setRowCount(stm.getUpdateCount());
		} catch (SQLException e) {
			e.printStackTrace();
			DatabaseAccessException error = new DatabaseAccessException();
			error.setSource(e);
			error.setErrorMessage("Problème d'exécution de la requête.");
			throw error;
		}

		return query;
	}
}