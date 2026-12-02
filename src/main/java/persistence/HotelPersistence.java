package persistence;

import exceptions.DataAccessException;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import model.Client;
import model.Employee;
import model.Invoice;
import model.Reservation;
import model.Room;
import service.HotelService;

/** Ensambla y libera los recursos de persistencia de la aplicación. */
public final class HotelPersistence implements AutoCloseable {
    private final Connection connection;
    private final HotelService service;

    private HotelPersistence(Connection connection, HotelService service) {
        this.connection = connection;
        this.service = service;
    }

    public static HotelPersistence open(Path configFile) {
        Connection connection = Database.open(configFile);
        try {
            SchemaCheck.requireInstalled(connection);
            connection.setAutoCommit(true);
            Repository<Client> clients = new CachingRepository<>(
                    new JdbcRepository<>(connection, SqlMappers.clients()), Client::getId);
            Repository<Employee> employees = new CachingRepository<>(
                    new JdbcRepository<>(connection, SqlMappers.employees()), Employee::getId);
            Repository<Room> rooms = new CachingRepository<>(
                    new JdbcRepository<>(connection, SqlMappers.rooms()), Room::getId);
            ReservationRepository reservations = new CachingReservationRepository(
                    new JdbcReservationRepository(connection, SqlMappers.reservations(clients, employees, rooms)));
            Repository<Invoice> invoices = new JdbcRepository<>(connection, SqlMappers.invoices(reservations));
            HotelService service = new HotelService(clients, employees, rooms, reservations, invoices,
                    new OraclePersonProcedures(connection), new OracleRoomProcedures(connection),
                    new OracleReservationProcedures(connection), new OracleReportProcedures(connection));
            return new HotelPersistence(connection, service);
        } catch (RuntimeException | SQLException error) {
            try {
                connection.close();
            } catch (SQLException closeError) {
                error.addSuppressed(closeError);
            }
            if (error instanceof RuntimeException runtime) throw runtime;
            throw new DataAccessException("No se pudo preparar la conexión con Oracle.", error);
        }
    }

    public HotelService service() {
        return service;
    }

    @Override
    public void close() {
        try {
            connection.close();
        } catch (SQLException error) {
            throw new DataAccessException("No se pudo cerrar la conexión con Oracle.", error);
        }
    }
}
