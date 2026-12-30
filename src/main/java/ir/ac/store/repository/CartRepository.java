package ir.ac.store.repository;

import ir.ac.store.model.*;
import java.util.*;

/** Single-threaded store. Lists are immutable snapshots in insertion order unless sorted. */
public interface CartRepository {
    /**
     * US15–21. Return the owner’s cart or empty for an unknown owner.
     * @throws DataAccessException if storage cannot complete the operation
     */
    Optional<ShoppingCart> findByOwner(int userId);

    /**
     * US01,15,17–19,21. Store the current contents by owner, replacing any previous cart.
     * @throws DataAccessException if storage cannot complete the operation
     */
    void save(ShoppingCart cart);
}
