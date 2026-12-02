package service;

import java.time.LocalDate;
import java.util.List;
import model.Client;
import model.Employee;
import model.Invoice;
import model.ReportRows;
import model.Reservation;
import model.Room;
import persistence.Repository;
import persistence.ReservationRepository;
import persistence.PersonProcedures;
import persistence.RoomProcedures;
import persistence.ReservationProcedures;
import persistence.ReportProcedures;

/** Fachada que conserva una entrada única para los controladores JavaFX. */
public final class HotelService {
    private final PersonService people;
    private final RoomService roomService;
    private final ReservationService reservationService;
    private final InvoiceService invoiceService;
    private final ReportService reportService;

    public HotelService(Repository<Client> clients, Repository<Employee> employees, Repository<Room> rooms,
                        ReservationRepository reservations, Repository<Invoice> invoices,
                        PersonProcedures peopleProcedures, RoomProcedures roomProcedures,
                        ReservationProcedures reservationProcedures, ReportProcedures reportProcedures) {
        people = new PersonService(clients, employees, peopleProcedures);
        roomService = new RoomService(rooms, roomProcedures, reservationProcedures);
        reservationService = new ReservationService(reservations, reservationProcedures);
        invoiceService = new InvoiceService(invoices, reservationProcedures);
        reportService = new ReportService(reportProcedures);
    }

    public List<Client> getClients() { return people.getClients(); }
    public List<Employee> getEmployees(Employee actor) { return people.getEmployees(actor); }
    public List<Room> getRooms() { return roomService.getRooms(); }
    public List<Reservation> getReservations() { return reservationService.getReservations(); }
    public List<Invoice> getInvoices() { return invoiceService.getInvoices(); }
    public List<Reservation> getReservationsOf(int clientId) { return reservationService.getReservationsOf(clientId); }
    public void requireAdmin(Employee actor) { people.requireAdmin(actor); }
    public Employee login(String username, String password) { return people.login(username, password); }
    public Client registerClient(String name, String document, String email, String phone, String city, Client.Category category) {
        return people.registerClient(name, document, email, phone, city, category);
    }
    public Client registerGuest(String name, String document, String email, String phone, String city) {
        return people.registerGuest(name, document, email, phone, city);
    }
    public Employee registerEmployee(String name, String document, String email, String phone, String city,
                                     Employee.Role role, String username, String password, Employee actor) {
        return people.registerEmployee(name, document, email, phone, city, role, username, password, actor);
    }
    public Client findClientByDocument(String document) { return people.findClientByDocument(document); }
    public Room registerRoom(String number, Room.Type type, int capacity, double price, Employee actor) {
        return roomService.registerRoom(number, type, capacity, price, actor);
    }
    public void setRoomMaintenance(int roomId, boolean maintenance, Employee actor) {
        roomService.setRoomMaintenance(roomId, maintenance, actor);
    }
    public List<Room> findAvailableRooms(LocalDate from, LocalDate to, int guests) {
        return roomService.findAvailableRooms(from, to, guests);
    }
    public Reservation createReservation(int clientId, int roomId, LocalDate from, LocalDate to, int guests, Employee employee) {
        return reservationService.createReservation(clientId, roomId, from, to, guests, employee);
    }
    public void checkIn(int id) { reservationService.checkIn(id); }
    public void checkOut(int id) { reservationService.checkOut(id); }
    public boolean hasPayments(int id) { return reservationService.hasPayments(id); }
    public void cancelReservation(int id, Employee actor) { reservationService.cancelReservation(id, actor); }
    public void cancelGuestReservation(int clientId, int id) { reservationService.cancelGuestReservation(clientId, id); }
    public double calculateTotal(double price, int nights, Client.Category category) {
        return reservationService.calculateTotal(price, nights, category);
    }
    public Invoice issueInvoice(int id, Invoice.PaymentMethod method) { return invoiceService.issueInvoice(id, method); }
    public void payInvoice(int id, double amount) { invoiceService.payInvoice(id, amount); }
    public ReportRows.BasicReport getBasicReport(Employee actor) { return reportService.getBasicReport(actor); }
    public List<ReportRows.ReservationsByStatus> reservationsByStatus(Employee actor, LocalDate from, LocalDate to) {
        return reportService.reservationsByStatus(actor, from, to);
    }
    public List<ReportRows.MonthlyIncome> monthlyIncome(Employee actor, LocalDate from, LocalDate to) {
        return reportService.monthlyIncome(actor, from, to);
    }
    public List<ReportRows.RoomUsage> roomUsage(Employee actor, LocalDate from, LocalDate to) {
        return reportService.roomUsage(actor, from, to);
    }
    public List<ReportRows.TopClient> topClients(Employee actor, LocalDate from, LocalDate to) {
        return reportService.topClients(actor, from, to);
    }
    public List<ReportRows.PendingBalance> pendingBalances(Employee actor, LocalDate from, LocalDate to) {
        return reportService.pendingBalances(actor, from, to);
    }
    public List<ReportRows.RoomRanking> getRoomRanking(LocalDate from, Integer limit) {
        return reportService.getRoomRanking(from, limit);
    }
}
