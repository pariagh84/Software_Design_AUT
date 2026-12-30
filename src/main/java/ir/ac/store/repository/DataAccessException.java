package ir.ac.store.repository;

/** A read or write could not complete. An absent record is a normal result. */
public final class DataAccessException extends ir.ac.store.model.DomainException {
    private static final long serialVersionUID = 1L;

    public DataAccessException(String message) {
        super(message);
    }

    public DataAccessException(String message, Throwable cause) {
        super(message);
        initCause(cause);
    }
}
