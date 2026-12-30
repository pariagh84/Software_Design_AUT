package ir.ac.store.model;

/** An expected validation, authorization, or domain-state failure. */
public class DomainException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public DomainException(String message) {
        super(message);
    }
}
