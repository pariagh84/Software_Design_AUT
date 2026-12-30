package ir.ac.store.model;

import java.time.Instant;

/** Recovery challenge, scoped to one user and a ten-minute lifetime. */
public record ResetChallenge(int userId, String token, Instant expiresAt) {}
