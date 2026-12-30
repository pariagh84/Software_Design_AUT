package ir.ac.store.repository;

import ir.ac.store.model.*;
import java.util.*;

/** Single-threaded store. Lists are immutable snapshots in insertion order unless sorted. */
public interface OrderRepository {
    /**
     * US21. Return the smallest unused positive ID without reserving it.
     * @throws DataAccessException if all positive IDs are used or storage fails
     */
    int nextId();

    /**
     * US21 (checkout and cancellation),23,25,36. Insert or replace by ID. Subsequent reads see this value.
     * @throws DataAccessException if storage cannot complete the operation
     */
    void save(Order value);

    /**
     * US21* (cancel),22–25,27,36. Return the record for this ID or empty if absent.
     * @throws DataAccessException if storage cannot complete the operation
     */
    Optional<Order> findById(int id);

    /**
     * US26. Return orders belonging to this user or an empty list.
     * @throws DataAccessException if storage cannot complete the operation
     */
    List<Order> forOwner(int userId);

    /**
     * US36. Return matching orders, all for null, or an empty list.
     * @throws DataAccessException if storage cannot complete the operation
     */
    List<Order> byStatus(OrderStatus status);

    /**
     * US30,31. Return true for a qualifying purchase by this user, false otherwise.
     * @throws DataAccessException if storage cannot complete the operation
     */
    boolean hasPurchased(int userId, int productId);

    /**
     * US29,34. Sum pending units of this product, zero when none.
     * @throws DataAccessException if storage cannot complete the operation
     */
    long reservedFor(int productId);
}
