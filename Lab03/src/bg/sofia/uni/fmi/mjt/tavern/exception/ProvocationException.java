package bg.sofia.uni.fmi.mjt.tavern.exception;

public class ProvocationException extends Exception {
    public ProvocationException() {
        super();
    }

    public ProvocationException(String message) {
        super(message);
    }

    public ProvocationException(Throwable cause) {
        super(cause);
    }

    public ProvocationException(String message, Throwable cause) {
        super(message, cause);
    }
}
