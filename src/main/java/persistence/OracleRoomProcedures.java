package persistence;

import exceptions.*;
import java.math.*;
import java.sql.*;
import java.time.*;
import java.util.*;
import model.*;
import oracle.jdbc.OracleTypes;

/** Implementación Oracle de las operaciones del área. */
public final class OracleRoomProcedures extends OracleCaller implements RoomProcedures {
    public OracleRoomProcedures(Connection connection) { super(connection); }

    @Override
    public int registerRoom(int actorId, String number, Room.Type type, int capacity, BigDecimal price) {
        return runReturningId("registrar la habitacion",
                "{ call pkg_habitaciones.sp_registrar_habitacion(?, ?, ?, ?, ?, ?) }", 6, call -> {
                    call.setInt(1, actorId);
                    call.setString(2, number);
                    call.setString(3, type.name());
                    call.setInt(4, capacity);
                    call.setBigDecimal(5, price);
                });
    }

    public void startMaintenance(int actorId, int roomId) {
        run("iniciar el mantenimiento", "{ call pkg_habitaciones.sp_iniciar_mantenimiento(?, ?) }", call -> {
            call.setInt(1, actorId);
            call.setInt(2, roomId);
        });
    }

    public void finishMaintenance(int actorId, int roomId) {
        run("finalizar el mantenimiento", "{ call pkg_habitaciones.sp_finalizar_mantenimiento(?, ?) }", call -> {
            call.setInt(1, actorId);
            call.setInt(2, roomId);
        });
    }
}
