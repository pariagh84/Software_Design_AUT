package ir.ac.store.repository;

import ir.ac.store.model.*;
import java.util.*;

public final class InMemoryCartRepository implements CartRepository {
    private final Map<Integer, ShoppingCart> rows = new LinkedHashMap<>();

    @Override
    public Optional<ShoppingCart> findByOwner(int userId) {
        return Optional.ofNullable(rows.get(userId));
    }

    @Override
    public void save(ShoppingCart cart) {
        rows.put(cart.userId(), cart);
    }
}
