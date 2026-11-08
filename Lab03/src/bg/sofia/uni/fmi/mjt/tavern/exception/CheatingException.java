package bg.sofia.uni.fmi.mjt.tavern.exception;

public class CheatingException extends ProvocationException {
    public CheatingException() {
        super();
    }

    public CheatingException(String message) {
        super(message);
    }

    public CheatingException(Throwable cause) {
        super(cause);
    }

    public CheatingException(String message, Throwable cause) {
        super(message, cause);
    }
}
