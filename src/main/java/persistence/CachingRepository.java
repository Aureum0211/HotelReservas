package persistence;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.ToIntFunction;

/** Cachea por id las entidades relacionadas durante una carga de filas JDBC. */
public class CachingRepository<T> implements Repository<T> {
    private final Repository<T> delegate;
    private final ToIntFunction<T> idOf;
    private final Map<Integer, T> cache = new ConcurrentHashMap<>();

    public CachingRepository(Repository<T> delegate, ToIntFunction<T> idOf) {
        this.delegate = delegate;
        this.idOf = idOf;
    }

    @Override
    public Optional<T> findById(int id) {
        T cached = cache.get(id);
        if (cached != null) return Optional.of(cached);
        Optional<T> loaded = delegate.findById(id);
        loaded.ifPresent(value -> cache.put(idOf.applyAsInt(value), value));
        return loaded;
    }

    @Override
    public List<T> findAll() {
        List<T> values = delegate.findAll();
        values.forEach(value -> cache.put(idOf.applyAsInt(value), value));
        return values;
    }
}
