package model;

import static org.junit.jupiter.api.Assertions.assertThrows;
import exceptions.InvalidDataException;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ReservationTest {
    @Test
    void rejectsCheckoutBeforeCheckin() {
        Client client = new Client(1, "Ana Pérez", "12345678", "ana@example.com", "3001234567", "Bogotá",
                Client.Category.NEW);
        Room room = new Room(1, "101", Room.Type.SINGLE, 2, 100_000, true);
        assertThrows(InvalidDataException.class, () -> new Reservation(1, client, null, room,
                LocalDate.of(2026, 2, 2), LocalDate.of(2026, 2, 1), 100_000, 100_000, 1,
                Reservation.Status.ACTIVE));
    }
}
