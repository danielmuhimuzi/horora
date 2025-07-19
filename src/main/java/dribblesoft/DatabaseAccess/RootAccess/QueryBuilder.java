/**
 * 
 */
package dribblesoft.DatabaseAccess.RootAccess;

import java.util.ArrayList;

/**
 * @author ngabo
 *
 */
public abstract class QueryBuilder {
	
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public void formatData(Query query) {
		ArrayList<Data> data = query.getData();
		
		for(Data d : data) {
			if(d.getValeur() != null && d.getValeur().getClass() == String.class) {
				String valeur = (String) d.getValeur();
				String renvoi = "";
				
				for(char c : valeur.toCharArray()) {
					if(c == '\'')
						renvoi += "''";
					else renvoi += c;
				}
				
				d.setValeur("'" + renvoi + "'");
			}
			
		}
	}

	public static void formatWhereClause(Query query) {
		String clause = query.getWhereClause();
		if (clause == null || clause.isBlank()) return;

		StringBuilder formatted = new StringBuilder();

		// On découpe sur les connecteurs AND / OR tout en gardant les délimiteurs
		String[] parts = clause.split("(?i)(\\s+AND\\s+|\\s+OR\\s+)");
		String[] connectors = clause.split("[^A-Za-z]+(AND|OR)[^A-Za-z]+");

		for (int i = 0; i < parts.length; i++) {
			String condition = parts[i].trim();

			int idxEq = condition.indexOf('=');
			if (idxEq == -1) {
				formatted.append(condition);
			} else {
				String left = condition.substring(0, idxEq).trim(); // colonne
				String right = condition.substring(idxEq + 1).trim(); // 'valeur'

				if (right.startsWith("'") && right.endsWith("'") && right.length() >= 2) {
					String value = right.substring(1, right.length() - 1);
					value = value.replace("'", "''"); // Échappement interne
					formatted.append(left).append(" = '").append(value).append("'");
				} else {
					// Cas sans guillemets (ex: valeur numérique)
					formatted.append(left).append(" = ").append(right);
				}
			}

			// Ajouter le connecteur AND/OR s’il y en a un
			if (i < parts.length - 1) {
				String original = clause.substring(formatted.length());
				if (original.matches("^\\s*AND\\s*.*")) {
					formatted.append(" AND ");
				} else if (original.matches("^\\s*OR\\s*.*")) {
					formatted.append(" OR ");
				} else {
					// Par sécurité
					formatted.append(" ");
				}
			}
		}

		query.setWhereClause(formatted.toString().trim());
	}

	public abstract void buildQuery(Query query);
	public abstract String getQuery();
}
