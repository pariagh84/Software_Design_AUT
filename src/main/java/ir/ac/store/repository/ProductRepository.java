package ir.ac.store.repository;

import ir.ac.store.model.*;
import java.util.*;

/** Single-threaded store. Lists are immutable snapshots in insertion order unless sorted. */
public interface ProductRepository {
    /**
     * US33. Return the smallest unused positive ID without reserving it.
     * @throws DataAccessException if all positive IDs are used or storage fails
     */
    int nextId();

    /**
     * US21 (including cancellation),29,33–35. Insert or replace by ID. Subsequent reads see this value.
     * @throws DataAccessException if storage cannot complete the operation
     */
    void save(Product value);

    /**
     * US09,15–18,20,21 (including cancellation),29–32,34,35. Return the record for this ID or empty if absent.
     * @throws DataAccessException if storage cannot complete the operation
     */
    Optional<Product> findById(int id);

    /**
     * US13,33. Return active categories or an empty list.
     * @throws DataAccessException if storage cannot complete the operation
     */
    List<Category> activeCategories();

    /**
     * US11,14,33,34. Return category by ID or empty.
     * @throws DataAccessException if storage cannot complete the operation
     */
    Optional<Category> category(int id);

    /**
     * US08,10–12,14. Match active products by text and filter, ordered by sort then ID. Empty list if none.
     * @throws DataAccessException if storage cannot complete the operation
     */
    List<Product> search(String query, ProductFilter filter, SortOption sort);

    /**
     * US28. Return inventory including inactive products or an empty list.
     * @throws DataAccessException if storage cannot complete the operation
     */
    List<Product> all();

    /**
     * US21 (including cancellation),29,33,34. Append this stock event to history.
     * @throws DataAccessException if storage cannot complete the operation
     */
    void log(InventoryChange change);

    /**
     * US29. Return all stock events or an empty list.
     * @throws DataAccessException if storage cannot complete the operation
     */
    List<InventoryChange> history();
}
