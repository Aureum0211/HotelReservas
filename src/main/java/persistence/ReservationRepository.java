package persistence;

import java.util.List;
import model.Reservation;

/** Consultas de reservas con filtros propios del dominio. */
public interface ReservationRepository extends Repository<Reservation> {
    List<Reservation> findByClientId(int clientId);
}
