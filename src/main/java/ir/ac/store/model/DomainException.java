package ir.ac.store.model;

/** An expected validation, authorization, or domain-state failure. */
public final class DomainException extends RuntimeException {
    public DomainException(String message) {
        super(message);
    }
}
