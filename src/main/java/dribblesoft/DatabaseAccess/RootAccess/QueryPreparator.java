/**
 * 
 */

package dribblesoft.DatabaseAccess.RootAccess;

/**
 * @author ngabo
 *
 */
public interface QueryPreparator {
	public Query prepareQuery(int queryType);
	public void analyseResultSet(Query query);
}
