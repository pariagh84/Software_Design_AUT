package ir.ac.store.repository;

import ir.ac.store.model.*;
import java.util.*;

/** Single-threaded store. Lists are immutable snapshots in insertion order unless sorted. */
public interface UserRepository {
    /**
     * US01. Return the smallest unused positive ID without reserving it.
     * @throws DataAccessException if all positive IDs are used or storage fails
     */
    int nextId();

    /**
     * US01,04,06,07. Insert or replace by ID. Subsequent reads see this value.
     * @throws DataAccessException if storage cannot complete the operation
     */
    void save(User value);

    /**
     * US05–07,15–31,33–36. Return the record for this ID or empty if absent.
     * @throws DataAccessException if storage cannot complete the operation
     */
    Optional<User> findById(int id);

    /**
     * US01,02,04,06. Return the account matching normalized contact or empty.
     * @throws DataAccessException if storage cannot complete the operation
     */
    Optional<User> findByContact(Contact contact);

    /**
     * US04. Replace the previous token for this account.
     * @throws DataAccessException if storage cannot complete the operation
     */
    void saveChallenge(ResetChallenge challenge);

    /**
     * US04. Return the stored challenge for this account or empty.
     * @throws DataAccessException if storage cannot complete the operation
     */
    Optional<ResetChallenge> challengeFor(int userId);

    /**
     * US04,06. Remove this account’s token if present. Future reads return empty.
     * @throws DataAccessException if storage cannot complete the operation
     */
    void clearChallenge(int userId);
}
