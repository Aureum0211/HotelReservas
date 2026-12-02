package persistence;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import model.Client;
import model.Employee;
import model.Invoice;
import model.ReportRows;
import model.Room;

/** Operaciones de negocio que la persistencia ejecuta mediante Oracle. */
public interface HotelProcedures {
    void requireAdmin(int workerId);
    int registerClient(String name, String document, String email, String phone, String city, Client.Category category);
    int registerGuest(String name, String document, String email, String phone, String city);
    int registerEmployee(int actorId, String name, String document, String email, String phone,
                         String city, Employee.Role role, String username, String password);
    int login(String username, String password);
    int findClientIdByDocument(String document);
    int registerRoom(int actorId, String number, Room.Type type, int capacity, BigDecimal price);
    void startMaintenance(int actorId, int roomId);
    void finishMaintenance(int actorId, int roomId);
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
    ReportRows.BasicReport generalStats(int actorId);
    List<ReportRows.ReservationsByStatus> reservationsByStatus(int actorId, LocalDate from, LocalDate to);
    List<ReportRows.MonthlyIncome> monthlyIncome(int actorId, LocalDate from, LocalDate to);
    List<ReportRows.RoomUsage> roomUsage(int actorId, LocalDate from, LocalDate to);
    List<ReportRows.TopClient> topClients(int actorId, LocalDate from, LocalDate to);
    List<ReportRows.PendingBalance> pendingBalances(int actorId, LocalDate from, LocalDate to);
    List<ReportRows.RoomRanking> roomRanking(LocalDate from, Integer limit);
}
