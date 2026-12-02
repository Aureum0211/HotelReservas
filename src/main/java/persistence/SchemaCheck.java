package persistence;

import exceptions.DataAccessException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Comprueba que los paquetes PL/SQL requeridos estén instalados. */
public final class SchemaCheck {
    private static final List<String> REQUIRED_PACKAGES =
            List.of("PKG_RESERVAS", "PKG_PERSONAS", "PKG_HABITACIONES", "PKG_REPORTES");

    private SchemaCheck() { }

    public static void requireInstalled(Connection connection) {
        String sql = "SELECT object_name FROM user_objects WHERE object_type = 'PACKAGE BODY' "
                + "AND status = 'VALID' AND object_name IN ('PKG_RESERVAS', 'PKG_PERSONAS', "
                + "'PKG_HABITACIONES', 'PKG_REPORTES')";
        List<String> found = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) found.add(rs.getString(1));
        } catch (SQLException error) {
            throw new DataAccessException("No se pudieron comprobar los paquetes de Oracle.", error);
        }
        List<String> missing = REQUIRED_PACKAGES.stream().filter(name -> !found.contains(name)).toList();
        if (!missing.isEmpty()) {
            throw new IllegalStateException("Faltan paquetes de Oracle o están inválidos: " + String.join(", ", missing)
                    + ". Ejecuta el script de instalación de oracle/ según README.md.");
        }
    }
}
