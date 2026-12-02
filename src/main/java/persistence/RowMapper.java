package persistence;

import java.sql.ResultSet;
import java.sql.SQLException;

/** Convierte una fila de Oracle en un objeto Java. */
public interface RowMapper<T> {
    String table();
    T read(ResultSet rs) throws SQLException;
}
