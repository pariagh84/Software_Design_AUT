package ir.ac.store.service;

/** Credential algorithm boundary; verify returns false for a wrong password. */
public interface PasswordHasher {
    String hash(String password);

    boolean verify(String password, String encodedHash);
}
