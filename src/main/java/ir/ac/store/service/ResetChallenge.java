package ir.ac.store.service;

import java.time.Instant;

/** Service-private recovery challenge, scoped to one user and a ten-minute lifetime. */
record ResetChallenge(int userId, String token, Instant expiresAt) {}
