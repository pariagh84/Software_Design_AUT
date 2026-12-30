package ir.ac.store.repository;

import ir.ac.store.model.*;
import java.util.*;

public final class InMemoryUserRepository implements UserRepository {
    private final AvailableId availableId = new AvailableId();
    private final Map<Integer, User> rows = new LinkedHashMap<>();
    private final Map<Integer, ResetChallenge> resets = new HashMap<>();

    @Override
    public int nextId() {
        return availableId.findIn(rows.keySet());
    }

    @Override
    public void save(User value) {
        rows.put(value.id(), value);
    }

    @Override
    public Optional<User> findById(int id) {
        return Optional.ofNullable(rows.get(id));
    }

    @Override
    public Optional<User> findByContact(Contact contact) {
        return rows.values().stream().filter(u -> u.contact().equals(contact)).findFirst();
    }

    @Override
    public void saveChallenge(ResetChallenge challenge) {
        resets.put(challenge.userId(), challenge);
    }

    @Override
    public Optional<ResetChallenge> challengeFor(int userId) {
        return Optional.ofNullable(resets.get(userId));
    }

    @Override
    public void clearChallenge(int userId) {
        resets.remove(userId);
    }
}
