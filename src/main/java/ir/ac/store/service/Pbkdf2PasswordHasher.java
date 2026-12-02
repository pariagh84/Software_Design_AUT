package ir.ac.store.service;

import ir.ac.store.model.Rules;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Salted, one-way password derivation; never stores or logs plaintext. */
public final class Pbkdf2PasswordHasher implements PasswordHasher {
    private static final int ITERATIONS = 210_000;
    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final int MAX_PASSWORD_LENGTH = 128;
    private static final int SALT_LENGTH_BYTES = 16;
    private static final int KEY_LENGTH_BITS = 256;
    private final SecureRandom random = new SecureRandom();

    @Override
    public String hash(String password) {
        Rules.require(
                password != null
                        && !password.isBlank()
                        && password.length() >= MIN_PASSWORD_LENGTH
                        && password.length() <= MAX_PASSWORD_LENGTH,
                "رمز باید بین ۸ تا ۱۲۸ نویسه باشد");
        byte[] salt = new byte[SALT_LENGTH_BYTES];
        random.nextBytes(salt);
        return ITERATIONS
                + ":"
                + Base64.getEncoder().encodeToString(salt)
                + ":"
                + Base64.getEncoder().encodeToString(derive(password, salt, ITERATIONS));
    }

    @Override
    public boolean verify(String password, String encodedHash) {
        if (password == null || password.isBlank() || password.length() > MAX_PASSWORD_LENGTH) {
            return false;
        }
        String[] hashParts = encodedHash.split(":");
        return MessageDigest.isEqual(
                Base64.getDecoder().decode(hashParts[2]),
                derive(
                        password,
                        Base64.getDecoder().decode(hashParts[1]),
                        Integer.parseInt(hashParts[0])));
    }

    private byte[] derive(String password, byte[] salt, int iterations) {
        PBEKeySpec keySpecification =
                new PBEKeySpec(password.toCharArray(), salt, iterations, KEY_LENGTH_BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(keySpecification)
                    .getEncoded();
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Password algorithm unavailable", exception);
        } finally {
            keySpecification.clearPassword();
        }
    }
}
