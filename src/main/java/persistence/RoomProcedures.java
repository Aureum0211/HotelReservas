package persistence;

import java.math.BigDecimal;
import model.Room;

/** Operaciones Oracle relacionadas con habitaciones. */
public interface RoomProcedures {
    int registerRoom(int actorId, String number, Room.Type type, int capacity, BigDecimal price);
    void startMaintenance(int actorId, int roomId);
    void finishMaintenance(int actorId, int roomId);
}
