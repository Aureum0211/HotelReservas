package service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import model.Employee;
import model.Room;
import persistence.HotelProcedures;
import persistence.Repository;
import validation.Validator;

/** Casos de uso de habitaciones. */
public final class RoomService {
    private final Repository<Room> rooms;
    private final HotelProcedures procedures;

    RoomService(Repository<Room> rooms, HotelProcedures procedures) {
        this.rooms = rooms;
        this.procedures = procedures;
    }

    public List<Room> getRooms() { return rooms.findAll(); }
    public Room registerRoom(String number, Room.Type type, int capacity, double pricePerNight, Employee actor) {
        Validator.requireNonNull(type, "El tipo de habitación");
        Validator.requirePositive(capacity, "La capacidad");
        Validator.requirePositive(pricePerNight, "El precio");
        int id = procedures.registerRoom(ServiceSupport.employeeId(actor), number, type, capacity,
                BigDecimal.valueOf(pricePerNight));
        return ServiceSupport.getById(rooms, id, "la habitación");
    }
    public void setRoomMaintenance(int roomId, boolean underMaintenance, Employee actor) {
        int actorId = ServiceSupport.employeeId(actor);
        if (underMaintenance) procedures.startMaintenance(actorId, roomId);
        else procedures.finishMaintenance(actorId, roomId);
    }
    public List<Room> findAvailableRooms(LocalDate checkIn, LocalDate checkOut, int guests) {
        Validator.requireDateRange(checkIn, checkOut);
        Validator.requirePositive(guests, "La cantidad de personas");
        return procedures.freeRooms(checkIn, checkOut, guests);
    }
}
