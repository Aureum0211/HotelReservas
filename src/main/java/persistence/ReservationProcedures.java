package persistence;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import model.Client;
import model.Invoice;
import model.Room;

/** Operaciones Oracle relacionadas con reservas, comprobantes y pagos. */
public interface ReservationProcedures {
    int createReservation(int clientId, Integer workerId, int roomId, LocalDate checkIn, LocalDate checkOut, int guests);
    void cancelReservation(int reservationId, int workerId);
    void cancelGuestReservation(int clientId, int reservationId);
    void checkIn(int reservationId);
    void checkOut(int reservationId);
    int issueInvoice(int reservationId, Invoice.PaymentMethod paymentMethod);
    void payInvoice(int invoiceId, BigDecimal amount);
    BigDecimal calculateTotal(BigDecimal nightlyPrice, int nights, Client.Category category);
    boolean hasPayments(int reservationId);
    List<Room> freeRooms(LocalDate checkIn, LocalDate checkOut, int guests);
}
