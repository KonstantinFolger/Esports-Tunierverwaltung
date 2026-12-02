package at.htl.error;

/** The request does not fit the current state, e.g. tournament not PLANNED (409). */
public class ConflictException extends RuntimeException {

    private final String field;

    public ConflictException(String field, String message) {
        super(message);
        this.field = field;
    }

    public ConflictException(String field, String message, Throwable cause) {
        super(message, cause);
        this.field = field;
    }

    /** The request field the error belongs to, shown in the ErrorDto. */
    public String field() {
        return field;
    }
}
