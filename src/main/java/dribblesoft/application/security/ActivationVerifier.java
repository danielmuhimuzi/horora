package dribblesoft.application.security;

import dribblesoft.DatabaseAccess.Exceptions.DatabaseAccessException;
import dribblesoft.DatabaseAccess.Exceptions.TriggerException;
import dribblesoft.DatabaseAccess.RootAccess.*;
import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import javafx.scene.control.TextInputDialog;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class ActivationVerifier {

    public static boolean isAppActivated() {
        try {
            Query query = new Query();
            query.setSelectAll();
            query.setQueryType(QueryTypes.SELECT);
            query.setTableName(DatabaseObjects.DATABASE_STATE);
            query.setWhereClause("WHERE ATTRIBUT = 'av'");

            QueryBuilderDirector.execute(query);

            ResultSet rs = query.getResultatSet();

            if (rs.next()) {
                return rs.getBoolean("VALEUR");
            }
        } catch (TriggerException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.TRIGGER, e);
        } catch (SQLException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
        } catch (DatabaseAccessException e) {
            HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.SELECT, e.getSource());
        }

        return false;
    }

    public static boolean verifyOrRequestActivationKey() {
        try {
            // Lire la vraie clé dans la base
            Query query = new Query();
            query.setSelectAll();
            query.setQueryType(QueryTypes.SELECT);
            query.setTableName(DatabaseObjects.INFOS_GEN);
            query.setWhereClause("WHERE ATTRIBUT = 'activationKey'");

            QueryBuilderDirector.execute(query);

            ResultSet rs = query.getResultatSet();

            if (!rs.next()) return false;
            String expectedKey = rs.getString("VALEUR");

            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Activation requise");
            dialog.setHeaderText("Entrez votre clé d'activation");
            dialog.setContentText("Clé :");

            Optional<String> result = dialog.showAndWait();
            if (result.isEmpty()) return false;

            String enteredKey = result.get().trim();

            if (enteredKey.equals(expectedKey)) {
                // Marquer la base comme activée
                Query update = new Query();
                update.setQueryType(QueryTypes.UPDATE);
                update.setTableName(DatabaseObjects.DATABASE_STATE);
                update.putData(new Data<>("VALEUR", true));
                update.setWhereClause("WHERE ATTRIBUT = 'av'");

                QueryBuilderDirector.execute(update);

                return true;
            }

        } catch (Exception e) {
            // Silencieux
        }
        return false;
    }
}