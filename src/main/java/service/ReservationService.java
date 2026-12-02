package service;

import java.time.LocalDate;
import java.util.List;
import model.Client;
import model.Employee;
import model.Invoice;
import model.Reservation;
import model.Room;
import persistence.ReservationProcedures;
import persistence.ReservationRepository;
import validation.Validator;

/** Casos de uso del ciclo de vida de las reservas. */
public final class ReservationService {
    private final ReservationRepository reservations;
    private final ReservationProcedures procedures;

    ReservationService(ReservationRepository reservations, ReservationProcedures procedures) {
        this.reservations = reservations;
        this.procedures = procedures;
    }

    public List<Reservation> getReservations() { return reservations.findAll(); }
    public List<Reservation> getReservationsOf(int clientId) {
        Validator.requirePositive(clientId, "El id del cliente");
        return reservations.findByClientId(clientId);
    }
    public Reservation createReservation(int clientId, int roomId, LocalDate checkIn,
                                         LocalDate checkOut, int guests, Employee employee) {
        Validator.requirePositive(clientId, "El id del cliente");
        Validator.requirePositive(roomId, "El id de la habitación");
        Validator.requireDateRange(checkIn, checkOut);
        Validator.requirePositive(guests, "La cantidad de personas");
        Integer employeeId = employee == null ? null : employee.getId();
        int id = procedures.createReservation(clientId, employeeId, roomId, checkIn, checkOut, guests);
        return ServiceSupport.getById(reservations, id, "la reserva");
    }
    public void checkIn(int reservationId) { procedures.checkIn(reservationId); }
    public void checkOut(int reservationId) { procedures.checkOut(reservationId); }
    public boolean hasPayments(int reservationId) { return procedures.hasPayments(reservationId); }
    public void cancelReservation(int reservationId, Employee actor) {
        procedures.cancelReservation(reservationId, ServiceSupport.employeeId(actor));
    }
    public void cancelGuestReservation(int clientId, int reservationId) {
        procedures.cancelGuestReservation(clientId, reservationId);
    }
    public double calculateTotal(double pricePerNight, int nights, Client.Category category) {
        Validator.requirePositive(pricePerNight, "El precio");
        Validator.requirePositive(nights, "La cantidad de noches");
        Validator.requireNonNull(category, "La categoría");
        return procedures.calculateTotal(java.math.BigDecimal.valueOf(pricePerNight), nights, category).doubleValue();
    }
}
