package ir.ac.store.repository;

import ir.ac.store.model.*;
import java.util.*;

public final class InMemoryReviewRepository implements ReviewRepository {
    private final AvailableId availableId = new AvailableId();
    private final Map<Integer, Review> rows = new LinkedHashMap<>();

    @Override
    public int nextId() {
        return availableId.findIn(rows.keySet());
    }

    @Override
    public void save(Review value) {
        rows.put(value.id(), value);
    }

    @Override
    public Optional<Review> find(int userId, int productId) {
        return rows.values().stream()
                .filter(v -> v.userId() == userId && v.productId() == productId).findFirst();
    }

    @Override
    public List<Review> forProduct(int productId) {
        return rows.values().stream().filter(v -> v.productId() == productId).toList();
    }

    @Override
    public List<Review> all() {
        return List.copyOf(rows.values());
    }
}
