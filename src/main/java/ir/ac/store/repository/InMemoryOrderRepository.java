package ir.ac.store.repository;

import ir.ac.store.model.*;
import java.util.*;

public final class InMemoryOrderRepository implements OrderRepository {
    private final AvailableId availableId = new AvailableId();
    private final Map<Integer, Order> rows = new LinkedHashMap<>();

    @Override
    public int nextId() {
        return availableId.findIn(rows.keySet());
    }

    @Override
    public void save(Order value) {
        rows.put(value.id(), value);
    }

    @Override
    public Optional<Order> findById(int id) {
        return Optional.ofNullable(rows.get(id));
    }

    @Override
    public List<Order> forOwner(int userId) {
        return rows.values().stream().filter(o -> o.userId() == userId).toList();
    }

    @Override
    public List<Order> byStatus(OrderStatus status) {
        return rows.values().stream().filter(o -> status == null || o.status() == status).toList();
    }

    @Override
    public boolean hasPurchased(int userId, int productId) {
        return rows.values().stream().anyMatch(o -> o.userId() == userId && o.isPurchased()
                && o.items().stream().anyMatch(i -> i.productId() == productId));
    }

    @Override
    public long reservedFor(int productId) {
        return byStatus(OrderStatus.PENDING_PAYMENT).stream()
                .flatMap(o -> o.items().stream()).filter(i -> i.productId() == productId)
                .mapToLong(i -> i.quantity().value()).sum();
    }
}
