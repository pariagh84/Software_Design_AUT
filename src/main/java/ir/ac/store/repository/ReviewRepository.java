package ir.ac.store.repository;

import ir.ac.store.model.*;
import java.util.*;

/** Single-threaded store. Lists are immutable snapshots in insertion order unless sorted. */
public interface ReviewRepository {
    /**
     * US30,31. Return the smallest unused positive ID without reserving it.
     * @throws DataAccessException if all positive IDs are used or storage fails
     */
    int nextId();

    /**
     * US30,31. Insert or replace by ID. Subsequent reads see this value.
     * @throws DataAccessException if storage cannot complete the operation
     */
    void save(Review value);

    /**
     * US30,31. Return this buyer’s review for this product or empty.
     * @throws DataAccessException if storage cannot complete the operation
     */
    Optional<Review> find(int userId, int productId);

    /**
     * US09,32. Return this product’s reviews or an empty list.
     * @throws DataAccessException if storage cannot complete the operation
     */
    List<Review> forProduct(int productId);

    /**
     * US11,12 (rating filter, popularity or rating sort). Return all reviews for one-pass ranking, empty if none.
     * @throws DataAccessException if storage cannot complete the operation
     */
    List<Review> all();
}
