package at.htl.error;

/** The request itself is invalid (400). */
public class InvalidRequestException extends RuntimeException {

    private final String field;

    public InvalidRequestException(String field, String message) {
        super(message);
        this.field = field;
    }

    public InvalidRequestException(String field, String message, Throwable cause) {
        super(message, cause);
        this.field = field;
    }

    /** The request field the error belongs to, shown in the ErrorDto. */
    public String field() {
        return field;
    }
}
