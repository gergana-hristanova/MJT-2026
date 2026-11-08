package bg.sofia.uni.fmi.mjt.tavern.exception;

public class InsultException extends ProvocationException {
    public InsultException() {
        super();
    }

    public InsultException(String message) {
        super(message);
    }

    public InsultException(Throwable cause) {
        super(cause);
    }

    public InsultException(String message, Throwable cause) {
        super(message, cause);
    }
}
