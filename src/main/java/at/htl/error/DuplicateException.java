package at.htl.error;

/** A unique value (team name, tag, email) already exists (409). */
public class DuplicateException extends RuntimeException {

    private final String field;

    public DuplicateException(String field, String message) {
        super(message);
        this.field = field;
    }

    public DuplicateException(String field, String message, Throwable cause) {
        super(message, cause);
        this.field = field;
    }

    /** The request field the error belongs to, shown in the ErrorDto. */
    public String field() {
        return field;
    }
}
