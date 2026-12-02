package persistence;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import model.Reservation;

/** Cache por id que conserva la consulta especializada de reservas por cliente. */
public final class CachingReservationRepository implements ReservationRepository {
    private final ReservationRepository delegate;
    private final ConcurrentHashMap<Integer, Reservation> cache = new ConcurrentHashMap<>();

    public CachingReservationRepository(ReservationRepository delegate) { this.delegate = delegate; }

    @Override
    public Optional<Reservation> findById(int id) {
        Reservation cached = cache.get(id);
        if (cached != null) return Optional.of(cached);
        Optional<Reservation> loaded = delegate.findById(id);
        loaded.ifPresent(value -> cache.put(value.getId(), value));
        return loaded;
    }

    @Override
    public List<Reservation> findAll() {
        List<Reservation> values = delegate.findAll();
        values.forEach(value -> cache.put(value.getId(), value));
        return values;
    }

    @Override
    public List<Reservation> findByClientId(int clientId) {
        List<Reservation> values = delegate.findByClientId(clientId);
        values.forEach(value -> cache.put(value.getId(), value));
        return values;
    }
}
