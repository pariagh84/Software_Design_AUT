package ir.ac.store.repository;

import ir.ac.store.model.*;
import java.util.*;

/** Single-threaded store. Lists are immutable snapshots in insertion order unless sorted. */
public interface PaymentRepository {
    /**
     * US23–25. Return next available attempt ID without consuming it.
     * @throws DataAccessException if storage cannot complete the operation
     */
    int nextId();

    /**
     * US23,25. True if a successful attempt used this normalized reference, false otherwise.
     * @throws DataAccessException if storage cannot complete the operation
     */
    boolean hasVerified(String reference);

    /**
     * US23–25. Record a new attempt in history. A duplicate attempt ID fails.
     * @throws DataAccessException if storage cannot complete the operation
     */
    void append(Payment payment);

    /**
     * US23,24. Return this order’s attempts or an empty list.
     * @throws DataAccessException if storage cannot complete the operation
     */
    List<Payment> history(int orderId);
}
