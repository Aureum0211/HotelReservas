package persistence;

import exceptions.*;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import model.Room;
import oracle.jdbc.OracleTypes;

/** Ejecuta llamadas JDBC parametrizadas y traduce errores de Oracle. */
abstract class OracleCaller {
    protected static final Set<Integer> NOT_FOUND = Set.of(20030, 20038, 20042, 20069);
    protected static final Set<Integer> INVALID_DATA = Set.of(20001, 20004, 20035, 20040, 20060, 20064, 20065, 20067, 20071, 20080);
    protected static final int UNIQUE_VIOLATION = 1;

    @FunctionalInterface protected interface Binder { void bind(CallableStatement call) throws SQLException; }
    @FunctionalInterface protected interface RowReader<T> { T read(ResultSet rs) throws SQLException; }

    protected final Connection connection;
    protected final RowMapper<Room> roomMapper = SqlMappers.rooms();
    protected OracleCaller(Connection connection) { this.connection = connection; }

    protected static String text(LocalDate value) {
        return value == null ? null : value.toString();
    }

    protected static Binder rangeBinder(int actorId, LocalDate from, LocalDate to) {
        return call -> {
            call.setInt(2, actorId);
            call.setString(3, text(from));
            call.setString(4, text(to));
        };
    }

    protected void run(String action, String sql, Binder in) {
        try (CallableStatement call = connection.prepareCall(sql)) {
            in.bind(call);
            call.execute();
        } catch (SQLException error) {
            throw translate(action, error);
        }
    }

    protected int runReturningId(String action, String sql, int outIndex, Binder in) {
        try (CallableStatement call = connection.prepareCall(sql)) {
            in.bind(call);
            call.registerOutParameter(outIndex, Types.NUMERIC);
            call.execute();
            return call.getInt(outIndex);
        } catch (SQLException error) {
            throw translate(action, error);
        }
    }

    protected BigDecimal callDecimal(String action, String sql, Binder in) {
        try (CallableStatement call = connection.prepareCall(sql)) {
            call.registerOutParameter(1, Types.NUMERIC);
            in.bind(call);
            call.execute();
            BigDecimal value = call.getBigDecimal(1);
            if (value == null) {
                throw new SQLException("Oracle devolvio un resultado numerico nulo para " + action + ".");
            }
            return value;
        } catch (SQLException error) {
            throw translate(action, error);
        }
    }

    protected int callNumber(String action, String sql, Binder in) {
        try (CallableStatement call = connection.prepareCall(sql)) {
            call.registerOutParameter(1, Types.NUMERIC);
            in.bind(call);
            call.execute();
            return call.getInt(1);
        } catch (SQLException error) {
            throw translate(action, error);
        }
    }

    protected <T> List<T> queryCursor(String action, String sql, Binder in, RowReader<T> reader) {
        try (CallableStatement call = connection.prepareCall(sql)) {
            call.registerOutParameter(1, OracleTypes.CURSOR);
            in.bind(call);
            call.execute();
            List<T> rows = new ArrayList<>();
            try (ResultSet rs = (ResultSet) call.getObject(1)) {
                while (rs.next()) rows.add(reader.read(rs));
            }
            return rows;
        } catch (SQLException error) {
            throw translate(action, error);
        }
    }

    protected static RuntimeException translate(String action, SQLException error) {
        int code = error.getErrorCode();
        if (code >= 20000 && code <= 20999) {
            String message = oracleMessage(error.getMessage(), code);
            if (NOT_FOUND.contains(code)) return new ResourceNotFoundException(message);
            if (INVALID_DATA.contains(code)) return new InvalidDataException(message);
            return new BusinessRuleException(message);
        }
        if (code == UNIQUE_VIOLATION) {
            return new BusinessRuleException("Ya existe un registro con esos datos.");
        }
        return fail(action, error);
    }

    static String oracleMessage(String raw, int code) {
        if (raw == null) return "Error de la base de datos (ORA-" + code + ").";
        String prefix = "ORA-" + code + ": ";
        int start = raw.indexOf(prefix);
        String text = start >= 0 ? raw.substring(start + prefix.length()) : raw;
        int lineEnd = text.indexOf('\n');
        if (lineEnd >= 0) text = text.substring(0, lineEnd);
        return text.trim();
    }

    protected static DataAccessException fail(String action, SQLException error) {
        return new DataAccessException("No se pudo " + action + ".", error);
    }
}
