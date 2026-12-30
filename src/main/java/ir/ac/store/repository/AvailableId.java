package ir.ac.store.repository;

import java.util.Set;

/** Tracks the first free positive key in a store without physical deletion. */
final class AvailableId {
    private int candidate = 1;

    /** Repeated lookups do not consume an ID. Only a successful insert advances the search. */
    int findIn(Set<Integer> usedIds) {
        while (usedIds.contains(candidate)) {
            if (candidate == Integer.MAX_VALUE) {
                throw new DataAccessException("No positive ID available");
            }
            candidate++;
        }
        return candidate;
    }
}
