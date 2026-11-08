package bg.sofia.uni.fmi.mjt.tavern.exception;

public class UnpaidTabException extends Exception {
    public UnpaidTabException() {
        super();
    }

    public UnpaidTabException(String message) {
        super(message);
    }

    public UnpaidTabException(Throwable cause) {
        super(cause);
    }

    public UnpaidTabException(String message, Throwable cause) {
        super(message, cause);
    }
}
