package cl.duoc.transversal.dao;

import java.sql.SQLException;

/**
 * Apoyo para los DAO: traduce errores SQL en mensajes legibles.
 */
final class MensajesSql {

    private MensajesSql() {
    }

    static String deError(String mensajeBase, SQLException e) {
        if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
            return mensajeBase + " Los datos no cumplen las restricciones de la base de datos.";
        }
        return mensajeBase;
    }
}
