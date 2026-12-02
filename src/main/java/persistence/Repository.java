package persistence;

import java.util.List;
import java.util.Optional;

/** Define las consultas disponibles para las entidades. */
public interface Repository<T> {
    Optional<T> findById(int id);
    List<T> findAll();
}
