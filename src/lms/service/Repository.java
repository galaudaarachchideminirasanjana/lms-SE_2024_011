package lms.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

public class Repository<T> {
    private final Map<String, T> storage = new LinkedHashMap<>();
    private final Function<T, String> idOf;

    public Repository(Function<T, String> idOf) {
        this.idOf = Objects.requireNonNull(idOf, "idOf function cannot be null");
    }

    public void add(T item) {
        Objects.requireNonNull(item, "Item cannot be null");
        String id = idOf.apply(item);
        if (storage.containsKey(id)) {
            throw new IllegalArgumentException("Duplicate id: " + id);
        }
        storage.put(id, item);
    }

    public Optional<T> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }

    public boolean exists(String id) {
        return storage.containsKey(id);
    }

    public List<T> findAll() {
        return new ArrayList<>(storage.values());
    }

    public List<T> search(Predicate<T> predicate) {
        Objects.requireNonNull(predicate, "Predicate cannot be null");
        return storage.values().stream()
                .filter(predicate)
                .toList();
    }

    public int size() {
        return storage.size();
    }
}