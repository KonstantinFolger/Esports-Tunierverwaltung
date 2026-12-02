package at.htl.error;

/** Something the request refers to does not exist (404). */
public class NotFoundException extends RuntimeException {

    private final String field;

    public NotFoundException(String field, String message) {
        super(message);
        this.field = field;
    }

    public NotFoundException(String field, String message, Throwable cause) {
        super(message, cause);
        this.field = field;
    }

    /** The request field the error belongs to, shown in the ErrorDto. */
    public String field() {
        return field;
    }
}
