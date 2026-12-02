package persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Reservation;
import exceptions.DataAccessException;

/** Repositorio JDBC para reservas. */
public final class JdbcReservationRepository extends JdbcRepository<Reservation> implements ReservationRepository {
    private final Connection connection;
    private final RowMapper<Reservation> mapper;

    public JdbcReservationRepository(Connection connection, RowMapper<Reservation> mapper) {
        super(connection, mapper);
        this.connection = connection;
        this.mapper = mapper;
    }

    @Override
    public List<Reservation> findByClientId(int clientId) {
        List<Reservation> result = new ArrayList<>();
        String sql = "SELECT * FROM reservas WHERE cliente_id = ? ORDER BY id";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, clientId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) result.add(mapper.read(rs));
            }
            return result;
        } catch (SQLException error) {
            throw new DataAccessException("No se pudieron consultar las reservas del cliente.", error);
        }
    }
}
