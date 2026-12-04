package pl.zut.budget.repository;

import pl.zut.budget.exception.ValidationException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static javax.swing.UIManager.put;

public class InMemoryRepository<T, ID> implements Repository<T, ID> {
    private final Map<ID, T> items = new LinkedHashMap<>();

    @Override
    public int count() {
        return items.size();
    }

    @Override
    public void add(ID id, T item) {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(item, "item");
        if (items.containsKey(id)) {
            throw new ValidationException(List.of("Id już istnieje: " + id));
        }
        items.put(id, item);
    }

    @Override
    public T findById(ID id) {
        Objects.requireNonNull(id, "id");
        return items.get(id);
    }

    @Override
    public boolean remove(ID id) {
        Objects.requireNonNull(id, "id");
        return items.remove(id) != null;
    }

    @Override
    public List<T> findAll() {
        return List.copyOf(items.values());
    }
}