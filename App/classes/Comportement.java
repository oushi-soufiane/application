package classes;

import java.sql.SQLException;

/**
 * Interface définissant les opérations CIMS de base (Création, Modification, Suppression)
 * pour les entités persistées en base de données.
 */
public interface Comportement {
    boolean ajouter() throws SQLException;

    boolean modifier() throws SQLException;

    boolean supprimer() throws SQLException;
}
